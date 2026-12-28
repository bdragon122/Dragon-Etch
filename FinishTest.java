package uk.kes.etch;
import java.util.*;
import java.io.*;
class FinishTest {
 public static void main(String[] args)throws Exception{
 int[] solid=new int[225];Arrays.fill(solid,255);
 for(int r=0;r<=5;r++){
 Engine e=new Engine(15,15,solid,128,1.5,true,6,r);
 assert e.paths.size()==1;
 double min=55,max=0;
 for(int p:e.paths.get(0)){min=Math.min(min,e.X(p));max=Math.max(max,e.X(p));}
 assert Math.abs(min-26.75-r*.1)<1e-6&&Math.abs(max-28.25+r*.1)<1e-6;
 }
 Random rng=new Random(1);
 for(int w=1;w<=24;w++)for(int h=1;h<=19;h++){
 int[] ink=new int[w*h];for(int i=0;i<ink.length;i++)ink[i]=rng.nextInt(3)*100;
 Engine e=new Engine(w,h,ink,128,Math.max(w,h)*.1,false,3+rng.nextInt(12),0);
 ArrayList<String> code=new ArrayList<>();e.job(2,600,255,800,120,code::add);
 int x=0,y=0;int[] visits=new int[w*h];boolean outline=false;
 for(String l:code){
 if(l.contains("F800"))outline=true;
 if(!l.startsWith("G0 ")&&!l.startsWith("G1 "))continue;
 String[] a=l.split(" ");
 int u=(int)Math.round((Double.parseDouble(a[1].substring(1))-e.X(0))*10);
 int v=(int)Math.round((e.Y(0)-Double.parseDouble(a[2].substring(1)))*10);
 assert u>=0&&v>=0&&u<=w&&v<=h;
 if(l.contains("F600")){
 assert !outline&&Math.abs(v-y)==u-x&&u>x;
 for(int i=x;i<u;i++){
 int row=v>y?y+i-x:y-1-i+x;
 int idx=row*w+i;assert ink[idx]>0&&l.endsWith(" S"+ink[idx]);visits[idx]++;
 }}
 x=u;y=v;
 }
 for(int i=0;i<ink.length;i++)assert (visits[i]>0)==(ink[i]>0&&e.marked(i%w,i/w));
 }
 MotionTest.Fake ok=new MotionTest.Fake();
 new Motion("[G54:-9.475,62.175,0.000]").homeThenMove(ok,new double[][]{{10,10}});
 assert ok.log.indexOf("$H")>0&&ok.log.indexOf("$H")<ok.log.indexOf("G0 X10");
 MotionTest.Fake bad=new MotionTest.Fake();bad.x=1;
 try{new Motion("[G54:-9.475,62.175,0.000]").homeThenMove(bad,new double[][]{{10,10}});throw new AssertionError();}
 catch(IOException ex){assert !bad.log.toString().contains("G0 X")&&!bad.log.toString().contains("G1 ");}
 System.out.println("Inset, hatch clipping, preview and homing PASS");
 }}
