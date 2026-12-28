package uk.kes.etch;
import android.app.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.util.Locale;

/** Animates the offline simulation. Its cursor represents planned motion, independent of Head. */
final class SimulatorView extends View {
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Bitmap trace=Bitmap.createBitmap(1100,1100,Bitmap.Config.ARGB_8888);
 final Canvas plot=new Canvas(trace);
 final TextView status;
 final Button play;
 Simulation sim;
 int completed,rate=16;
 long last;
 double elapsed;
 boolean paused,closed;
 boolean travel=true;
 Thread worker;
 SimulatorView(Activity a,TextView state,Button button){
  super(a);status=state;play=button;plot.scale(20,20);plot.translate(0,55);plot.scale(1,-1);
 }
 static void open(Main a,Burn job){
  LinearLayout panel=a.column();panel.setPadding(a.dp(12),a.dp(6),a.dp(12),a.dp(4));
  TextView title=new TextView(a);title.setText("Simulation   /   Offline");title.setTextSize(18);title.setTextColor(a.teal);panel.addView(title);
  TextView stats=new TextView(a);stats.setText("Preparing toolpath…");stats.setTextSize(14);panel.addView(stats);
  LinearLayout bar=new LinearLayout(a);
  Button play=new Button(a),rate=new Button(a),restart=new Button(a);
  for(Button b:new Button[]{play,rate,restart}){a.skin(b,a.panel,a.cream);b.setTextSize(13);bar.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
  play.setText("Pause");rate.setText("16×");restart.setText("Restart");
  TextView status=new TextView(a);status.setTextSize(14);
  SimulatorView view=new SimulatorView(a,status,play);
  panel.addView(view,new LinearLayout.LayoutParams(-1,0,1));panel.addView(status);panel.addView(bar);
  CheckBox fast=new CheckBox(a);fast.setText("Show blue laser-off travel");fast.setChecked(true);panel.addView(fast);
  fast.setOnCheckedChangeListener((b,v)->{view.travel=v;view.trace.eraseColor(0);view.completed=0;view.invalidate();});
  play.setOnClickListener(v->{if(view.sim==null)return;
   if(view.completed==view.sim.count)view.restart();
   else{view.paused=!view.paused;view.last=SystemClock.uptimeMillis();play.setText(view.paused?"Play":"Pause");view.invalidate();}});
  restart.setOnClickListener(v->view.restart());
  rate.setOnClickListener(v->{view.rate=view.rate==1?4:view.rate==4?16:view.rate==16?64:view.rate==64?256:1;rate.setText(view.rate+"×");});
  Dialog dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
  dialog.setContentView(panel);panel.setBackgroundColor(a.ink);
  panel.setOnApplyWindowInsetsListener((v,i)->{int d=a.dp(12);v.setPadding(d+i.getSystemWindowInsetLeft(),d+i.getSystemWindowInsetTop(),d+i.getSystemWindowInsetRight(),d+i.getSystemWindowInsetBottom());return i;});
  Button close=new Button(a);a.skin(close,a.teal,a.ink);close.setText("Close simulation");close.setOnClickListener(v->dialog.dismiss());panel.addView(close);
  dialog.setOnDismissListener(d->{view.closed=true;view.worker.interrupt();});
  view.worker=new Thread(()->{
   try{
    Simulation data=new Simulation(job);
    a.runOnUiThread(()->{if(view.closed)return;
     stats.setText(String.format(Locale.UK,"Engrave %.1f mm   ·   Travel %.1f mm\n~%d min %02d s at nominal speeds",data.engraved,data.rapid,(int)data.total/60,(int)data.total%60));
     view.sim=data;view.restart();});
   }catch(Exception ex){a.runOnUiThread(()->{if(!view.closed)stats.setText(ex.getMessage());});}
  });
  dialog.show();view.worker.start();
 }
 void restart(){completed=0;elapsed=0;trace.eraseColor(0);paused=false;last=SystemClock.uptimeMillis();play.setText("Pause");invalidate();}
 void stroke(Canvas c,int i,float x,float y){
  int power=sim.power[i];if(power==0&&!travel)return;
  pen.setColor(power==0?0x995197ff:Color.argb(Math.min(255,32+power*223/1000),22,16,10));
  pen.setStrokeWidth(power==0?.075f:.1f);c.drawLine(sim.x[i-1],sim.y[i-1],x,y,pen);
 }
 protected void onDraw(Canvas c){
  Simulation s=sim;if(s==null)return;
  long now=SystemClock.uptimeMillis();
  if(!paused)elapsed=Math.min(s.total,elapsed+Math.min(100,now-last)*rate/1000.0);last=now;
  while(completed<s.count&&(s.seconds[completed+1]<=elapsed||elapsed>=s.total)){
   int i=++completed;stroke(plot,i,s.x[i],s.y[i]);
  }
  float side=Math.min(getWidth(),getHeight())-8;if(side<=0)return;
  c.translate((getWidth()-side)/2,(getHeight()-side)/2);c.scale(side/55,side/55);
  pen.setColor(0xfffff6de);c.drawRect(0,0,55,55,pen);
  c.drawBitmap(trace,null,new RectF(0,0,55,55),new Paint(Paint.FILTER_BITMAP_FLAG));
  c.translate(0,55);c.scale(1,-1);
  float x=s.x[completed],y=s.y[completed];int power=0;
  if(completed<s.count){
   int i=completed+1;float f=(float)((elapsed-s.seconds[completed])/(s.seconds[i]-s.seconds[completed]));
   x+=(s.x[i]-x)*f;y+=(s.y[i]-y)*f;power=s.power[i];stroke(c,i,x,y);
   if(!paused)postInvalidateDelayed(33);
  }else{paused=true;play.setText("Replay");}
  pen.setColor(power>0?0xffff5820:0xff116be8);c.drawCircle(x,y,.55f,pen);
  status.setText(String.format(Locale.UK,"%d%%   ·   X %.1f   Y %.1f   ·   %s",(int)(100*elapsed/s.total),x,y,completed==s.count?"Done":power==0?"Travel":String.format(Locale.UK,"%.1f%% power",power/10.0)));
 }
}
