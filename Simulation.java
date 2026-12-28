package uk.kes.etch;
import java.util.*;
/** Interprets the subset of G-code emitted by Engine. Times exclude homing and file transfer. */
final class Simulation implements Engine.Sink {
 float[] x=new float[1024],y=new float[1024],seconds=new float[1024];
 int[] power=new int[1024];
 int count,bytes;
 double rapid,engraved,total;
 Simulation(Burn job)throws Exception{
  x[0]=(float)job.e.X(0);y[0]=(float)(55-job.e.Y(0));
  job.e.job(job.mode,job.rs,job.rp*10,job.vs,job.vp*10,this);
  if(engraved==0)throw new IllegalArgumentException("No powered moves");
 }
 public void send(String line)throws Exception{
  if(Thread.currentThread().isInterrupted())throw new InterruptedException();
  bytes+=line.length()+1;
  if(bytes>12000000)throw new IllegalArgumentException("Job exceeds 12 MB");
  boolean fast=line.startsWith("G0 ");
  if(!fast&&!line.startsWith("G1 "))return;
  float u=x[count],v=y[count];int rate=fast?1000:0,s=-1;
  for(int i=3;i<line.length();){
   int j=line.indexOf(' ',i);if(j<0)j=line.length();
   String value=line.substring(i+1,j);
   switch(line.charAt(i)){
    case 'X':u=Float.parseFloat(value);break;
    case 'Y':v=Float.parseFloat(value);break;
    case 'F':rate=Integer.parseInt(value);break;
    case 'S':s=Integer.parseInt(value);break;
   }
   i=j+1;
  }
  if(s<0||rate<=0||fast!=(s==0))throw new IllegalArgumentException("Unexpected motion");
  double distance=Math.hypot(u-x[count],v-y[count]);
  if(distance==0)return;
  if(fast)rapid+=distance;else engraved+=distance;
  if(++count==x.length){
   x=Arrays.copyOf(x,count*2);y=Arrays.copyOf(y,count*2);
   power=Arrays.copyOf(power,count*2);seconds=Arrays.copyOf(seconds,count*2);
  }
  total+=60*distance/rate;
  x[count]=u;y[count]=v;power[count]=s;seconds[count]=(float)total;
 }
}
