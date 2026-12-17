/****************************************************************************************************
basica / hBasic / BASIC! code follow the GNU General Public License <http://www.gnu.org/licenses/>.
*****************************************************************************************************/
package com.mougino.basica;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;


// Log.d(SensorActivity.LOGTAG, " " + SensorActivity.CLASSTAG + " ignored Auto Run" );
public class SensorActivity implements SensorEventListener {
	private static final String LOGTAG = "SensorActivity";
	private static final String CLASSTAG = SensorActivity.class.getSimpleName();

	public static final int MaxSensors = 42;
	public static final int UNINIT = -1;
	private SensorManager mSensorManager;
	private boolean mIsOpen = false;
	private Sensor mActiveSensors[];
	private int mActiveSensorDelays[];
	private int mPendingSensorDelays[];
	private double mSensorValues[][];

	// This constructor is invoked from Run when the user executes
	// sensors.list or sensors.open

	public SensorActivity(Context context) {
		mSensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

		mActiveSensors = new Sensor[MaxSensors + 1];			// holds references to active sensors
		mActiveSensorDelays = new int[MaxSensors + 1];			// holds delay settings of active sensors
		mPendingSensorDelays = new int[MaxSensors + 1];			// holds delay settings of sensors the user wants to activate
		mSensorValues = new double[MaxSensors + 1][4];			// holds the current sensor values
		for (int i = 0; i <= MaxSensors; ++i) {
			mActiveSensors[i] = null;							// initialize the sensor references to null
			mActiveSensorDelays[i] =							// initialize the delay arrays to "uninitialized"
			mPendingSensorDelays[i] = UNINIT;
			for (int j = 0; j < 4; ++j) {
				mSensorValues[i][j]= 0;							// initialize the values array to zero
			}
		}
	}
//-------------------------------------
	public static String getName (int type)		// get the generic sensor name
	{											// Return name or "Unknown"
		String name = "Unknown";
		if ((type < 1) || (type > MaxSensors)) return name;	// out of range

		switch (type) {						// KITKAT or less
		case Sensor.TYPE_ACCELEROMETER:       name = "Accelerometer";       break;
		case Sensor.TYPE_MAGNETIC_FIELD:      name = "Magnetic Field";      break;
		case Sensor.TYPE_GYROSCOPE:           name = "Gyroscope";           break;
		case Sensor.TYPE_LIGHT:               name = "Light";               break;
		case Sensor.TYPE_PRESSURE:            name = "Pressure";            break;
		case Sensor.TYPE_TEMPERATURE:         name = "Temperature";         break;
		case Sensor.TYPE_PROXIMITY:           name = "Proximity";           break;
		case Sensor.TYPE_GRAVITY:             name = "Gravity";             break;
		case Sensor.TYPE_LINEAR_ACCELERATION: name = "Linear Acceleration"; break;
		case Sensor.TYPE_ROTATION_VECTOR:     name = "Rotational Vector";   break;
		case Sensor.TYPE_RELATIVE_HUMIDITY:   name = "Relative Humidity";   break;
		case Sensor.TYPE_AMBIENT_TEMPERATURE: name = "Ambient Temperature"; break;
		case Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED: name = "Uncalibrated Magnetic Field"; break;
		case Sensor.TYPE_GAME_ROTATION_VECTOR:name = "Game Rotation Vector";break;
		case Sensor.TYPE_GYROSCOPE_UNCALIBRATED: name = "Uncalibrated Gyroscope"; break;
		case Sensor.TYPE_SIGNIFICANT_MOTION:  name = "Significant Motion";  break;
//			case Sensor.TYPE_ORIENTATION:         name = "Orientation";         break; // deprecated api 15
//			case Sensor.TYPE_STEP_DETECTOR:       name = "Step Detector";       break; // needs permission
//			case Sensor.TYPE_STEP_COUNTER:        name = "Step Counter";        break; // needs permission
		case Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR:name = "Geomagnetic Rotation Vector";break;
		}

//			if (android.os.Build.VERSION.SDK_INT >= 20)
//				if (type == Sensor.TYPE_HEART_RATE) name = "Heart Rate";	// needs permission

		if (android.os.Build.VERSION.SDK_INT >= 24)
			switch (type) {
			case Sensor.TYPE_POSE_6DOF:       	name = "Pose Sensor";       break;
			case Sensor.TYPE_STATIONARY_DETECT: name = "Stationary Detect"; break;
			case Sensor.TYPE_HEART_BEAT:        name = "Heart Beat";        break;
			case Sensor.TYPE_MOTION_DETECT:     name = "Motion Detect";		break;
			}

		if (android.os.Build.VERSION.SDK_INT >= 26)
			switch (type) {
			case Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT: name = "Low Latency Offbody detect"; break;
			case Sensor.TYPE_ACCELEROMETER_UNCALIBRATED: name = "Accelerometer Uncalibrated"; break;
			}

		if (android.os.Build.VERSION.SDK_INT >= 30)
			if (type == Sensor.TYPE_HINGE_ANGLE) name = "Hinge Angle";

		if (android.os.Build.VERSION.SDK_INT >= 33)
			switch (type) {
			case Sensor.TYPE_HEAD_TRACKER:  name = "Head Tracker";	break;
			case Sensor.TYPE_ACCELEROMETER_LIMITED_AXES:
											name = "Accelerometer Limited Axes"; break;
			case Sensor.TYPE_GYROSCOPE_LIMITED_AXES:
											name = "Gyroscope Limited Axes"; break;
			case Sensor.TYPE_ACCELEROMETER_LIMITED_AXES_UNCALIBRATED:
							name = "Accelerometer Limited Axes Uncalibrated"; break;
			case Sensor.TYPE_GYROSCOPE_LIMITED_AXES_UNCALIBRATED:
							name = "Gyroscope Limited Axes Uncalibrated";	break;
			case Sensor.TYPE_HEADING:     			name = "Heading";		break;
			}
		return name;
	}//_getName
//-------------------------------------
	public ArrayList<String> takeCensus() {
		ArrayList<String> census = new ArrayList<String>();
		ArrayList<Integer> sensed = new ArrayList<Integer>();
		List<Sensor> sensorList = mSensorManager.getSensorList(Sensor.TYPE_ALL);		// Get the list of sensors
		String name;
		for (Sensor sensor : sensorList) {						// and iterate through it
			int type = sensor.getType();						// adding each sensor to SensorCensus list
//            	 Log.d(SensorActivity.LOGTAG, "Sensor list add: " + type );

			if (sensed.contains(type)) continue;			// already added
//			sensed.add(type);
			int i=0;						// -humpty 0478 insert at sorted position
			for (i=0; i<sensed.size(); i++)
				if (type < sensed.get(i)) break;
			sensed.add(i, type);
			name = getName(type);
			if (name.equals("Unknown"))						// if not supported
				name += " "+sensor.getName().replace(",","");	// add sensed name
//			census.add(name + ", Type = " + type);
			census.add(i,name + ", Type = " + type);
		}
		return census;
	}

