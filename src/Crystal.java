package id.ecliptify;
import android.graphics.*;
import android.view.*;
import android.content.*;
import android.widget.*;
class Crystal extends View {
 Bitmap soft;
 Crystal(Context c){super(c);}
 protected void onSizeChanged(int w,int h,int a,int b){
 if(w*h==0)return;
 Bitmap small=Bitmap.createBitmap(Math.max(1,w/30),Math.max(1,h/30),Bitmap.Config.ARGB_8888);
 Canvas c=new Canvas(small);c.scale(small.getWidth()/(float)w,small.getHeight()/(float)h);
 paper(c,w,h);soft=small;
 }
 protected void onDraw(Canvas c){paper(c,getWidth(),getHeight());}
 void paper(Canvas c,float w,float h){
 Paint p=new Paint(3);
 c.drawColor(0xffe4ebef);
 float u=Math.max(w,h*.53f);
 for(int i=0;i<4;i++){
 c.save(); c.translate(w*(i%2==0?1.16f:-.33f),h*(.10f+i*.32f));c.rotate(i%2==0?35:-36);
 p.setShader(new RadialGradient(0,0,u,new int[]{0xffedf2f5,0xffcfdae2,0xffa0b5c5,0xffe1ebef,0xfffcffff,0xffb3c5d2,0x0092a9bc},new float[]{0,.45f,.69f,.78f,.8f,.81f,1},Shader.TileMode.CLAMP));
 c.scale(.77f,1.45f);c.drawCircle(0,0,u,p);c.restore();
 }}
 LinearLayout sheet(){
 return new LinearLayout(getContext()){
 Paint paint=new Paint(3);int[] pos=new int[2],base=new int[2];
 {setWillNotDraw(false);setOrientation(VERTICAL);}
 protected void onDraw(Canvas c){
 float w=getWidth(),h=getHeight(),d=getResources().getDisplayMetrics().density,r=26*d;
 RectF f=new RectF(d,d,w-d,h-d);
 Path path=new Path();path.addRoundRect(f,r,r,Path.Direction.CW);
 c.save();c.clipPath(path);
 if(soft!=null){
 getLocationInWindow(pos);Crystal.this.getLocationInWindow(base);
 float x=base[0]-pos[0],y=base[1]-pos[1];
 paint.setShader(null);paint.setStyle(Paint.Style.FILL);
 c.scale(1.04f,1.04f,w/2,h/2);
 c.drawBitmap(soft,null,new RectF(x,y,x+Crystal.this.getWidth(),y+Crystal.this.getHeight()),paint);}
 c.restore();
 paint.setStyle(Paint.Style.FILL);
 paint.setShader(new LinearGradient(0,0,w,h,new int[]{0xaaffffff,0x52ffffff,0x88ffffff},null,Shader.TileMode.CLAMP));
 c.drawRoundRect(f,r,r,paint);
 paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(d*1.3f);
 paint.setShader(new LinearGradient(0,0,w,h,new int[]{-1,0x50ffffff,0xffffffff,0x55ffffff,-1},null,Shader.TileMode.CLAMP));
 c.drawRoundRect(f,r,r,paint);
 }};
 }
}
