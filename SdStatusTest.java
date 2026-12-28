package uk.kes.etch;
import java.io.*;
class SdStatusTest {
 static final String file="DEBA9E0A.NC";
 static class Startup extends BurnTest.Device {
  int asks;
  public OutputStream getOutputStream(){
   OutputStream parent=super.getOutputStream();
   return new OutputStream(){
    public void write(byte[] b)throws IOException{parent.write(b);}
    public void write(int c)throws IOException{
     if(++asks==1)input=new ByteArrayInputStream(("<Idle|WPos:10.3,10,0|FS:0,0|SD:0.00, /sd/deba9e0a.nc >\n").getBytes());
     else parent.write(c);
    }
   };
  }
 }
 public static void main(String[] args)throws Exception{
  for(String path:new String[]{file,"/"+file," /sd/deba9e0a.nc "})
   SdJob.matchedStatus("<Run|SD:1.5,"+path+">",file);
  for(String path:new String[]{"DEAAAAAA.NC",file+".bak","sub/"+file,"",file+"|SD:0,"+file,"//"+file}){
   String line="<Run|SD:1.5,"+path+">";
   try{SdJob.matchedStatus(line,file);throw new AssertionError();}
   catch(IOException ex){assert ex.getMessage().contains(line);}
  }
  Startup d=new Startup();d.name=file;
  String r=SdJob.monitor(d,file,new Motion(),new SdJob.Ui(){
   public void update(String s){}
   public void record(String s){throw new AssertionError();}
  });
  assert r.contains("ended")&&d.asks==3&&d.starts==0;
  System.out.println("SD startup idle, exact match, aliases, mismatches and no replay PASS");
 }
}
