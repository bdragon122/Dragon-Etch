package uk.kes.etch;
import java.io.*;
class SdIdleTest {
 static String file="DE459ABE.NC";
 static String idle="<Idle|WPos:0.000,0.000,0.000|FS:0,0";
 static String sample(int i,String name){
  int[] percent={10,30,30,30,30,50,50,50,50,70,70,70,70,90,90,90,90};
  String extra=i==5||i==15?"|Ov:100,100,100":i==6||i==16?"|WCO:0.000,0.000,0.000":"";
  return idle+extra+(i==17?"":"|SD:"+percent[i]+".00,/"+name)+">";
 }
 static class Replay extends MotionTest.Fake {
  int polls,starts;String name;
  Replay(String n){name=n;}
  public OutputStream getOutputStream(){
   OutputStream base=super.getOutputStream();
   return new OutputStream(){
    public void write(int c)throws IOException{
     assert c=='?'&&polls<18;
     input=new ByteArrayInputStream((sample(polls++,name)+"\n").getBytes());
    }
    public void write(byte[] b)throws IOException{
     if(new String(b).startsWith("$SD/Run")){starts++;return;}
     base.write(b);
    }
   };
  }
 }
 public static void main(String[] args)throws Exception{
  SdJob.Playback p=new SdJob.Playback();
  p.observe(sample(0,file),file);p.observe(sample(0,file),file);assert !p.seen;
  p.observe(sample(1,file),file);assert p.seen;
  for(String bad:new String[]{sample(0,file),sample(3,"DE000000.NC"),sample(2,file).replace("30.00","101"),sample(2,file).replace("30.00","NaN"),sample(3,file).replace("FS:0,0","FS:0,1")}){
   try{p.observe(bad,file);throw new AssertionError();}catch(IOException ok){}
  }
  assert !SdJob.idleOff(idle+"1>");
  Replay d=new Replay(file);
  String result=SdJob.monitor(d,file,new Motion(),new SdJob.Ui(){
   public void record(String f){throw new AssertionError();}
   public void update(String s){}
  });
  assert result.contains("ended")&&d.polls==18&&d.starts==0;
  SdTrial t=new SdTrial(null){
   String http(String path,String body){
    if(path.startsWith("/upload?"))return "{\"files\":[],\"total\":99}";
    return body!=null?"ok":data;
   }
  };
  d=new Replay(t.file);
  result=t.run(d);
  assert result.contains("observed running")&&d.polls==18&&d.starts==1:result;
  System.out.println("T1 Idle trace passed for trial and monitor, including negative checks");
 }
}
