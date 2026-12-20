package final1.project.app.main;

import android.app.DialogFragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import final1.project.app.ble_expanded.R;

import static final1.project.app.main.MainActivity.selected_becon_address;
import static final1.project.app.main.MainActivity.selected_becon_name;
import static final1.project.app.main.SharedPreference.StoreAtSharedPreferences;

public class popActivity extends DialogFragment implements View.OnClickListener{

    View view;
    Button bu_save;
    EditText new_beacon_name;
    TextView tv_address ;
    TextView tv3;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState){

        view=inflater.inflate(R.layout.pop_activity, container, false);

        bu_save=view.findViewById(R.id.bu_save);
        new_beacon_name = view.findViewById(R.id.new_beacon_name);
        tv_address =  view.findViewById(R.id.beacon_address);
        tv3 = view.findViewById(R.id.textView3);

        bu_save.setOnClickListener(this);

        new_beacon_name.setText(selected_becon_name);
        tv_address.setText(selected_becon_address);

        return view;
    }

    @Override
    public void onClick(View v) {
        String beacon_name=new_beacon_name.getText().toString();
        String beacon_address=tv_address.getText().toString();
        if(beacon_address.length()>0) {
            if (beacon_name.length() > 0) {
                MainActivity ma = (MainActivity) getActivity();
                StoreAtSharedPreferences(v, beacon_name, beacon_address);
                ma.update_status("Below beacon has saved: " + "\n" + "name= " + beacon_name + "\n" + "address= " + beacon_address);
                this.dismiss();
            } else  {
                    tv3.setText("Please name your beacon");
                    tv3.setTextColor(getResources().getColor((R.color.red)));
                    }
        }else   {
                tv3.setText("Please enter UUID address of your beacon");
                tv3.setTextColor(getResources().getColor((R.color.red)));
                }
    }
}
