package uk.kes.etch;
import java.io.*;
class PreflightTest {
 static class Controller extends BurnTest.Device {
  int queries;String fault;
  Controller(String f){fault=f;x=5.063;y=8.016;}
  public OutputStream getOutputStream(){
   OutputStream parent=super.getOutputStream();
   return new OutputStream(){
    public void write(int b)throws IOException{parent.write(b);}
    public void write(byte[] b)throws IOException{
     parent.write(b);String cmd=new String(b).trim();
     if(cmd.equals("$G")&&++queries>=2){
      if(queries==2||fault.equals("repeat"))input=new ByteArrayInputStream((fault.equals("alarm")?"ALARM:3\n":"error:1\n").getBytes());
     }
     if(cmd.equals("?")&&queries==1&&fault.equals("sd"))
      input=new ByteArrayInputStream("<Idle|WPos:5.063,8.016,0|FS:0,0|SD:8,/OTHER.NC>\n".getBytes());
    }
   };
  }
 }
 public static void main(String[] args)throws Exception{
  Placement p=new Placement(5.06,8.02,.3,.3,0,false,false);
  Engine e=new Engine(3,3,new int[]{255,0,0,0,0,0,0,0,0},128,.3,true,0,0,p);
  for(String f:new String[]{"once","repeat","alarm","cancel","offset","sd"}){
   Controller d=new Controller(f);Motion h=new Motion("[G54:-9.475,62.175,0.000]");
   int[] uploads={0},records={0};
   SdJob j=new SdJob(null,new Burn(e,0,500,25,0,0)){
    String http(String path,String body){
     if(path.startsWith("/upload?"))return "{\"files\":[],\"total\":90}";
     if(body!=null){uploads[0]++;return "";}return data;
    }
   };
   d.name=j.file;
   try{
    j.play(h,d,5.06,8.02,new SdJob.Ui(){
     public void update(String msg){if(msg.startsWith("Checking controller")){
      if(f.equals("cancel"))h.cancel();
      if(f.equals("offset"))d.x=8;
     }}
     public void record(String file){records[0]++;}
    });assert f.equals("once");
   }catch(IOException ex){assert !f.equals("once"):ex;}
   int expected=f.equals("once")?1:0;
   assert d.starts==expected&&records[0]==expected&&uploads[0]==1&&d.legs==0:f;
   // Successful playback includes one final controller report.
   assert d.queries==(f.equals("once")?4:(f.equals("repeat")||f.equals("offset"))?3:2):f;
  }
  System.out.println("Second preflight recovery and rejection cases PASS");
 }
}
