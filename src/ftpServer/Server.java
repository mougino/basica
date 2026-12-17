/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package ftpServer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import java.net.Inet4Address;			// Refs #2: to filter IPv4 addresses via NetworkInterface
import java.net.InetAddress;				// -humpty: to get myIP
import java.net.NetworkInterface;		// Refs #2: to enumerate active network interfaces
import java.util.Enumeration;				// Refs #2: to iterate over interfaces and addresses
import java.net.DatagramSocket;

/**
 * FTP server class.
 * On receiving a new connection it creates a new worker thread.
 *
 * @author Moritz Stueckler (SID 20414726)
 *
 */
/*
 * hFTPS 	v1.0 Modified by -humpty Nov 2020 - Sep 2021 cater for android + enhancements
 * 			v1.4 (see Worker.java)
 *			v1.5 Option to force a loopback address
 *			v1.6 Dec 2026 Bind on 0.0.0.0 and detect real LAN IPv4 via NetworkInterface (Fix #2)
 */
public class Server extends Thread				// for embedded mode, create object and use start instead of run.
{												// there should only ever be one object for the server,
												// which in turn can create more than one worker.

	public static boolean debugMode = false;
    public static boolean serverRunning = false;	// the only one for this class
    public static int controlPort = 2345;			// ditto.
	public static String myIP = "(error)";			// ditto. For the caller to display ip and for worker to use
	public static String root;						// the server root directory and for worker to use
													// set externally if embedded or in main if cmdline
	public static String lastError = "";			// Refs #2: Holds bind error details for notification

    public ServerSocket welcomeSocket;				// this is for the caller to close us
	private Socket client = null;

    public static void main(String[] args)			// for command line invocation, use run to keep on same thread
    {
		root = System.getProperty("user.dir");	// limit root to here for PC as host
        Server mainServer = new Server();
		mainServer.run();
    }

    public Server()
    {
        super();
	}

    public boolean bindSocket()						// Refs #2: Bind on 0.0.0.0 and detect actual LAN IPv4
    {
        lastError = "";
        try
        {
            myIP = getIP();
            welcomeSocket = new ServerSocket(controlPort);
            serverRunning = true;
            return true;
        }
        catch (Exception e)
        {
            serverRunning = false;
            lastError = e.getMessage();
            debugOut ("Could not create server socket");
            return false;
        }
    }//_bindSocket

    public void run()
    {
        if (welcomeSocket == null)
        {
            if (!bindSocket())
            {
                return;
//~                System.exit(-1);
            }
        }

        debugOut ("FTP server started. Listening.. " + myIP + ":" + controlPort);
        int noOfThreads = 0;

        while (serverRunning)
        {
            try
            {
                client = welcomeSocket.accept();				// (this will block)

                // Port for incoming dataConnection (for passive mode) is the controlPort + number of created threads + 1
                int dataPort = controlPort + (++noOfThreads);

                // Create new worker thread for new connection
                Worker worker = new Worker(client, dataPort);
                worker.start();

                debugOut ("New connection received. Worker "+noOfThreads+" created: "+dataPort);
            }
            catch (IOException e)						// closed by caller, otherwise something else above
            {
                debugOut ("Server Exception, closing..");
				break;									// quit the loop for shutdown
//~				e.printStackTrace();
            }
        }//_while
		try
        {
            if (welcomeSocket != null && !welcomeSocket.isClosed()) welcomeSocket.close();
			serverRunning = false;						// flag that we have stopped
            debugOut ("Server was stopped");
        }
		catch (IOException e)
        {
            debugOut ("Problem closing server");
//            System.exit(-1);
        }
    }//_run
//----------------------------------------------
	public static String getIP ()					// get my IP (public static so FtpController can refresh it)
	{
		if (myIP.equals ("loopback")) return "127.0.0.1";	// forced loopback ?

		//-Moritz Stückler (2016)
		// "Using fixed IP for connections on the same machine
		//  For usage on separate hosts, we'd need to get the local IP address from somewhere
		//  Java sockets did not offer a good method for this".
		// (A)	String myIP = "127.0.0.1";		// this only works if client and server is the same machine

		//-humpty (2020)
		// or
		// (B)	use the simplest method even though it may not work if the network is complicated
		//		myIP = InetAddress.getLocalHost().getHostAddress();		// (B) doesn't work, gets 127.0.0.1
		// or
		// (C)	use NetworkInterface to get a list of IPs and pick the first one
		// 		that isn't loopback or link-local		(aka Basic's SOCKET.MYIP)
		// or
		// (D) use a DatagramSocket 		(https://stackoverflow.com)

		// Refs #2: Use method (C) NetworkInterface so offline LAN/hotspot IPv4 detection works without internet
		String ip = "127.0.0.1";
		try
		{
			String fallbackSiteLocal = null;
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			while (interfaces != null && interfaces.hasMoreElements())
			{
				NetworkInterface iface = interfaces.nextElement();
				if (!iface.isUp() || iface.isLoopback()) continue;

				Enumeration<InetAddress> addresses = iface.getInetAddresses();
				while (addresses.hasMoreElements())
				{
					InetAddress addr = addresses.nextElement();
					if (addr instanceof Inet4Address && !addr.isLoopbackAddress())
					{
						String candidate = addr.getHostAddress();
						if (iface.getName().startsWith("wlan")) return candidate; // Prefer Wi-Fi
						if (addr.isSiteLocalAddress() && fallbackSiteLocal == null)
						{
							fallbackSiteLocal = candidate;
						}
					}
				}
			}
			if (fallbackSiteLocal != null) return fallbackSiteLocal;
		}
		catch(Exception e)
		{
			debugOutStatic ("getIP> Could not get my IP");
			return "127.0.0.1";								// don't fail, return something
		}
		return ip;	// success
	}//_getIP

	private void debugOut (String msg)
	{
		debugOutStatic(msg);
	}//_debugOut

	private static void debugOutStatic (String msg)
	{
		if (debugMode)
		{
			System.out.println("Server Thread " + Thread.currentThread().getId() + ": " + msg);
		}
	}//_debugOutStatic
//----------------------------------------------
}//_Server
