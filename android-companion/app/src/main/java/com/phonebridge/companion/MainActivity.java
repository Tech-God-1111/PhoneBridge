package com.phonebridge.companion;
import android.app.Activity;import android.content.Intent;import android.media.projection.MediaProjectionManager;import android.os.Bundle;import android.provider.Settings;import android.widget.*;
public class MainActivity extends Activity {
 private static final int REQUEST=4102;private EditText host;
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,40,32,32);
 TextView title=new TextView(this);title.setText("PhoneBridge Companion");title.setTextSize(24);
 TextView help=new TextView(this);help.setText("USB: keep 127.0.0.1:8765 after the desktop agent creates the ADB reverse tunnel. Wi-Fi support requires a LAN-enabled authenticated agent.");
 host=new EditText(this);host.setSingleLine(true);host.setText("127.0.0.1:8765");
 Button access=new Button(this);access.setText("Enable remote-control accessibility");access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 Button start=new Button(this);start.setText("Start screen mirroring");start.setOnClickListener(v->{getSharedPreferences("phonebridge",0).edit().putString("agent",host.getText().toString().trim()).apply();MediaProjectionManager m=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);startActivityForResult(m.createScreenCaptureIntent(),REQUEST);});
 root.addView(title);root.addView(help);root.addView(host);root.addView(access);root.addView(start);setContentView(root);}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==REQUEST&&result==RESULT_OK&&data!=null){Intent s=new Intent(this,ProjectionService.class);s.putExtra("resultCode",result);s.putExtra("projectionData",data);androidx.core.content.ContextCompat.startForegroundService(this,s);finish();}}
}