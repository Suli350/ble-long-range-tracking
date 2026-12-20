package final1.project.app.ble;

import org.altbeacon.beacon.Beacon;
import org.altbeacon.beacon.Identifier;

public class Beacon_Device extends Beacon  {

    private Beacon mBeacon;
    private int rssi;
    private String uuid;
    private String Major;
    private String Minor;
    private double Distance;
    private String DataFields;
    private int Manufacturer;
    private String BluetoothAddress;
    private int TxPower;

    public Beacon_Device(Beacon mBeacon) {
        this.mBeacon = mBeacon;
    }

    public Identifier getId1() {
        return this.mIdentifiers.get(0);
    }

    public String getName() {
        return mBeacon.getBluetoothName();
    }

    public void setUUID(String uuid) {
        this.uuid = uuid;
    }
    public String getUUID() {
        return uuid;
    }

    public void setRSSI(int rssi) {
        this.rssi = rssi;
    }
    public int getRSSI() {
        return rssi;
    }

    public void setMajor(String major) {
        this.Major = major;
    }
    public String getMajor() {
        return Major;
    }

    public void setMinor(String minor) {
        this.Minor = minor;
    }
    public String getMinor() {
        return Minor;
    }

    public void setManufacturer(int Manufacturer) {
        this.Manufacturer=Manufacturer;
    }
    public int getManufacturer() {
        return Manufacturer;
    }

    public void setDistance(double distance){
        this.Distance = distance;
    }
    public double getDistance(){
        return Distance;
    }

    public void set_DataFields(String DataFields) {
        this.DataFields=DataFields;
    }
    public String get_DataFields() {
        return DataFields;
    }

    public void setBluetoothAddress(String BluetoothAddress) {
        this.BluetoothAddress=BluetoothAddress;
    }
    public String getBluetoothAddress() {
        return BluetoothAddress;
    }

    public void setTxPower(int TxPower) {
        this.TxPower=TxPower;
    }
    public int getTxPower() {
        return TxPower;
    }

}
