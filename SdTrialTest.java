package uk.kes.etch;
import java.io.*;
class SdTrialTest{
 public static void main(String[] args)throws Exception{
 for(int i=0;i<3;i++){
 final int type=i;
 SdTrial t=new SdTrial(null){
 String http(String path,String body){
 if(path.startsWith("/upload?"))return "{\"files\":[\""+(type==1?file:"")+" \"],\"total\":99}";
 if(body!=null){assert type!=1&&body.contains(data)&&body.contains(file);return "ok";}
 return type==2?"bad":data;
 }};
 MotionTest.Fake device=new MotionTest.Fake(){
 public OutputStream getOutputStream(){
 OutputStream base=super.getOutputStream();
 return new OutputStream(){
 public void write(int c){}
 public void write(byte[] bytes)throws IOException{
 base.write(bytes);
 if(new String(bytes).startsWith("$SD/Run"))input=new ByteArrayInputStream(("ok\n<Run|FS:0,0|SD:23.4,/"+t.file+">\n<Idle|FS:0,0>\n").getBytes());
 }};
 }};
 String r=t.run(device);System.out.println(r);
 assert device.log.toString().contains("$SD/Run")== (type==0);
 assert r.contains("observed running")== (type==0);
 assert t.data.equals("M5\nG4 P1\nG4 P1\nG4 P1\nG4 P1\nM5\n");
 }}}
