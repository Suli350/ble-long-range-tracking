package final1.project.app.ble;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

import final1.project.app.ble_expanded.R;

public class ListAdapter_Beacon_Devices extends ArrayAdapter<Beacon_Device> {

    Activity activity;
    int layoutResourceID;
    ArrayList<Beacon_Device> devices;

    public ListAdapter_Beacon_Devices(Activity activity, int resource, ArrayList<Beacon_Device> objects) {
        super(activity.getApplicationContext(), resource, objects);
        this.activity = activity;
        layoutResourceID = resource;
        devices = objects;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            LayoutInflater inflater =
                    (LayoutInflater) activity.getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(layoutResourceID, parent, false);
        }

        Beacon_Device device = devices.get(position);
        String name = device.getName();
        String UUID = device.getUUID();
        int rssi = device.getRSSI();

        TextView tv = null;

        tv = convertView.findViewById(R.id.tv_name);
        if (name != null && name.length() > 0) {
            tv.setText(" Name= "+device.getName());
        }
        else {
            tv.setText(" No Name");
        }

        tv = convertView.findViewById(R.id.tv_rssi);
        tv.setText("RSSI= " + Integer.toString(rssi));

        tv = convertView.findViewById(R.id.tv_uuid);
        if (UUID != null&&UUID.length()>0 ) {
            tv.setText(" DataFields= "
                    +device.get_DataFields()
                    +(" Distance= "+device.getDistance())
                    +("\n Major= "+device.getMajor())
                    +("     Minor= "+device.getMinor().toString())
                    +("     TxPower= "+device.getTxPower())
                    +("\n Manufacturer= "+device.getManufacturer())
                    +(" Address= " +device.getBluetoothAddress())
                    +("\n UUID= "+device.getUUID().toString()));
        }
        else {
            tv.setText(" No UUID");
        }

        return convertView;
    }
}
