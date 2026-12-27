package id.ecliptify;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
public class Main extends Activity{
 SharedPreferences s;
 TextView state,action,preview,toggle;
 LinearLayout log;
 Crystal paper; int ink=0xff142332,soft=0xff394e60,mint=0xff145787;
 int d(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 LinearLayout box(boolean row){
 LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void put(LinearLayout parent,View v,int gap){
 LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=d(gap);parent.addView(v,p);}
 TextView label(String str,int size,int color){
 TextView t=new TextView(this);t.setText(str);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create("sans-serif-medium",0));return t;}
 GradientDrawable glass(int a,int b,int r){
 GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(d(r));g.setStroke(1,0x69ffffff);return g;}
 LinearLayout card(LinearLayout body){
 LinearLayout l=paper.sheet();l.setPadding(d(19),d(15),d(19),d(15));put(body,l,12);return l;}
 TextView button(String str){
 TextView t=label(str,15,-1);t.setGravity(17);t.setMinHeight(d(48));t.setBackground(glass(0xff263c4f,0xff172634,26));return t;}
 void slider(LinearLayout c,String title,String key,int min,int max,int def,String unit){
 LinearLayout r=box(true);put(c,r,4);r.addView(label(title,16,ink),new LinearLayout.LayoutParams(0,-2,1));
 int value=s.getInt(key,def);TextView n=label(value+unit,14,mint);r.addView(n);
 SeekBar bar=new SeekBar(this);bar.setContentDescription(title);bar.setMax(max-min);bar.setProgress(value-min);bar.setMinimumHeight(d(48));
 bar.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));bar.setThumbTintList(android.content.res.ColorStateList.valueOf(-1));put(c,bar,0);
 bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
 public void onProgressChanged(SeekBar b,int i,boolean user){n.setText((i+min)+unit);save(key,i+min);}
 public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
 }
 void save(String k,int i){s.edit().putInt(k,i).apply();style();}
 void style(){Lens.paint(preview,s);preview.setTextSize(s.getInt("size",12));if(Lens.live!=null)Lens.live.refresh();}
 public void onCreate(android.os.Bundle b){
 super.onCreate(b);s=Lens.prefs(this);
 getWindow().setStatusBarColor(0xffe4ebef);getWindow().setNavigationBarColor(0xffe4ebef);
 getWindow().getDecorView().setSystemUiVisibility(8192|16);
 FrameLayout root=new FrameLayout(this);setContentView(root);
 paper=new Crystal(this);root.addView(paper);
 ScrollView sc=new ScrollView(this);root.addView(sc);LinearLayout body=box(false);sc.addView(body);body.setPadding(d(19),d(20),d(19),d(40));
 sc.getViewTreeObserver().addOnScrollChangedListener(()->{for(int i=0;i<body.getChildCount();i++)body.getChildAt(i).invalidate();});
 TextView title=label("Ecliptify",35,ink);title.setTypeface(Typeface.DEFAULT_BOLD);title.setLetterSpacing(-.035f);put(body,title,0);
 LinearLayout first=card(body);
 state=label("",18,ink);put(first,state,0);
 put(first,label("Lihat paket dan activity di atas aplikasi lain.",14,soft),4);
 action=button("");put(first,action,13);action.setOnClickListener(v->{
 if(Lens.live==null){s.edit().putBoolean("on",true).apply();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
 else{s.edit().putBoolean("on",!s.getBoolean("on",true)).apply();Lens.live.refresh();status();}});
 put(body,label(" Panel melayang",20,ink),20);
 preview=label("id.ecliptify\nid.ecliptify.Main",12,ink);preview.setTypeface(Typeface.MONOSPACE);preview.setPadding(d(20),d(14),d(20),d(14));preview.setGravity(17);
 LinearLayout.LayoutParams sample=new LinearLayout.LayoutParams(-2,-2);sample.gravity=17;sample.topMargin=d(15);body.addView(preview,sample);
 TextView hint=label("Geser untuk pindah · Ketuk untuk salin",13,soft);hint.setGravity(17);put(body,hint,8);
 LinearLayout c=card(body);
 slider(c,"Ukuran teks","size",10,20,12," sp");slider(c,"Kepekatan","alpha",35,100,85,"%");
 LinearLayout tones=box(true);put(c,tones,5);
 String[] names={"Bening","Asap","Es"};
 for(int i=0;i<3;i++){
 final int j=i;TextView t=label(names[i],14,ink);t.setGravity(17);
 LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,d(48),1);lp.setMargins(d(2),0,d(2),0);tones.addView(t,lp);
 t.setOnClickListener(v->{save("tone",j);highlight(tones);});}
 highlight(tones);
 LinearLayout history=box(false);history.setPadding(d(6),d(12),d(6),0);put(body,history,0);LinearLayout header=box(true);put(history,header,0);
 header.addView(label("Riwayat",20,ink),new LinearLayout.LayoutParams(0,-2,1));
 TextView clear=label("Hapus",14,mint);clear.setMinHeight(d(48));clear.setGravity(17);header.addView(clear);clear.setOnClickListener(v->{Lens.history.clear();rows();});
 log=box(false);put(history,log,0);
 put(body,label("Maksimal 20 entri di memori. Riwayat dihapus saat pemantauan dijeda.",13,soft),16);
 style();}
 void highlight(LinearLayout l){for(int i=0;i<3;i++){
 int color=i==s.getInt("tone",0)?0xfaffffff:0x20557788;GradientDrawable g=glass(color,color,24);
 if(i==s.getInt("tone",0))g.setStroke(d(1),0x99ffffff);l.getChildAt(i).setBackground(g);}}
 void status(){
 boolean ready=Lens.live!=null,on=ready&&s.getBoolean("on",true);
 state.setText(on?"Pemantauan aktif":ready?"Pemantauan dijeda":"Pemantauan belum aktif");
 action.setText(on?"Jeda pemantauan":ready?"Lanjutkan":"Buka aksesibilitas");rows();}
 void rows(){
 log.removeAllViews();if(Lens.history.isEmpty())put(log,label("Belum ada activity.",14,soft),4);
 for(String entry:Lens.history){TextView t=label(entry,13,soft);t.setPadding(0,d(9),0,d(9));t.setOnClickListener(v->Lens.copy(this,entry));put(log,t,2);}}
 protected void onResume(){super.onResume();Lens.page=this;status();}
 protected void onPause(){Lens.page=null;super.onPause();}
}