	/* Call the markForOpen(int, int) method for each sensor the user wants to monitor.
	 * When done, call the doOpen() method to register the sensors the user requested.
	 */

	/* Record a sensor the user wants to monitor. Only record valid sensors
	 * that are not already open. If the delay value is invalid, use NORMAL.
	 * Return true if the sensor gets scheduled for open,
	 * false if the sensor type is invalid or the sensor is already registered.
	 */
	public boolean markForOpen(int type, int delay) {

		if ((type < 1) || (type > MaxSensors)) { return false; }	// invalid
		if (mActiveSensors[type] != null) { return false; }			// already active

		if ((delay < 0) || (delay > SensorManager.SENSOR_DELAY_NORMAL)) {
			delay = SensorManager.SENSOR_DELAY_NORMAL;
		}
		mPendingSensorDelays[type] = delay;					// List as "pending"
		return true;
	}

	public void doOpen() {										// register all sensors on the "pending" list
		for (int type = 0; type <= MaxSensors; ++type) {
			int delay = mPendingSensorDelays[type];
			if (delay == UNINIT) { continue; }					// Not "pending"

			Log.d(SensorActivity.LOGTAG, "Sensor register listener: " + type);
			Sensor sensor = mSensorManager.getDefaultSensor(type);
			mSensorManager.registerListener(this, sensor, delay);

			mActiveSensors[type] = sensor;						// remember the sensor
			mActiveSensorDelays[type] = delay;					// and its delay setting
			mPendingSensorDelays[type] = UNINIT;				// not "pending" any more
			mIsOpen = true;
		}
	}

	/* Register all of the sensors that have been previously opened.
	 * This method assumes they have all been unregistered.
	 * Intended to be called from the onResume() of an Activity.
	 */
	public void reOpen() {
		for (int type = 0; type <= MaxSensors; ++type) {
			Sensor sensor = mActiveSensors[type];
			if (sensor == null) { continue; }					// Not active

			int delay = mActiveSensorDelays[type];
			mSensorManager.registerListener(this, sensor, delay);
		}
	}

	public boolean isOpen() {									// Return true if any sensor is active
		return mIsOpen;
	}

	public boolean isOpen(int type) {			// Return true if this sensor is active
		return (mActiveSensors[type] != null);
	}

	public synchronized double[] getValues(int type) {			// Return current values of one sensor
		double[] values = new double[4];
		for (int i = 1; i <= 3; ++i) {
			values[i] = mSensorValues[type][i];
		}
		return values;
	}

	public synchronized float[] getValuesF(int type) {	// Return current values of one sensor as floats
		float[] values = new float[3];
		for (int i = 0; i < 3; ++i)
			values[i] = (float) (mSensorValues[type][i+1]);
		return values;
	}

	public void stop() {										// Unregister all sensors
		mSensorManager.unregisterListener(this);
		mIsOpen = false;
//		Log.d(SensorActivity.LOGTAG, " " + SensorActivity.CLASSTAG + " unregister "  );
	}

	public synchronized void onSensorChanged(SensorEvent event) {

		// Called each time a sensor value has changed.

		// A sensor has changed. If its value is reliable,
		// copy the values in the parameter variables

		Sensor sensor = event.sensor;
		int type = sensor.getType();
/*		Log.d(SensorActivity.LOGTAG, "Sensor changed" + type + " Values = " +
				event.values[0] + "," +
				event.values[1] + "," +
				event.values[2] + "," );*/

/*		if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) {
			Log.d(SensorActivity.LOGTAG, "Sensor Unreliable, "  + type);
			return;
		}*/
		/*
		mSensorValues[type][1] = (double)event.values[0];
		mSensorValues[type][2] = (double)event.values[1];
		mSensorValues[type][3] = (double)event.values[2];
		*/
		// vv 2018-06-03gt
		if (event.values.length > 0)    mSensorValues[type][1] = event.values[0]; else mSensorValues[type][1] = 0;
		if (event.values.length > 1)    mSensorValues[type][2] = event.values[1]; else mSensorValues[type][2] = 0;
		if (event.values.length > 2)    mSensorValues[type][3] = event.values[2]; else mSensorValues[type][3] = 0;
		// ^^ 2018-06-03gt

	}

	public void onAccuracyChanged(Sensor sensor, int accuracy) {
	}

}
 