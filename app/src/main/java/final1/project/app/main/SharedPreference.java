package final1.project.app.main;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import static final1.project.app.main.MainActivity.status;

public class SharedPreference  {

    public static String tv_list_now="";
    public static List<String>  names = new ArrayList<>();
    public static List<String> UUIDs = new ArrayList<>();
    static String preference_file_key ="ble_expanded_preferences";
    static String[] itemsNames5 = new String[0];
    static String[] itemsUUIDs6 = new String[0];
    static String[] itemsNames = new String[0];
    static String[] itemsUUIDs = new String[0];
    public static Date currentTime = Calendar.getInstance().getTime();

    public static void Store_last_session_data(View view ) {

        Context context = view.getContext();

        //استرجاع قيم الاسماء المحفوظه في اخر جلسه وحفضها في سيفيد نيمز
        SharedPreferences sharedPref5 = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        String namesString5 = sharedPref5.getString("names", "");

        if (namesString5.length() > 0) {
            itemsNames5 = namesString5.split(",");
        }
        List<String> saved_names5 = new ArrayList<String>();
        for (int i = 0; i < itemsNames5.length; i++) {
            //  if (!saved_names.contains(itemsNames5[i]))
            saved_names5.add(itemsNames5[i]);
        }
        //استرجاع قيم ارقام الماك المحفوظه في اخر جلسه وحفضها في سيفيد ماكز
        SharedPreferences sharedPref6 = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        String UUIDsString6 = sharedPref6.getString("UUIDs", "");
        if (UUIDsString6.length() > 0) {
            itemsUUIDs6 = UUIDsString6.split(",");
        }
        List<String> saved_uuids6 = new ArrayList<String>();
        for (int i2 = 0; i2 < itemsUUIDs6.length; i2++) {
            saved_uuids6.add(itemsUUIDs6[i2]);
        }

        //اخذ السيفيد نيمز والتي لا تحتوي على فواصل واضافتها الى نيمز مع فواصل
        SharedPreferences.Editor editor5 = sharedPref5.edit();
        editor5.clear();
        editor5.commit();
        for (int i = 0; i < saved_names5.size(); i++)
        {
            if (!names.contains(saved_names5.get(i)))
            {
                names.add(saved_names5.get(i));
                StringBuilder stringBuilder5 = new StringBuilder();
                for (String s : names)
                {
                    stringBuilder5.append(s);
                    stringBuilder5.append(",");
                }

                //اخذ النيمز واضافتها في الشيرد بريفرنس
                if(stringBuilder5.length()>0){
                    editor5.putString("names", stringBuilder5.toString());
                    editor5.commit();
                }

            }
        }

        //اخذ السيفيد ماكز والتي لا تحتوي على فواصل واضافتها الى ماكز مع فواصل
        SharedPreferences.Editor editor6 = sharedPref6.edit();
        editor6.clear();
        editor6.commit();
        for (int i = 0; i < saved_uuids6.size(); i++) {
            if (!UUIDs.contains(saved_uuids6.get(i)))
            {
                UUIDs.add(saved_uuids6.get(i));
                StringBuilder stringBuilder6 = new StringBuilder();
                for (String s : UUIDs)
                {
                    stringBuilder6.append(s);
                    stringBuilder6.append(",");
                }

                //اخذ الماكز واضافتها في الشيرد بريفرنس
                if(stringBuilder6.length()>0) {
                    editor6.putString("UUIDs", stringBuilder6.toString());
                    editor6.commit();
                }

            }
        }
    }

    public static void StoreAtSharedPreferences(View view ,String name,String address) {

        Store_last_session_data(view);
        names.add(name);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : names){
            stringBuilder.append(s);
            stringBuilder.append(",");
        }

        UUIDs.add(address);
        StringBuilder stringBuilder2 = new StringBuilder();
        for (String s2 : UUIDs){
            stringBuilder2.append(s2);
            stringBuilder2.append(",");
        }

        Context context = view.getContext();

        SharedPreferences sharedPref = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("names",stringBuilder.toString());
        editor.commit();

        SharedPreferences sharedPref2 = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor2 = sharedPref2.edit();
        editor2.putString("UUIDs",stringBuilder2.toString());
        editor2.commit();

        status="your beacon saved to favorite"+"\n"+status;
    }

    public static List<String> Load_names_SharedPreferences(View view) throws InterruptedException {

        Context context = view.getContext();

        SharedPreferences sharedPref3 = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        String namesString = sharedPref3.getString("names", "");
        if (namesString.length() > 0) {
            itemsNames = namesString.split(",");
        }
        List<String> items = new ArrayList<String>();
        for (int i = 0; i < itemsNames.length; i++) {
            items.add(itemsNames[i]);
        }

        return items;
    }

    public static List<String> Load_uuids_SharedPreferences(View view) throws InterruptedException {

        Context context = view.getContext();

        SharedPreferences sharedPref4 = context.getSharedPreferences(preference_file_key, Context.MODE_PRIVATE);
        String UUIDsString = sharedPref4.getString("UUIDs", "");
        if (UUIDsString.length() > 0) {
            itemsUUIDs = UUIDsString.split(",");
        }
        List<String> items2 = new ArrayList<String>();
        for (int i2 = 0; i2 < itemsUUIDs.length; i2++) {
            items2.add(itemsUUIDs[i2]);
        }
        return items2;
    }
}
