package id.ecliptify;
import android.accessibilityservice.*;
import android.content.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.util.*;
public class Lens extends AccessibilityService {
 static Lens live;
 static Main page;
 static ArrayList<String> history=new ArrayList<>();
 WindowManager wm;
 WindowManager.LayoutParams p;
 TextView panel;
 String current;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("ui",0);}
 static void copy(Context c,String s){
 ((ClipboardManager)c.getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Activity",s));
 Toast.makeText(c,"Disalin",0).show();
 }
 public void onServiceConnected(){
 live=this;wm=getSystemService(WindowManager.class);
 p=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
 p.gravity=Gravity.TOP|Gravity.LEFT;p.x=dp(14);p.y=dp(95);
 panel=new TextView(this);panel.setPadding(dp(16),dp(10),dp(16),dp(10));panel.setTextColor(-1);panel.setTypeface(Typeface.MONOSPACE);
 panel.setOnClickListener(v->{if(current!=null)copy(this,current);});
 panel.setOnTouchListener(new View.OnTouchListener(){
 float x,y;int a,b;boolean drag;
 public boolean onTouch(View v,MotionEvent e){
 float dx=e.getRawX()-x,dy=e.getRawY()-y;
 switch(e.getActionMasked()){
 case 0:x=e.getRawX();y=e.getRawY();a=p.x;b=p.y;drag=false;break;
 case 2:if(Math.hypot(dx,dy)>dp(5))drag=true;
 if(drag){p.x=a+(int)dx;p.y=b+(int)dy;place();}break;
 case 1:if(!drag)v.performClick();break;
 }return true;}
 });
 refresh();if(page!=null)page.status();
 }
 void place(){
 if(panel.getParent()==null)return;
 android.util.DisplayMetrics m=new android.util.DisplayMetrics();wm.getDefaultDisplay().getMetrics(m);
 panel.setMaxWidth((int)(m.widthPixels*.88));
 p.x=Math.max(0,Math.min(p.x,m.widthPixels-panel.getWidth()));
 p.y=Math.max(0,Math.min(p.y,m.heightPixels-panel.getHeight()-dp(28)));
 wm.updateViewLayout(panel,p);
 }
 public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);if(panel!=null)panel.post(this::place);}
 void refresh(){
 SharedPreferences s=prefs(this);
 if(!s.getBoolean("on",true)){
 if(panel.getParent()!=null)wm.removeView(panel);history.clear();current=null;return;}
 panel.setTextSize(s.getInt("size",12));
 paint(panel,s);
 panel.setText(current==null?"Ecliptify · Menunggu jendela":current);
 if(panel.getParent()==null)wm.addView(panel,p);
 panel.post(this::place);
 }
 static int[] palette={0xfafcfd,0x1c2831,0xc4e6f8};
 static void paint(TextView t,SharedPreferences s){
 int tone=s.getInt("tone",0),a=s.getInt("alpha",85)*255/100;
 int color=palette[tone];t.setTextColor(tone==1?-1:0xff101d27);
 GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{(Math.min(255,a+48)<<24)|color,(a<<24)|color,(Math.min(255,a+28)<<24)|color});
 float d=t.getResources().getDisplayMetrics().density;
 g.setCornerRadius(22*d);g.setStroke(Math.round(d),0xdfffffff);t.setElevation(5*d);t.setBackground(g);
 }
 public void onAccessibilityEvent(AccessibilityEvent e){
 if(panel==null||panel.getParent()==null||e.getPackageName()==null||e.getClassName()==null)return;
 String cls=e.getClassName().toString();
 if(cls.startsWith("android.widget.")||cls.startsWith("android.view."))return;
 String name=e.getPackageName()+"\n"+cls;
 if(name.equals(current))return;
 current=name;panel.setText(name);panel.post(this::place);
 history.add(0,name);if(history.size()>20)history.remove(20);
 if(page!=null)page.rows();
 }
 public void onInterrupt(){}
 public void onDestroy(){
 if(panel!=null&&panel.getParent()!=null)wm.removeViewImmediate(panel);
 live=null;history.clear();if(page!=null)page.status();super.onDestroy();}
}
