package uk.kes.etch;
import java.util.*;
class SimulationTest{
 public static void main(String[] args)throws Exception{
 int[] ink=new int[200];Arrays.fill(ink,20,30,255);Arrays.fill(ink,120,130,255);
 Simulation s=new Simulation(new Burn(new Engine(100,2,ink,128,10,true),0,600,70,0,0));
 assert s.count==4&&Math.abs(s.engraved-2)<.001&&s.rapid<2.11;
 assert s.power[2]==700&&s.power[4]==700;
 Random random=new Random(35);
 for(int t=0;t<200;t++){
 int w=50,h=20;int[] p=new int[w*h];
 for(int i=0;i<p.length;i++)if(i%w>8&&i%w<38&&i/w%4!=1)p[i]=random.nextInt(4)*85;
 Engine e=new Engine(w,h,p,128,5,false);
 Simulation a=new Simulation(new Burn(e,0,600,70,0,0));
 int[] rendered=new int[w*h];
 for(int i=1;i<=a.count;i++){
 int x=Math.round((a.x[i-1]-25)*10),u=Math.round((a.x[i]-25)*10);
 int row=Math.round((28.5f-a.y[i])*10-.5f);
 if(a.power[i]==0){assert i<a.count&&a.power[i+1]>0;continue;}
 for(int j=Math.min(x,u);j<Math.max(x,u);j++){assert rendered[row*w+j]==0;rendered[row*w+j]=a.power[i];}
 }
 for(int i=0;i<p.length;i++)assert rendered[i]==Math.round(p[i]*700/255f);
 }
 System.out.println("Simulated raster parity and outside margins PASS");
 }}
