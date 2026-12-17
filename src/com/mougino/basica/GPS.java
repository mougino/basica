/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.util.HashMap;

import android.content.Context;
import android.location.GpsSatellite;
import android.location.GpsStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.GnssStatus;
import android.os.Bundle;
import android.os.Build;
import android.os.HandlerThread;
import android.util.Log;
import java.util.ArrayList;

// Implements the GPS Listener. Started by Run

public class GPS implements GpsStatus.Listener, LocationListener {

	private static final String LOGTAG = "GPS";

	private static final String STR_EVENT_STARTED = "Started";
	private static final String STR_EVENT_STOPPED = "Stopped";
	private static final String STR_EVENT_FIRST_FIX = "First Fix";
	private static final String STR_EVENT_STATUS_UPDATE = "Updated";

	public static final String KEY_PRN = "prn";
	public static final String KEY_AZIMUTH = "azimuth";
	public static final String KEY_ELEVATION = "elevation";
	public static final String KEY_SNR = "snr";
	public static final String KEY_INFIX = "infix";

	private double Altitude;
	private double Latitude;
	private double Longitude;
	private float Bearing;
	private float Accuracy;
	private float Speed;
	private long Time;
	private String Provider;
	private int LastStatusEvent;		// 0 means no event received yet
	private int SatelliteCount = -1;	// satellite count from LocationListener
//	private Iterable<GpsSatellite> Satellites;
	private int SatellitesInView = -1;	// satellite count from GpsStatusListener
	private int SatellitesInFix = -1;	// also from GpsStatusListener
	public enum GpsData {
		ALTITUDE, LATITUDE, LONGITUDE, BEARING,
		ACCURACY, SPEED, TIME, PROVIDER, STATUS,
		SATELLITES, SATS_IN_VIEW, SATS_IN_FIX
	};

	private final Context mContext;
	private long mMinTime=0l;
	private float mMinDistance=0.0f;
	private LocationManager mLocator=null;
	private HandlerThread mThread;
	private boolean mLooperPrepared=false;
	private int useNetwork = 0;		// 0=gps only, 1=gps+network, 2 network only
	private boolean useLastKnown = true;

	private class Sat
	{
		int		Prn;
		int		Svid;
		float 	Azimuth;
		float	Elevation;
		float 	Snr;
		boolean	usedInFix;

		private Sat (int p,float a,float e,float s,boolean u)
		{
			Prn=p; Azimuth=a; Elevation=e; Snr=s; usedInFix=u;
		}
		int		getPrn() {return Prn;};
		float	getAzimuth() {return Azimuth;};
		float	getElevation() {return Elevation;};
		float	getSnr() {return Snr;};
		boolean	usedInFix() {return usedInFix;};
	}//_Sat
	private ArrayList<Sat> Satellites = new ArrayList<Sat>();

	GnssStatus.Callback gnssStatusCallBack=null;

	private void initGnssCB ()
	{
		gnssStatusCallBack =
		new GnssStatus.Callback()
		{
			@Override

			public void onStarted()
			{
	//			Log.d(LOGTAG, "[onStarted] GNSS_EVENT_STARTED...");
				super.onStarted();
				LastStatusEvent = GpsStatus.GPS_EVENT_STARTED;
			}

			public void onStopped()
			{
	//			Log.d(LOGTAG, "[onStopped] GNSS_EVENT_STOPPED...");
				LastStatusEvent = GpsStatus.GPS_EVENT_STOPPED;
				super.onStopped();
			}
			@Override
			public void onFirstFix(int ttffMillis) {
	//			Log.d(LOGTAG, "[onFirstFix] GNSS_EVENT_FIRST_FIX...");
				super.onFirstFix(ttffMillis);
				LastStatusEvent = GpsStatus.GPS_EVENT_FIRST_FIX;
			}
			@Override
			public void onSatelliteStatusChanged(GnssStatus s)
			{
				super.onSatelliteStatusChanged (s);

				int inFix = 0;
				int inView = s.getSatelliteCount();
				Satellites.clear();

				if (inView < 1) inView = inFix = -1;
				else
				{
					for (int i=0; i < inView; i++)
					{
						int con = s.getConstellationType(i);
						if (con < 1) continue;
						Sat n = new Sat(con*1000+s.getSvid(i),
										s.getAzimuthDegrees(i),
										s.getElevationDegrees(i),
										s.getCn0DbHz(i),
										s.usedInFix(i)
										);
						Satellites.add (n);

						if (s.usedInFix(i)) ++inFix;
					}
				}

				SatellitesInView = inView;
				SatellitesInFix  = inFix;
				LastStatusEvent = GpsStatus.GPS_EVENT_SATELLITE_STATUS;
			}
		};//_GnssStatus.Callback
	}//_getGnssCB

	public GPS(Context context, long minTime, float minDistance,
								int useNET, boolean useLAST)
	{
		useNetwork = useNET;
		useLastKnown = useLAST;
		mContext = context;
		mMinTime = minTime;
		mMinDistance = minDistance;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) initGnssCB();

