package uk.kes.etch;
import java.io.*;
class SdGuardTest {
 static final String key="[G54:-9.474,62.175,0.000]";
 static class Machine extends MotionTest.Fake {
  String value=key;
  public OutputStream getOutputStream(){
   OutputStream p=super.getOutputStream();return new OutputStream(){
    public void write(int c)throws IOException{p.write(c);}
    public void write(byte[] b)throws IOException{
     p.write(b);input=new ByteArrayInputStream(new String(input.readAllBytes()).replace("[G54:-9.475,62.175,0.000]",value).getBytes());
    }
   };
  }
 }
 static class Late extends BurnTest.Device {
  int queries;boolean never;
  public OutputStream getOutputStream(){
   OutputStream p=super.getOutputStream();return new OutputStream(){
    public void write(byte[] b)throws IOException{p.write(b);}
    public void write(int c)throws IOException{
     if(++queries<=7||never)input=new ByteArrayInputStream("<Idle|WPos:0,0,0|FS:0,0>\n".getBytes());
     else p.write(c);
    }
   };
  }
 }
 static void rejected(Motion m,Machine d)throws Exception{
  try{m.move(d,0,0,new double[][]{{1,0}});throw new AssertionError();}catch(IOException expected){assert d.legs==0;}
 }
 public static void main(String[] args)throws Exception{
  Motion m=new Motion();Machine d=new Machine();rejected(m,d);
  m.run(d);assert key.equals(m.offset);
  d.value="[G54:0.000,0.000,0.000]";rejected(m,d);
  d.value=key+"\n"+key;rejected(m,d);
  d.value=key;d.y=1;
  try{new Motion().run(d);throw new AssertionError();}catch(IOException expected){}
  d.y=0;m.move(d,0,0,new double[][]{{1,0}});assert d.legs==1;
  SdJob.Ui ui=new SdJob.Ui(){public void record(String f){throw new AssertionError();}public void update(String s){}};
  Late l=new Late();l.name="DE123456.NC";
  assert SdJob.monitor(l,l.name,m,ui).contains("ended");assert l.queries==9&&l.starts==0;
  l=new Late();l.never=true;
  try{SdJob.monitor(l,"DE123456.NC",new Motion(),ui);throw new AssertionError();}
  catch(IOException expected){assert expected.getMessage().contains("unconfirmed"):expected;}
  System.out.println("Offset pinning, delayed SD start and idle-only lock PASS");
 }
}
