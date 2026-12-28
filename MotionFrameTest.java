package uk.kes.etch;
import java.io.*;
class MotionFrameTest {
 static class Device extends MotionTest.Fake {
  Motion controller=new Motion("[G54:-9.475,62.175,0.000]");
  int expectedPower=5,fire,off;boolean cancel,dropEdge,badScale,omitOff;
  public OutputStream getOutputStream(){
   OutputStream base=super.getOutputStream();
   return new OutputStream(){
    public void write(int c)throws IOException{base.write(c);}
    public void write(byte[] bytes)throws IOException{
     String l=new String(bytes).trim();
     base.write(bytes);
     if(l.equals("$$"))input=new ByteArrayInputStream(new String(input.readAllBytes()).replace("ok\n",
      "$30="+(badScale?"100":"1000")+".000\n$31=0.000\n$110=1000.000\n$111=1000.000\nok\n").getBytes());
     if(l.startsWith("G1 ")){
      fire++;assert l.endsWith(" F1000 S"+expectedPower);
      x=Double.parseDouble(l.split(" X")[1].split(" ")[0]);
      y=Double.parseDouble(l.split(" Y")[1].split(" ")[0]);
      if(cancel)controller.cancel();
      if(dropEdge)input=new ByteArrayInputStream(new byte[0]);
     }
     if(l.equals("M5 S0")){
      off++;if(omitOff)input=new ByteArrayInputStream("error:1\n".getBytes());
     }
    }
   };
  }
 }
 static void fail(Device d,double[][] p,int level)throws Exception{
  try{d.controller.visible(d,0,0,p,level);throw new AssertionError("Unexpected success");}
  catch(IOException expected){assert d.fire<=1;}
 }
 public static void main(String[] args)throws Exception{
  double[][] p=Motion.frame(35,25);
  Device d=new Device();
  d.controller.visible(d,0,0,p,5);
  String log=d.log.toString();
  assert d.legs==1&&d.fire==4&&d.off==4&&d.x==10&&d.y==15;
  assert log.contains("G0 X10.0 Y15.0 S0")&&!log.contains("M3");
  for(String s:log.split("M4 S0\n"))if(s.startsWith("G1"))assert s.split("\n")[1].equals("M5 S0");
  d=new Device();d.controller.move(d,0,0,p);
  assert d.legs==5&&d.fire==0&&!d.log.toString().contains("M4");
  d=new Device();d.cancel=true;fail(d,p,5);assert d.fire==1;
  d=new Device();d.dropEdge=true;fail(d,p,5);assert d.fire==1&&d.log.indexOf("\030")>=0;
  d=new Device();d.omitOff=true;fail(d,p,5);assert d.fire==1;
  d=new Device();d.badScale=true;fail(d,p,5);assert d.legs==0;
  d=new Device();fail(d,p,0);fail(d,p,4);fail(d,p,31);p[3][0]+=1;fail(d,p,5);assert d.log.length()==0;
  for(int i=5;i<=30;i++){d=new Device();d.expectedPower=i;d.controller.visible(d,0,0,Motion.frame(35,25),i);assert d.fire==4&&d.off==4;}
  System.out.println("One circuit, power bounds, default off, cancellation, failed M5 and disconnect PASS");
 }
}
