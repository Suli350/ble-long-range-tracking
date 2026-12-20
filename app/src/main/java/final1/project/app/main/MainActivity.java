package final1.project.app.main;

import android.app.Activity;
import android.app.FragmentTransaction;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.le.AdvertiseCallback;
import android.bluetooth.le.AdvertiseSettings;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import org.altbeacon.beacon.Beacon;
import org.altbeacon.beacon.BeaconParser;
import org.altbeacon.beacon.BeaconTransmitter;
import org.altbeacon.beacon.Identifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import final1.project.app.ble.Beacon_Device;
import final1.project.app.ble.ListAdapter_Beacon_Devices;
import final1.project.app.ble.scan_ble_service;
import final1.project.app.ble_expanded.R;
import static java.lang.Double.parseDouble;
import static java.lang.String.valueOf;
import static final1.project.app.main.SharedPreference.tv_list_now;
import static final1.project.app.main.Utils.REQUEST_TURN_ON_GPS;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemLongClickListener {

    public final static String TAG2 = "***faris***";
    Activity myActivity;
    update_adapter thread1;
    public BluetoothAdapter mBluetoothAdapter;
    public static final int REQUEST_TURN_ON_BT = 1;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION_ACCESS = 11;

    //الاربع اسطر التالية لتخزين بيانات البيكون المكتشفه وعرضها في الشاشه
    public static HashMap<Identifier, Beacon_Device> mBTDevicesHashMap;
    public static ArrayList<Beacon_Device> mBTDevicesArrayList;
    public static ArrayList<Beacon_Device> selected_one_beacon_ArrayList;

    public ListAdapter_Beacon_Devices adapter;
    public ListAdapter_Beacon_Devices adapter_one_beacon;
    public ListView listView;
    private Button btn_Scan;
    public static String status = "";
    public static String selected_becon_name = "";
    public static String selected_becon_address = "";

    //الاريع اسطر التالية لتخزين قائمة البيكون المفضله وعرضها في الاسبنر
    Spinner Subjects_spinner;
    public static List<String> spinnerArray = new ArrayList<>();
    public static List<String> UUIDsArray = new ArrayList<>();
    public ArrayAdapter<String> spinner_adapter;

    EditText etxt_typed_uuid;
    private boolean isSpinnerTouched = false;
    static boolean updating_adapter;
    static boolean is_first_click=true;
    public static boolean is_BT_enabled =true;
    public static boolean is_GPS_enabled=true;

    ////////&&&&//////&&&&//////&&&&//////&&&&بداية تعاريف العقل المدبر&&&&////////&&&&////////&&&&////////
    //constants of status for Advertise
    static long i_looking_for_my_lost_beacon_st= 111L;
    static long i_found_your_beacon_st= 222L;
    static long i_ready_to_help_st= 123L;
    static long searching_for_your_lost_beacon_st= 150L;

    //declarations flags of app mode for process control
    static boolean i_looking_for_my_lost_beacon_flag=false;
    static boolean i_found_your_beacon_flag=false;
    static boolean i_ready_to_help_flag=true;
    static boolean searching_for_your_lost_beacon_flag=false;


    static String lost_beacon_uuid="";
    public static int my_app_id=54321;
    static String lost_beacon_rssi="";                      //the RSSI between lost beacon and Assistant Device
    static String lost_beacon_distance="";                  //the Distance between lost beacon and Assistant Device
    static int rssi_between_finder_assistant=0;             //the RSSI between Finder Device and Assistant Device
    static double distance_between_finder_assistant=0.0;     //the Distance between Finder Device and Assistant Device
    String total_lost_beacon_distance="";                   //sum of lost_beacon_distance and distance_between_finder_assistant

    Intent scan_ble_service_intent ;
    Intent update_adapter_service;

    ////////&&&&//////&&&&//////&&&&//////&&&&نهاية تعاريف العقل المدبر&&&&////////&&&&////////&&&&////////

    ////////******بداية تعريفات تطبيق بيكون ترانزميتر******////////
    boolean brain_is_busy = false;
    public static String default_UUID = "dddddddd-1234-dddd-1234-dddddddddddd";
    public static String default_major = "606";
    public static String default_minor = "707";
    public static int default_manufacturer = my_app_id;
    public static Long[] default_DataFields ;

    Beacon beacon;
    BeaconParser beaconParser;
    BeaconTransmitter beaconTransmitter;
    String currentuuid,currentmajorValue,currentminorValue;
    String parserLayout ="m:2-3=beac,i:4-19,i:20-21,i:22-23,p:24-24,d:25-25";//AltBeacon
    ////////******نهاية تعريفات تطبيق بيكون ترانزميتر******////////

    ////////&&&&//////&&&&//////&&&&//////&&&&بداية دوال العقل المدبر&&&&////////&&&&////////&&&&////////

    public class MyAsyncTask extends AsyncTask<Void, Void, Void> {

        @Override
        protected void onPreExecute() {

        }
        @Override
        protected Void  doInBackground(Void... params) {

                        if (scan_ble_service.is_receive_my_app_advertise){
                            myActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if(!brain_is_busy)
                                    check_and_decision_making(scan_ble_service.mBeacon);
                                }
                            });
                        }

            return null;
        }
        protected void onProgressUpdate(Void... progress) {
        }
        protected void onPostExecute(Void  result2){
            new Handler().postDelayed(new Runnable() {
                public void run() {
                    new MyAsyncTask().execute();
                }
            }, 1000);
        }
    }

    //داله تشغل فلاق واحد وتطفي بقية الفلاقز
    public static void change_app_mode_to(String current_mode ){

        if(current_mode=="i_ready_to_help_flag"){
            i_looking_for_my_lost_beacon_flag=false;
            i_found_your_beacon_flag=false;
            i_ready_to_help_flag=true;
            searching_for_your_lost_beacon_flag=false;
        }else if(current_mode=="i_looking_for_my_lost_beacon_flag"){
            i_looking_for_my_lost_beacon_flag=true;
            i_found_your_beacon_flag=false;
            i_ready_to_help_flag=false;
            searching_for_your_lost_beacon_flag=false;
        }else if(current_mode=="i_found_your_beacon_flag"){
            i_looking_for_my_lost_beacon_flag=false;
            i_found_your_beacon_flag=true;
            i_ready_to_help_flag=false;
            searching_for_your_lost_beacon_flag=false;
        }else if(current_mode=="searching_for_your_lost_beacon_flag"){
            i_looking_for_my_lost_beacon_flag=false;
            i_found_your_beacon_flag=false;
            i_ready_to_help_flag=false;
            searching_for_your_lost_beacon_flag=true;
        }
    }

    //الدالة التالية لمعالجة نتائج البحث
    public void check_and_decision_making(Beacon mBeacon) {
        //mBeacon تحتوي على بيانات البث من احد الاجهزة بواسطة تطبيقنا
       brain_is_busy=true;

        //استخراج بيانات البث من تطبيقنا
        String UUID = mBeacon.getId1().toString();//قيمة اليو يو اي دي اللي بثها التطبيق إما ان تكون رقم البيكون المفقود او تكون القيمة الافتراضيه لليو يو اي دي حق تطبيقنا
        int rssi = mBeacon.getRssi();//قيمة الار اس اس اي بين التطبيق اللي بث وبين التطبيق اللي استقبل البث
        String Major = mBeacon.getId2().toString();//قيمة الار اس اس اي بين التطبيق اللي بث وبين البيكون المفقود
        String Minor = mBeacon.getId3().toString();//المسافه بين التطبيق اللي بث وبين البيكون المفقود
        double distance = mBeacon.getDistance();//المسافه بين التطبيق اللي يبث والتطبيق اللي استقبل البث
        long DataField = 0L;
        if (mBeacon.getDataFields().size() > 0)
            DataField = mBeacon.getDataFields().get(0);//فيها حالة الجهاز اللي بث من تطبيقنا

        if (i_ready_to_help_flag) {//لو كان التطبيق في وضعية انا جاهز للمساعده
            transmit_ready_to_help();//اعلن اني جاهز للمساعده في البحث
            if (DataField == i_looking_for_my_lost_beacon_st) {//لوحصل بث لتطبيقنا حالته انا ابحث عن بيكون
                Log.d(TAG2, "i found some one need to help");
                lost_beacon_uuid = UUID;
                change_app_mode_to("searching_for_your_lost_beacon_flag");
                transmit_searching_for_your_beacon();//اعلن اني قاعد ابحث عن البيكون اللي رقمه في لوست بيكون يو يو اي دي
                if (mBTDevicesHashMap.containsKey(mBeacon.getId1())) {
                    Log.d(TAG2, "i was see your beacon in my range");
                    Beacon_Device beaconDevice = mBTDevicesHashMap.get(mBeacon.getId1());
                    lost_beacon_rssi = valueOf(beaconDevice.getRssi());
                    lost_beacon_distance = "30";
                    change_app_mode_to("i_found_your_beacon_flag");
                    transmit_found_your_beacon();
                } else {
                    Log.d(TAG2, "i did not see your beacon in my range before, i will scan again");
                }
            }
        }else if (i_looking_for_my_lost_beacon_flag) {
            //لو كان التطبيق في وضعية انا ابحث عن بيكون
            transmit_i_looking();
            if (DataField == i_found_your_beacon_st && UUID.equals(lost_beacon_uuid)) {//لو حصل بث لتطبيقنا حالته انا وجدت البيكون وكان رقم البيكون يوافق رقم البيكون اللي ابحث عنه//
                Log.d(TAG2, "alhamd lillah some one found my beacon");
                lost_beacon_rssi = Major;
                lost_beacon_distance = Minor;
                rssi_between_finder_assistant = rssi;
                distance_between_finder_assistant = distance;
                display_expanded_scan_result();
                change_app_mode_to("i_ready_to_help_flag");
               default_UUID=lost_beacon_uuid;
                transmit_ready_to_help();
            }

                if (DataField == searching_for_your_lost_beacon_st && UUID.equals(lost_beacon_uuid)) {
                    Log.d(TAG2, "alhamd lillah some one shearching now for my beacon");
                }

        }else if (i_found_your_beacon_flag) {
            transmit_found_your_beacon();
            if (DataField == i_ready_to_help_st && UUID == lost_beacon_uuid) {//لو حصل بث لتطبيقنا حالته انا جاهز للمساعده في البحث وكان رقم البيكون يوافق رقم البيكون المفقود الذي وجدته وقاعد ابث بياناته//
                Log.d(TAG2, "i will stop advertising of lost beacon data, because the searcher has been receive the data ");
                change_app_mode_to("i_ready_to_help_flag");
                transmit_ready_to_help();
            }

        }else if (searching_for_your_lost_beacon_flag) {
                //هنا مايتم التعامل مع بيانات البث من تطبيقنا والموجود في mBeacon لان الجهاز هذا مشغول في البحث ومو فاضي لاستقبال عمليات اخرى الا اذا حصصل جهاز قاعد يبث انه جاهز ويبث اليو يو اي دي اللي قاعد انا ابحث عنه فيصير اعرف انه لقى البيكون حقه فاوقف انا البحث
            transmit_searching_for_your_beacon();
            if (DataField == i_ready_to_help_st && UUID == lost_beacon_uuid) {//لو حصل بث لتطبيقنا حالته انا جاهز للمساعده في البحث وكان رقم البيكون يوافق رقم البيكون المفقود الذي قاعد ابحث عنه//
                Log.d(TAG2, "i will stop advertising of lost beacon data, because the searcher has been found his beacon by other assistant ");
                change_app_mode_to("i_ready_to_help_flag");
                transmit_ready_to_help();
            }
        }
        brain_is_busy = false;
    }

    //الدوال التالية لمعالجة عمليات البث
    public void transmit_ready_to_help(){
        change_app_mode_to("i_ready_to_help_flag");
        default_DataFields= new Long[]{i_ready_to_help_st};
        transmit_beacon();
        Log.d(TAG2, "i has been advertise i_ready_to_help_st(123)<>with UUID: "+default_UUID);
    }

    public void transmit_i_looking(){
        change_app_mode_to("i_looking_for_my_lost_beacon_flag");
        default_DataFields= new Long[]{i_looking_for_my_lost_beacon_st};
        default_UUID=lost_beacon_uuid;
        transmit_beacon();
        Log.d(TAG2, "i has been advertise i_looking_for_my_lost_beacon_st(111)<>with UUID: "+default_UUID);
    }

    public void transmit_searching_for_your_beacon(){
        change_app_mode_to("searching_for_your_lost_beacon_flag");
        default_DataFields= new Long[]{searching_for_your_lost_beacon_st};
        default_UUID=lost_beacon_uuid;
        transmit_beacon();
        Log.d(TAG2, "i has been advertise searching_for_your_lost_beacon_st(150)<>with UUID: "+default_UUID);
    }

    public void transmit_found_your_beacon(){
        change_app_mode_to("i_found_your_beacon_flag");
        default_DataFields= new Long[]{i_found_your_beacon_st};
        default_minor=lost_beacon_distance;
        default_major= lost_beacon_rssi;
        default_UUID=lost_beacon_uuid;
        transmit_beacon();
        Log.d(TAG2, "i has been advertise i_found_your_beacon_st(222)<>with UUID: "+default_UUID);
    }

    public void display_expanded_scan_result(){
        total_lost_beacon_distance=valueOf(parseDouble(lost_beacon_distance)+distance_between_finder_assistant) ;
        update_status(
                    "\n###########################"+
                        "\n"+"قطعة البيكون الخاصة بك قد تبعد عنك بمقدار: "+total_lost_beacon_distance+
                        "\n"+"علما بأن الجهاز الذي وجد البيكون الخاص بك يبعد عنك بمقدار: "+distance_between_finder_assistant+
                        "\n"+"والبيكون الخاص بك يبعد عن الجهاز المساعد بمقدار: "+lost_beacon_distance+
                        "\n"+"وقيمة RSSI بين البيكون والجهاز المساعد هي: "+lost_beacon_rssi+
                        "\n"+"وقيمة RSSI بينك وبين الجهاز المساعد هي: "+rssi_between_finder_assistant+
                        "\n"+"ورقم UUID الخاص بالبيكون المفقود الذي تبحث عنه هو: "+lost_beacon_uuid+
                        "\n###########################"
                    );
    }

    ////////&&&&//////&&&&//////&&&&//////&&&&//////&&&&نهاية دوال العقل المدبر&&&&////////&&&&////////
    //دالة البث مثل البيكون
    public void transmit_beacon() {

        if (beaconTransmitter != null) {
            beaconTransmitter.stopAdvertising();
            beaconTransmitter = null;
        }
        if (beaconTransmitter == null) {
            String major, minor, uuid;
            int manufacturer;
            Long[]DataFields;
            uuid = default_UUID;
            major = default_major;
            minor = default_minor;
            manufacturer=default_manufacturer;
            DataFields=default_DataFields;

            currentuuid=uuid;
            currentmajorValue=major;
            currentminorValue=minor;
            beacon = new Beacon.Builder()
                    .setMultiFrameBeacon(false)
                    .setId1(uuid)
                    .setId2(major)
                    .setId3(minor)
                    .setManufacturer(manufacturer) // It is for AltBeacon.  Change this for other beacon layouts
                    .setTxPower(-59)
                    .setDataFields(Arrays.asList(DataFields)) // Remove this for beacon layouts without d: fields
                    .build();

            // Change the layout below for other beacon types

            beaconParser = new BeaconParser().setBeaconLayout(parserLayout);

            beaconTransmitter = new BeaconTransmitter(this.getApplicationContext(), beaconParser);
            beaconTransmitter.startAdvertising(beacon, new AdvertiseCallback() {
                @Override
                public void onStartSuccess(AdvertiseSettings settingsInEffect) {
                    super.onStartSuccess(settingsInEffect);
                    Log.d(TAG2,"beacon Transmitting Success");
                }

                @Override
                public void onStartFailure(int errorCode) {
                    super.onStartFailure(errorCode);
                    Log.d(TAG2,"beacon Transmitting Failure");
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        change_app_mode_to("i_ready_to_help_flag");

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scan_ble_service_intent = new Intent(this, scan_ble_service.class);
        startService(scan_ble_service_intent);
        myActivity=this;
        updating_adapter = false;

        transmit_ready_to_help();//اعلن اني جاهز للمساعده في البحث

        is_first_click=true;
        //send this activity context to Utils class
        Utils.main_context(this);
        //send this activity context to Utils class

        // Use this check to determine whether BLE is supported on the device. Then
        // you can selectively disable BLE-related features.
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            update_status("BLE not supported");
            Utils.AlertDialog(this,"Sorry..\nyour device not support BLE");
        }

        update_status("App started");
        update_status(getString(R.string.ready));

        if (!Utils.check_turn_on_Bluetooth(mBluetoothAdapter))
        {
            Utils.request_turn_on_Bluetooth(this);
        }

        if (!Utils.checkLocatinPermission(this))
        {
            Utils.requestLocationPermission(this);
        }
        Utils.check_and_turn_on_GPS(this);

        Subjects_spinner= findViewById(R.id.spinner_favorite_beacon);
        int initialposition=Subjects_spinner.getSelectedItemPosition();
        Subjects_spinner.setSelection(initialposition, false);
        fill_spinner();
        Subjects_spinner.setOnTouchListener(spinnerOnTouch);

        mBTDevicesHashMap = new HashMap<>();
        mBTDevicesArrayList = new ArrayList<>();
        mBTDevicesHashMap.clear();
        mBTDevicesArrayList.clear();

        adapter = new ListAdapter_Beacon_Devices(this, R.layout.btle_device_list_item, mBTDevicesArrayList);
        listView = new ListView(this);
        listView.setOnItemLongClickListener(this);

        btn_Scan = findViewById(R.id.button_find);
        findViewById(R.id.button_find).setOnClickListener(this);
        new MyAsyncTask().execute();
    }

    @Override
        protected void onPause() {
        super.onPause();
        stopScan();
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopScan();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // Check which request we're responding to
        if (requestCode == REQUEST_TURN_ON_BT) {
            // Make sure the request was successful
            if (resultCode == RESULT_OK) {
                update_status("Thank you for turning on Bluetooth");
                is_BT_enabled =true;
            }
            else if (resultCode == RESULT_CANCELED) {
                update_status( "Please turn on Bluetooth to you can scan for Beacons");
                updating_adapter = false;
                is_BT_enabled =false;
            }
        }
        else if (requestCode == REQUEST_TURN_ON_GPS) {
            // Make sure the request was successful
            if (resultCode == RESULT_OK) {
                update_status("Thank you for turning on GPS");
                is_GPS_enabled =true;
            }
            else if (resultCode == RESULT_CANCELED) {
                update_status( "Please turn on GPS to you can scan for Beacons");
                updating_adapter = false;

                is_GPS_enabled =false;
            }
        }
    }

    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_LOCATION_ACCESS: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted, yay! Do the
                    update_status("Thank you for grant me ACCESS_FINE_LOCATION ");
                    is_GPS_enabled =true;
                } else {
                    // permission denied, boo! Disable the
                    update_status( "Please grant me ACCESS_FINE_LOCATION to you can scan for Beacons");
                    updating_adapter = false;
                    is_GPS_enabled =false;
                }
            }
        }
    }

    @Override
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        stopScan();

        selected_becon_name = mBTDevicesArrayList.get(position).getName();
        selected_becon_address = mBTDevicesArrayList.get(position).getUUID();
        update_status( "Below Beacon has selected:"+"\n"+"name= "+selected_becon_name+"\n"+"address= "+selected_becon_address);
        try {
            SharedPreference.Load_names_SharedPreferences(view);
            SharedPreference.Load_uuids_SharedPreferences(view);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        update_status(tv_list_now);
        // إظهار البوب اكتفيتي لتأكيد حقظ البيكون في المفضله ولتعديل اسمه
        FragmentTransaction manager=getFragmentManager().beginTransaction();
        popActivity pop = new popActivity();
        pop.show(manager, null);

        return false;
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {

            case R.id.button_find:
                update_status("Scan Button Pressed");
                if (!updating_adapter) {
                    updating_adapter =true;

                    if(is_first_click){
                       is_first_click=false;
                       ((ScrollView) findViewById(R.id.scrollView)).addView(listView);
                    }

                    if (!Utils.check_turn_on_Bluetooth(mBluetoothAdapter)) {
                        Utils.request_turn_on_Bluetooth(this);
                    }

                    if (!Utils.checkLocatinPermission(this)) {
                        Utils.requestLocationPermission(this);
                    }

                    if (Utils.checkLocatinPermission(this)) {
                        is_GPS_enabled =true;
                    }else is_GPS_enabled =false;

                    if (Utils.check_turn_on_Bluetooth(mBluetoothAdapter)) {
                        is_BT_enabled =true;
                    }else is_BT_enabled =false;

                    if(!is_BT_enabled&&!is_GPS_enabled) {
                        updating_adapter =false;
                        update_status("\n!!you cannot scan without enable Bluetooth and GPS!!");
                        Utils.AlertDialog(this,"!!you cannot scan without enable Bluetooth and GPS and grant the app location access!!\ndo that? ","Request Permissions","Yes","No");
                    }
                    if(updating_adapter &&etxt_typed_uuid.getText().length()==0){//اذا كانت خانة اليو يو اي دي فاضيه يبحث عن كل البيكون القريبه ويعرضها كلها
                        update_status("Scanning...");
                        btn_Scan.setText("Stop scan");
                        thread1= new update_adapter();
                        thread1.start();
                    }else if(updating_adapter &&etxt_typed_uuid.getText().length()>30) {//اذا كانت خانة اليو يو اي دي فيها رقم اطول من 30 خانه يبحث عن هذا الرقم ولا يظهر الا البيكون صاحب هذا الرقم لو كان موجود

                        if (mBTDevicesHashMap.containsKey(Identifier.parse(etxt_typed_uuid.getText().toString()))){
                            selected_one_beacon_ArrayList = new ArrayList<>();
                            selected_one_beacon_ArrayList.clear();
                            Beacon_Device selected_beacon = mBTDevicesHashMap.get(Identifier.parse(etxt_typed_uuid.getText().toString()));
                            selected_one_beacon_ArrayList.add(selected_beacon);
                            adapter_one_beacon = new ListAdapter_Beacon_Devices(this, R.layout.btle_device_list_item, selected_one_beacon_ArrayList);
                            adapter_one_beacon.notifyDataSetChanged();
                            listView.setAdapter(adapter_one_beacon);
                        }else{
                            lost_beacon_uuid=etxt_typed_uuid.getText().toString();
                            transmit_i_looking();
                        }
                    }
                }else {
                    btn_Scan.setText("Scan Again");
                    stopScan();
                }
                break;
            default:
                break;
        }
    }

    //الثريد التالي كله علشان يجلس يحدث قائمة البيكون المكتشفه في الشاشه
    class update_adapter extends Thread{
        public void run (){
            while (updating_adapter){
                myActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        adapter.notifyDataSetChanged();
                        listView.setAdapter(adapter);
                    }
                });
            }
        }
    }

    public void stopScan() {
        update_status("Scan stopped");
        updating_adapter = false;//ايقاف تحديث قائمة البيكون المكتشفه في الشاشه
        btn_Scan.setText("Start Scan");
    }

    private View.OnTouchListener spinnerOnTouch = new View.OnTouchListener() {
        public boolean onTouch(View v, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                isSpinnerTouched = true;
                fill_spinner();
            }
            return false;
        }
    };


    //دالة إضهار الحالة والاشعارات في تيكست فيو الحاله
    public  void update_status(String data) {
        TextView tv_Status =  findViewById(R.id.tv_status);
        status=data+"\n"+status;
        tv_Status.setText(status);
    }
    //بلك تعبئة الاسبنر
    public void fill_spinner(){

        Subjects_spinner= findViewById(R.id.spinner_favorite_beacon);
        View view = findViewById(R.id.activity_main);

        etxt_typed_uuid=findViewById(R.id.etxt_typed_uuid);
        try {
            spinnerArray = SharedPreference.Load_names_SharedPreferences(view);
            UUIDsArray=SharedPreference.Load_uuids_SharedPreferences(view);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        spinner_adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerArray);

        spinner_adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);//اختيار استايل القائمة المنسدله

        Subjects_spinner.setAdapter(spinner_adapter);

        //البلك التالي يحدد انت ضغطت على اي عنصر من القائمه
        Subjects_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {//دالة في جالة اختيار عنصر ماذا تريد ان تفعل
                if (isSpinnerTouched) {
                    etxt_typed_uuid.setText(UUIDsArray.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {//دالة في حالة لم يتم اختيار عنصر ماذا تريد ان تفعل
                Subjects_spinner.setSelected(true);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater my_menu=getMenuInflater();
        my_menu.inflate(R.menu.my_menu, menu);

        MenuItem about_Item = menu.findItem(R.id.About_menu_item);
        about_Item.setTitle("About");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        if (id==R.id.About_menu_item)
        {
            Intent i3 = new Intent(MainActivity.this, about_activity.class);
           startActivity(i3);
        }
        if (id==R.id.Log_menu_item)
        {

        }
        if (id==R.id.Favorites_menu_item)
        {
        }
        if (id==R.id.App_Setting_menu_item)
        {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Uri uri = Uri.fromParts("package", this.getPackageName(), null);
            intent.setData(uri);
            this.startActivity(intent);
        }
        if (id==R.id.Clear_menu_item)
        {
            Utils.deleteAppData();
        }
        return super.onOptionsItemSelected(item);
    }
}
