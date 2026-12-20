package final1.project.app.main;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import final1.project.app.ble_expanded.R;

public class about_activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.about_page);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater my_menu=getMenuInflater();
        my_menu.inflate(R.menu.my_menu, menu);
        MenuItem about_Item = menu.findItem(R.id.About_menu_item);
        about_Item.setTitle("Home");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        if (id==R.id.About_menu_item)
        {
            Intent i3 = new Intent(about_activity.this, MainActivity.class);
            startActivity(i3);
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
        if (id==R.id.Favorites_menu_item)
        {

        }
        if (id==R.id.Log_menu_item)
        {

        }
        return super.onOptionsItemSelected(item);
    }
}