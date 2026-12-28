package uk.kes.etch;
import java.io.*;
class BurnTest {
 static class Device extends MotionTest.Fake{
 String name;int poll,starts;
 Device(){x=y=27.35;}
 public OutputStream getOutputStream(){
 OutputStream parent=super.getOutputStream();
 return new OutputStream(){
 public void write(int c)throws IOException{
 if(c=='?')input=new ByteArrayInputStream((poll++==0?"<Run|WPos:10.304,10.004,0|FS:500,250|SD:15.0,/"+name+">\n":"<Idle|WPos:27.35,27.35,0|FS:0,0>\n").getBytes());
 }
 public void write(byte[] b)throws IOException{
 String l=new String(b).trim();parent.write(b);
 if(l.startsWith("$SD/Run")){assert l.equals("$SD/Run=/"+name);starts++;}
 if(l.equals("$$"))input=new ByteArrayInputStream((new String(input.readAllBytes()).replace("ok\n","$30=1000.000\n$31=0.000\n$110=1000.000\n$111=1000.000\nok\n")).getBytes());
 }};
 }}
 public static void main(String[] args)throws Exception{
 Engine e=new Engine(3,3,new int[]{0,255,0,255,128,255,255,255,255},128,.3,true);
 for(int m=0;m<7;m++){
 final int test=m;Motion h=new Motion("[G54:-9.475,62.175,0.000]");Device d=new Device();
 java.util.List<Head> samples=new java.util.ArrayList<>();h.tracking=samples::add;
 SdJob j=new SdJob(null,new Burn(e,m%3,500,25,600,10)){
 String http(String p,String body)throws IOException{
 if(p.startsWith("/upload?"))return "{\"files\":[],\"total\":90}";
 if(body!=null){assert body.contains(data);if(test==4)throw new IOException("upload");return "";}
 if(test==5)h.cancel();return test==3?"bad":data;
 }};
 d.name=j.file;
 SdJob.Ui ui=new SdJob.Ui(){public void update(String t){}public void record(String f){assert f.equals(d.name);}};
 if(m==6){assert SdJob.monitor(d,d.name,h,ui).contains("ended");assert samples.size()==2&&samples.get(0).x==10.304;assert d.starts==0;continue;}
 try{assert j.play(h,d,d.x,d.y,ui).contains("ended");assert m<3;}
 catch(IOException ex){assert m>=3:ex;assert d.starts==0;continue;}
 assert samples.size()==2&&samples.get(1).y==27.35;String a=j.data;assert d.starts==1;assert a.contains("F500 S250")== (m!=1);assert a.contains("F600 S100")== (m!=0);
 if(m==2)assert a.lastIndexOf("F500")<a.indexOf("F600");
 assert !a.contains("M3")&&a.endsWith("M5 S0\n");}
 System.out.println("SD engraving, cancellation, mismatch, upload failure, reconnect PASS");
 }}
