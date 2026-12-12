package com.phonebridge.companion;
import android.accessibilityservice.*;import android.graphics.Path;import android.os.Bundle;import android.view.accessibility.AccessibilityNodeInfo;import com.google.gson.JsonObject;
public class RemoteAccessibilityService extends AccessibilityService {
 private static RemoteAccessibilityService instance;
 @Override protected void onServiceConnected(){instance=this;}
 @Override public void onAccessibilityEvent(android.view.accessibility.AccessibilityEvent e){}
 @Override public void onInterrupt(){}
 @Override public void onDestroy(){if(instance==this)instance=null;super.onDestroy();}
 static void handle(JsonObject c){if(instance==null)return;String t=c.has("type")?c.get("type").getAsString():"";int w=instance.getResources().getDisplayMetrics().widthPixels,h=instance.getResources().getDisplayMetrics().heightPixels;
 switch(t){case "back":instance.performGlobalAction(GLOBAL_ACTION_BACK);break;case "home":instance.performGlobalAction(GLOBAL_ACTION_HOME);break;
 case "tap":{Path p=new Path();p.moveTo(c.get("x").getAsFloat()*w,c.get("y").getAsFloat()*h);instance.dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,80)).build(),null,null);break;}
 case "swipe":{Path p=new Path();p.moveTo(c.get("x1").getAsFloat()*w,c.get("y1").getAsFloat()*h);p.lineTo(c.get("x2").getAsFloat()*w,c.get("y2").getAsFloat()*h);long d=c.has("duration")?c.get("duration").getAsLong():300;instance.dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,d)).build(),null,null);break;}
 case "text":{AccessibilityNodeInfo root=instance.getRootInActiveWindow();if(root!=null){AccessibilityNodeInfo f=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(f!=null){CharSequence old=f.getText();String addition=c.get("text").getAsString();Bundle b=new Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,(old==null?"":old.toString())+addition);f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);f.recycle();}root.recycle();}break;}}
 }
}