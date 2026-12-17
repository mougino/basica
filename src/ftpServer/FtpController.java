/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package ftpServer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.graphics.BitmapFactory;

import com.mougino.basica.MainActivity;
import com.mougino.basica.R;
import com.mougino.basica.Settings;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Fix #2: Foreground Service managing basica embedded FTP server lifecycle,
 * zero-config UDP LAN discovery, and status-bar notification with Start/Stop actions.
 */
public class FtpController extends Service
{
	private static final String CHANNEL_ID = "basica_ftp_channel";
	private static final int NOTIF_ID = 2345;
	public static final int DISCOVERY_UDP_PORT = 2345;

	public static final String ACTION_START = "com.mougino.basica.FTP_START";
	public static final String ACTION_STOP  = "com.mougino.basica.FTP_STOP";
	public static final String ACTION_STATE_CHANGED = "com.mougino.basica.FTP_STATE_CHANGED"; // Refs #14

	private Thread udpThread;
	private DatagramSocket udpSocket;
	private volatile boolean udpRunning = false;

	public static void startServer(Context context)
	{
		Context appCtx = context.getApplicationContext();
		Intent intent = new Intent(appCtx, FtpController.class);
		intent.setAction(ACTION_START);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
		{
			appCtx.startForegroundService(intent);
		}
		else
		{
			appCtx.startService(intent);
		}
	}

	public static void stopServer(Context context)
	{
		Context appCtx = context.getApplicationContext();
		Intent intent = new Intent(appCtx, FtpController.class);
		intent.setAction(ACTION_STOP);
		appCtx.startService(intent);
	}

	// Refs #14: Notify UI (e.g., Settings screen) that FTP server running state changed
	private void notifyStateChanged()
	{
		Intent intent = new Intent(ACTION_STATE_CHANGED);
		intent.setPackage(getPackageName());
		sendBroadcast(intent);
	}

	// Refs #14: Post the idle/stopped notification directly without starting FtpController Service
	public static void showStoppedNotification(Context context)
	{
		if (MainActivity.ftpserver != null && Server.serverRunning) return;
		Context appCtx = context.getApplicationContext();
		Notification notif = buildNotification(
			appCtx,
			"basica FTP server",
			"Server stopped",
			"Start server",
			ACTION_START,
			false
		);
		NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
		if (nm != null) nm.notify(NOTIF_ID, notif);
	}

	public static void shutdown(Context context)
	{
		Context appCtx = context.getApplicationContext();
		NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
		if (nm != null) nm.cancel(NOTIF_ID);
		appCtx.stopService(new Intent(appCtx, FtpController.class));
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId)
	{
		String action = (intent != null && intent.getAction() != null) ? intent.getAction() : ACTION_START;

		if (ACTION_STOP.equals(action))
		{
			stopFtpInternal();
			notifyStateChanged(); // Refs #14
			Notification notif = buildNotification(
				this,
				"basica FTP server",
				"Server stopped",
				"Start server",
				ACTION_START,
				false
			);
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
			{
				stopForeground(STOP_FOREGROUND_DETACH);
			}
			else
			{
				stopForeground(false);
			}
			NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
			if (nm != null) nm.notify(NOTIF_ID, notif);
			return START_NOT_STICKY;
		}

		startFtpInternal();
		return START_STICKY;
	}

	private void promoteToForeground(Notification notif)
	{
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
		{
			startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
		}
		else
		{
			startForeground(NOTIF_ID, notif);
		}
	}

	private synchronized void startFtpInternal()
	{
		if (MainActivity.ftpserver != null && Server.serverRunning)
		{
			String currentIp = Server.getIP();
			Server.myIP = currentIp;
			String body = "Server started at " + currentIp + ":" + Server.controlPort
				+ "\nUser: " + Worker.validUser + " | Pwd: " + Worker.validPassword;
			Notification running = buildNotification(
				this,
				"basica FTP server",
				body,
				"Stop server",
				ACTION_STOP,
				true
			);
			promoteToForeground(running);
			return;
		}

		Server.root = MainActivity.basePath;
		Server.myIP = "";

		int port = Settings.getFtpPort(this);
		if (port <= 0) port = 2345;

		Worker.validUser = Settings.getFtpUsername(this);
		Worker.validPassword = Settings.getFtpPassword(this);

		Server srv = new Server();
		srv.controlPort = port;

		if (srv.bindSocket())
		{
			Server.debugMode = true;
			srv.start();
			MainActivity.ftpserver = srv;
			startUdpDiscovery(port);

			String body = "Server started at " + Server.myIP + ":" + port
				+ "\nUser: " + Worker.validUser + " | Pwd: " + Worker.validPassword;
			Notification running = buildNotification(
				this,
				"basica FTP server",
				body,
				"Stop server",
				ACTION_STOP,
				true
			);
			promoteToForeground(running);
			notifyStateChanged(); // Refs #14
		}
		else
		{
			MainActivity.ftpserver = null;
			notifyStateChanged(); // Refs #14
			Notification err = buildNotification(
				this,
				"basica FTP server",
				"Server error: port " + port + " unavailable (" + Server.lastError + ")",
				"Start server",
				ACTION_START,
				false
			);
			promoteToForeground(err);
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
			{
				stopForeground(STOP_FOREGROUND_DETACH);
			}
			else
			{
				stopForeground(false);
			}
		}
	}

