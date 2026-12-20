package final1.project.app.main;

import android.Manifest;
import android.app.Activity;
import android.app.DialogFragment;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;

import static final1.project.app.main.MainActivity.MY_PERMISSIONS_REQUEST_LOCATION_ACCESS;

public class Utils extends DialogFragment {

    private final static String TAG = "***faris_utils***";
    public final static int REQUEST_TURN_ON_GPS =0x2;
    public static int Alert_Dialog_result=3;
    static Context m_context;

    public static void main_context(final Context context){
        m_context=context;
    }

    public static boolean check_turn_on_Bluetooth(BluetoothAdapter bluetoothAdapter) {
        // Ensures Bluetooth is available on the device and it is enabled. If not,
        // displays a dialog requesting user permission to enable Bluetooth.
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            return false;
        }
        else {
            return true;
        }
    }

    public static void request_turn_on_Bluetooth(Activity activity) {
        MainActivity.is_BT_enabled =false;
        Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
        activity.startActivityForResult(enableBtIntent, MainActivity.REQUEST_TURN_ON_BT);
    }

    public static boolean checkLocatinPermission(Activity activity) {
        /////9999البلك التالي طلب إعطاء التطبيق صلاحية اللوكيشن حيث لايمكن البحث عن البيكون بدونها9999/////
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted
            return false;

        } else {
            // Permission has already been granted
            return true;
        }
        /////9999نهاية بلك طلب إعطاء التطبيق صلاحية اللوكيشن9999/////
    }

    public static void requestLocationPermission(Activity activity) {
        MainActivity.is_BT_enabled =false;
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},
                MY_PERMISSIONS_REQUEST_LOCATION_ACCESS);
    }

    public static void AlertDialog(final Activity activity, String message, String ... string) {//ااول سترين اختياري للعنوان والثاني للزر الاول والثالث للزر الثاني
        Alert_Dialog_result=3;
        String NegativeButton="close";
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setMessage(message); // المحتوى
        //لو كان السترينق الاول موجود سوف نضعه في نص العنوان
        // ولو ما كان فيه سترينق اول لن نصنع عنوان
        if (string.length > 0 && string[0] != null) {
            builder.setTitle(string[0]); // العنوان
        }
        //لو كان السترينق الثاني موجود سوف نضعه في نص الزر الاول
        // ولو ما كان فيه سترينق ثاني لن نصنع زر اول
        if (string.length > 1 && string[1] != null) {
            builder.setPositiveButton(string[1], // الزر الاول
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            // الاوامر التي تحدث بعد الضغط على الزر الأاول
                            Alert_Dialog_result = 1;

                        }
                    });
        }
        //لو كان السترينق الثالث موجود سوف نضعه في نص الزر الثاني
        // ولو ما كان فيه سترينق ثالث سوف نضع كلمة كلوز
        if(string.length > 2 ) {
            if(string[2]!=null ) {
                NegativeButton = string[2];
            }
        }
        builder.setNegativeButton(NegativeButton, // الزر الثاني
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int id) {
                        //اوامر الزر الثاني
                        // dialog.cancel();
                        Alert_Dialog_result = 0;
                    }
                });

        builder.show();
    }

    public static void check_and_turn_on_GPS(final Activity ma2) {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(m_context)
                .addApi(LocationServices.API).build();
        googleApiClient.connect();

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(10000 / 2);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);

        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(LocationSettingsResult result) {
                final Status status = result.getStatus();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        Log.i(TAG, "All location settings are satisfied.");
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        Log.i(TAG, "Location settings are not satisfied. Show the user a dialog to upgrade location settings ");

                        try {
                            // Show the dialog by calling startResolutionForResult(), and check the result
                            // in onActivityResult().
                            status.startResolutionForResult(ma2, REQUEST_TURN_ON_GPS);
                        } catch (IntentSender.SendIntentException e) {
                            Log.i(TAG, "PendingIntent unable to execute request.");
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        Log.i(TAG, "Location settings are inadequate, and cannot be fixed here. Dialog not created.");
                        break;
                }
            }
        });
    }

    public static void deleteAppData() {
        try {
            // clearing app data
            String packageName = m_context.getPackageName();
            Runtime runtime = Runtime.getRuntime();
            runtime.exec("pm clear "+packageName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

