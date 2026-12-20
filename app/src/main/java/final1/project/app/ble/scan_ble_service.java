package final1.project.app.ble;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.Nullable;

import org.altbeacon.beacon.Beacon;
import org.altbeacon.beacon.BeaconConsumer;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.BeaconParser;
import org.altbeacon.beacon.Identifier;
import org.altbeacon.beacon.MonitorNotifier;
import org.altbeacon.beacon.RangeNotifier;
import org.altbeacon.beacon.Region;
import java.util.Collection;
import final1.project.app.main.MainActivity;
import static final1.project.app.main.MainActivity.mBTDevicesArrayList;
import static final1.project.app.main.MainActivity.mBTDevicesHashMap;
import static final1.project.app.main.MainActivity.status;

public class scan_ble_service extends Service implements BeaconConsumer {
    public static boolean is_receive_my_app_advertise=false;
    public static Beacon mBeacon;

    public final static String TAG2 = "***faris***";//مستخدم في إظهار اشعارات تطبيق بيكون ديستنس (إظهار تفاصيل البيكون المكتشفه)
    final Region region = new Region("myBeaons", null, null, null);
    public BeaconManager beaconManager;
    String parserLayout  ="m:2-3=beac,i:4-19,i:20-21,i:22-23,p:24-24,d:25-25";//AltBeacon
    String parserLayout1 ="m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24,d:25-25";//iBeacon
    String parserLayout2 ="m:2-3=0215,i:4-19,i:20-21,i:22-23,p:24-24";//iBeacon

        @Nullable
        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

        @Override
            public int onStartCommand(Intent intent, int flags, int startId) {
            //الاسطر التالي خاصة بتطبيق بيكون ديستنس
            beaconManager = BeaconManager.getInstanceForApplication(this);
            beaconManager.getBeaconParsers().add(new BeaconParser().setBeaconLayout(parserLayout));
            beaconManager.getBeaconParsers().add(new BeaconParser().setBeaconLayout(parserLayout1));
            beaconManager.getBeaconParsers().add(new BeaconParser().setBeaconLayout(parserLayout2));

            beaconManager.removeAllMonitorNotifiers();
            beaconManager.setRegionStatePersistenceEnabled(false);
            beaconManager.bind(this);
            return super.onStartCommand(intent, flags, startId);
        }

    @Override
    public void onBeaconServiceConnect() {
        beaconManager.setMonitorNotifier(new MonitorNotifier() {

            @Override
            public void didEnterRegion(Region region) {
                try {
                    status = "didEnterRegion" + "\n" + status;

                    beaconManager.startRangingBeaconsInRegion(region);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void didExitRegion(Region region) {

                try {
                    status = "didExitRegion" + "\n" + status;
                    beaconManager.stopRangingBeaconsInRegion(region);
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void didDetermineStateForRegion(int i, Region region) {
            }
        });


        beaconManager.setRangeNotifier(new RangeNotifier() {
            @Override
            public void didRangeBeaconsInRegion(Collection<Beacon> beacons, Region region) {
                for(Beacon oneBeacon : beacons)
                {
                    if(oneBeacon.getManufacturer()== MainActivity.my_app_id)
                    {
                        mBeacon=oneBeacon;
                        is_receive_my_app_advertise=true;
                    }else{
                    addDevice(oneBeacon);
                }
                }
            }
        });

        try {
            beaconManager.startMonitoringBeaconsInRegion(region);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
    //تخزين بيانات البيكون المكتشه والتي صادره من غير تطبيقنا في مصفوفتين
    public void addDevice(Beacon mBeacon) {
        Identifier UUID = mBeacon.getId1();
        if (!mBTDevicesHashMap.containsKey(UUID)) {
            Beacon_Device beaconDevice = new Beacon_Device(mBeacon);
            beaconDevice.setRSSI(mBeacon.getRssi());
            beaconDevice.setUUID(UUID.toString());
            beaconDevice.setMajor(mBeacon.getId2().toString());
            beaconDevice.setMinor(mBeacon.getId3().toString());
            beaconDevice.setDistance(mBeacon.getDistance());
            if(mBeacon.getDataFields().size()>0)
                beaconDevice.set_DataFields(mBeacon.getDataFields().get(0).toString());
            beaconDevice.setManufacturer(mBeacon.getManufacturer());
            beaconDevice.setBluetoothAddress(mBeacon.getBluetoothAddress());
            beaconDevice.setTxPower(mBeacon.getTxPower());

            mBTDevicesHashMap.put(UUID, beaconDevice);
            mBTDevicesArrayList.add(beaconDevice);
        }
        else {
            mBTDevicesHashMap.get(UUID).setRSSI(mBeacon.getRssi());
            mBTDevicesHashMap.get(UUID).setDistance(mBeacon.getDistance());
            mBTDevicesHashMap.get(UUID).setTxPower(mBeacon.getTxPower());
        }

    }

}