	private synchronized void stopFtpInternal()
	{
		stopUdpDiscovery();
		if (MainActivity.ftpserver != null)
		{
			Server.serverRunning = false;
			try
			{
				if (MainActivity.ftpserver.welcomeSocket != null)
				{
					MainActivity.ftpserver.welcomeSocket.close();
				}
			}
			catch (IOException ignored) {}
			MainActivity.ftpserver = null;
		}
	}

	/**
	 * Refs #2: Zero-dependency UDP discovery service on port 2345.
	 * Replies immediately to "basica_DISCOVER" probes and sends periodic LAN broadcasts
	 * so PC tools always resolve basica's current IP without external daemons.
	 */
	private void startUdpDiscovery(final int ftpPort)
	{
		stopUdpDiscovery();
		udpRunning = true;
		udpThread = new Thread(() -> {
			try
			{
				udpSocket = new DatagramSocket(DISCOVERY_UDP_PORT);
				udpSocket.setBroadcast(true);
				udpSocket.setSoTimeout(3000); // Wake every 3s to send a periodic beacon

				byte[] recvBuf = new byte[256];
				InetAddress broadcastAddr = InetAddress.getByName("255.255.255.255");

				while (udpRunning && Server.serverRunning)
				{
					String ip = Server.getIP();
					Server.myIP = ip;
					byte[] replyBytes = ("basica_FTP|" + ip + "|" + ftpPort).getBytes(StandardCharsets.UTF_8);

					try
					{
						DatagramPacket packet = new DatagramPacket(recvBuf, recvBuf.length);
						udpSocket.receive(packet);
						String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8).trim();
						if ("basica_DISCOVER".equals(msg))
						{
							DatagramPacket reply = new DatagramPacket(
								replyBytes, replyBytes.length, packet.getAddress(), packet.getPort()
							);
							udpSocket.send(reply);
						}
					}
					catch (SocketTimeoutException timeout)
					{
						// Periodic broadcast beacon every 3 seconds
						try
						{
							DatagramPacket beacon = new DatagramPacket(
								replyBytes, replyBytes.length, broadcastAddr, DISCOVERY_UDP_PORT
							);
							udpSocket.send(beacon);
						}
						catch (Exception ignored) {}
					}
				}
			}
			catch (Exception ignored)
			{
			}
			finally
			{
				if (udpSocket != null && !udpSocket.isClosed())
				{
					udpSocket.close();
				}
			}
		}, "basica-UDP-Discovery");
		udpThread.start();
	}

	private void stopUdpDiscovery()
	{
		udpRunning = false;
		if (udpSocket != null && !udpSocket.isClosed())
		{
			udpSocket.close();
		}
		udpThread = null;
	}

	private static Notification buildNotification(Context context, String title, String body,
	                                              String actionLabel, String actionIntentName, boolean ongoing)
	{
		NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
		if (nm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
		{
			NotificationChannel channel = new NotificationChannel(
				CHANNEL_ID,
				"basica FTP server",
				NotificationManager.IMPORTANCE_LOW
			);
			nm.createNotificationChannel(channel);
		}

		Intent actionIntent = new Intent(context, FtpController.class);
		actionIntent.setAction(actionIntentName);

		int flags = PendingIntent.FLAG_UPDATE_CURRENT;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
		{
			flags |= PendingIntent.FLAG_IMMUTABLE;
		}
		PendingIntent pendingAction = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
			? PendingIntent.getForegroundService(context, 0, actionIntent, flags)
			: PendingIntent.getService(context, 0, actionIntent, flags);

		// Tap notification body to resume basica without restarting the task
		Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
		if (launchIntent == null)
		{
			launchIntent = new Intent(context, MainActivity.class);
		}
		launchIntent.setPackage(null);
		launchIntent.setAction(Intent.ACTION_MAIN);
		launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
		launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

		PendingIntent contentIntent = PendingIntent.getActivity(context, 1, launchIntent, flags);

		Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
			? new Notification.Builder(context, CHANNEL_ID)
			: new Notification.Builder(context);

		Notification.Action action = new Notification.Action.Builder(0, actionLabel, pendingAction).build();

		return builder.setSmallIcon(R.drawable.ic_stat_ftp) // Fix #5: Alpha-only silhouette avoids white square
		              .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.icon)) // Refs #5: Full-color basica icon in shade
		              .setContentTitle(title)
		              .setContentText(body)
		              .setStyle(new Notification.BigTextStyle().bigText(body))
		              .setContentIntent(contentIntent) // Bring basica to front on tap
		              .setOngoing(ongoing)
		              .setOnlyAlertOnce(true)
		              .addAction(action)
		              .build();
	}

	@Override
	public void onDestroy()
	{
		stopFtpInternal();
		NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		if (nm != null) nm.cancel(NOTIF_ID);
		super.onDestroy();
	}

	@Override
	public IBinder onBind(Intent intent)
	{
		return null;
	}
}
