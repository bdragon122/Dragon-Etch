package uk.kes.etch;
import java.util.*;
class PlacementTest {
 public static void main(String[] args)throws Exception{
  Placement p=new Placement(4,9,3,2);
  Grip art=Grip.from(p);
  Grip turned=art.rotate(90);
  assert turned.frame(.1).w==2&&turned.frame(.1).h==3;
  assert turned.mirror(true).fx&&!turned.mirror(true).fy;
  assert !turned.mirror(false).fx&&turned.mirror(false).fy;
  assert turned.mirror(true).angle==270;
  assert art.rotate(360).angle==0;
  Placement corner=art.move(-5,-100).frame(.1);
  assert corner.x==2&&corner.y==51;
  for(double v:new double[]{Double.NaN,1.99,50.01})try{new Placement(v,2,3,2);throw new AssertionError();}catch(IllegalArgumentException ok){}
  for(int i=0;i<10;i++){
   Placement a=i==9?p:new Placement(2+24*(i%3),2+24.5*(i/3),3,2);
   double[][] path=Motion.frame(a.x,a.y,a.w,a.h);
   MotionFrameTest.Device d=new MotionFrameTest.Device();
   d.controller.visible(d,0,0,path,5);
   assert d.x==a.x&&d.y==a.y;
   for(int m=0;m<3;m++)for(int hatch:new int[]{0,4}){
    int[] ink=new int[600];Arrays.fill(ink,255);
    Engine e=new Engine(30,20,ink,128,3,false,hatch,0,a);
    Simulation s=new Simulation(new Burn(e,m,600,50,800,60));
    assert s.x[0]==a.x&&s.y[0]==a.y;
    for(int j=0;j<=s.count;j++)assert s.x[j]>=a.x&&s.x[j]<=a.x+a.w&&s.y[j]>=a.y&&s.y[j]<=a.y+a.h;
   }
  }
  int[] filled=new int[600];Arrays.fill(filled,255);
  Engine off=new Engine(30,20,filled,128,3,false,0,0,p);
  SdJob sd=new SdJob(null,new Burn(off,2,600,40,800,30));
  Motion motion=new Motion("[G54:-9.475,62.175,0.000]");
  BurnTest.Device controller=new BurnTest.Device();controller.x=4;controller.y=9;
  sd.pre(motion,controller,4,9);sd.generate(motion);
  assert sd.data.contains("G0 X4.0 Y10.95 S0");
  try{sd.pre(motion,controller,4,44);throw new AssertionError();}catch(java.io.IOException expected){assert expected.getMessage().contains("Frame mismatch");}
  System.out.println("Off-centre framing, transforms and all pass bounds PASS");
 }
}