		mThread = new LocationHandler("LocationListener");
		mThread.start();
		// Wait for onLooperPrepared to finish before letting the interpreter run.
		// Using getLooper() to wait for Looper does not wait long enough.
		synchronized (mThread) {
			while (!mLooperPrepared) {
				try { mThread.wait(); }
				catch (InterruptedException e) { break; }
			}
		}
	}

	private class LocationHandler extends HandlerThread {

		public LocationHandler(String name) {
			super(name);
		}

		@Override
		protected void onLooperPrepared() {
			mLocator = (LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE);
			startListener();
			mLooperPrepared = true;
			synchronized (mThread) {
				mThread.notify();
			}
		}
	}

	private void startListener() {
		// Start off by getting the last known location.

		Location location = null;
		if (useLastKnown)				// use LastKnownLocation for first reading
		{
			try {
				location = mLocator.getLastKnownLocation(LocationManager.GPS_PROVIDER);
				if (location == null) {
					location = mLocator.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
					if (location == null)	Log.i(LOGTAG, "Unable to get initial location");
					else					Log.i(LOGTAG, "Initial location from Network Provider");
				}
				else						Log.i(LOGTAG, "Initial location from GPS Provider");
			} catch (IllegalArgumentException e) {
				Log.d(LOGTAG, "Exception trying to get initial location", e);
			}
			// Stuff the last known location parameters into the variables.
			onLocationChanged(location);
		}//_useLastKnown

		// Start getting location change reports and status updates

		if (useNetwork > 0)				// 0 turns off network provider
				mLocator.requestLocationUpdates(
					LocationManager.NETWORK_PROVIDER, mMinTime,  mMinDistance, this);

		if (useNetwork != 2)			// 2 turns off GPS
		{
			mLocator.requestLocationUpdates(
				LocationManager.GPS_PROVIDER, mMinTime, mMinDistance, this);
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
					mLocator.registerGnssStatusCallback(gnssStatusCallBack,null);
			else	mLocator.addGpsStatusListener(this);
		}
	}

	public synchronized void onLocationChanged(Location location) {

		// Called when one the GPS parameters has changed
		// Stuff the GPS values into the parameters.

		if (location != null) {
			Altitude = location.getAltitude();
			Latitude = location.getLatitude();
			Longitude = location.getLongitude();
			Bearing = location.getBearing();
			Accuracy = location.getAccuracy();
			Speed = location.getSpeed();
			Provider = location.getProvider();
			Time = location.getTime();
			Bundle extras = location.getExtras(); // will be deprecated api34
	 		if (extras == null) SatelliteCount = SatellitesInFix;
			else SatelliteCount = extras.getInt("satellites");
		}
	}

	public void onProviderDisabled(String provider) {
	}

	public void onProviderEnabled(String provider) {
	}

	public void onStatusChanged(String provider, int status, Bundle extras) {
	}

	public void onGpsStatusChanged(int event) {
		int inView = 0;
		int inFix = 0;
		Iterable<GpsSatellite> gpsSatellites = null;

		if (event != GpsStatus.GPS_EVENT_STOPPED)
		{
			synchronized (this)
			{
				GpsStatus status = mLocator.getGpsStatus(null);
				gpsSatellites = (status == null) ? null : status.getSatellites();
			}
			Satellites.clear();
			if (gpsSatellites == null) inFix = inView = -1;
			else
			{
				for (GpsSatellite s : gpsSatellites)
				{
					Sat n = new Sat (	1000+s.getPrn(),
										s.getAzimuth(),s.getElevation(),
										s.getSnr(),s.usedInFix()
									);
					Satellites.add (n);

					++inView;
					if (s.usedInFix()) { ++inFix; }
				}
			}
		}
		LastStatusEvent = event;
		SatellitesInView = inView;
		SatellitesInFix  = inFix;
	}

	public double getNumericValue(GpsData type) {
		switch (type) {
			case ALTITUDE:		return Altitude;
			case LATITUDE:		return Latitude;
			case LONGITUDE:		return Longitude;
			case BEARING:		return Bearing;
			case ACCURACY:		return Accuracy;
			case SPEED:			return Speed;
			case TIME:			return Time;
			case SATELLITES:	return SatelliteCount;
			case SATS_IN_VIEW:	return SatellitesInView;
			case SATS_IN_FIX:	return SatellitesInFix;
			case STATUS:		return LastStatusEvent;
			default:			break;
		}
		return 0.0;
	}

	public String getStringValue(GpsData type) {
		String result = null;
		switch (type) {
			case PROVIDER:		result = Provider;				break;
			case STATUS:
				switch (LastStatusEvent) {
					case GpsStatus.GPS_EVENT_STARTED:			return STR_EVENT_STARTED;
					case GpsStatus.GPS_EVENT_STOPPED:			return STR_EVENT_STOPPED;
					case GpsStatus.GPS_EVENT_FIRST_FIX:			return STR_EVENT_FIRST_FIX;
					case GpsStatus.GPS_EVENT_SATELLITE_STATUS:	return STR_EVENT_STATUS_UPDATE;
					default:	break;
				}
			break;
			default:			break;
		}
		return (result != null) ? result : "";
	}

	public HashMap<Double, Bundle> getSatellites() {
		HashMap<Double, Bundle> sats = new HashMap<Double, Bundle>();
		synchronized (this) {
//			if (Satellites != null) {
//				for (GpsSatellite s : Satellites) {
			if (Satellites.size() > 0) {
				for (Sat s : Satellites) {
					Bundle b = new Bundle();
					double prn = (double)s.getPrn();
					b.putDouble(KEY_PRN, prn);
					b.putDouble(KEY_AZIMUTH, s.getAzimuth());
					b.putDouble(KEY_ELEVATION, s.getElevation());
					b.putDouble(KEY_SNR, s.getSnr());
					b.putDouble(KEY_INFIX, s.usedInFix() ? 1.0 : 0.0);
					sats.put(prn, b);	// put the satellite in the bundle by PRN
				}
			}
		}
		return sats;
	}

	public void stop() {
		Log.i(LOGTAG, "Unregistering LocationListener");
		if (mLocator != null) {
			mLocator.removeUpdates(this);
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
			{
				mLocator.unregisterGnssStatusCallback( gnssStatusCallBack );
				gnssStatusCallBack = null;
			}
			else
				mLocator.removeGpsStatusListener(this);
			mLocator = null;
		}
		if (mThread != null) {
			mThread.quit();
			mThread = null;
		}
	}
}
