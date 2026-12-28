package uk.kes.etch;
import java.net.*;import java.io.*;
class MotionTest {
 static String reply(double x,double y){return HomeTest.profile.replace("9.475,-62.175",x+","+y).replace("]\nok\n$3","]\n[G92:0.000,0.000,0.000]\nok\n$3");}
 static class Fake extends Socket{
 ByteArrayInputStream input;StringBuilder log=new StringBuilder();double x=0,y=0;boolean stuck,running;int timeout,legs;boolean drop;
 public void setSoTimeout(int t){timeout=t;}
 public InputStream getInputStream(){return new InputStream(){public int read(){return input.read();}public int read(byte[] b,int i,int n){return input.read(b,i,n);}};}
 public OutputStream getOutputStream(){return new OutputStream(){
 public void write(int c){log.append((char)c);}
 public void write(byte[] b){
 String s=new String(b).trim();log.append(s+"\n");
 String[] parts=reply(x,y).split("ok\n");int i=parts[0].indexOf('\n');
 String res="ok\n";
 if(s.equals("?")){res=running?"<Run|WPos:1,1,0|FS:300,0>\n":parts[0].substring(0,i+1);running=false;}
 else if(s.equals("$G"))res=parts[0].substring(i+1)+res;
 else if(s.equals("$#"))res=parts[1]+res;
 else if(s.equals("$$"))res=parts[2]+res;
 else if(s.startsWith("G0 ")&&!stuck){assert s.endsWith(" S0")&&!s.contains(" F");assert timeout==25000;legs++;running=true;if(drop&&legs==2)res="";x=Double.parseDouble(s.split(" X")[1].split(" ")[0]);y=Double.parseDouble(s.split(" Y")[1].split(" ")[0]);}
 input=new ByteArrayInputStream(res.getBytes());
 }};}
 }
 public static void main(String[] a)throws Exception{
 Fake f=new Fake();
 new Motion("[G54:-9.475,62.175,0.000]").move(f,0,0,new double[][]{{1,0}});
 new Motion("[G54:-9.475,62.175,0.000]").move(f,1,0,new double[][]{{1,1}});
 new Motion("[G54:-9.475,62.175,0.000]").move(f,1,1,Motion.frame(51,35));
 assert f.x==2&&f.y==10;
 assert !f.log.toString().contains("M3")&&!f.log.toString().contains("M4");
 f.stuck=true;
 try{new Motion("[G54:-9.475,62.175,0.000]").move(f,2,10,Motion.frame(35,35));throw new AssertionError();}catch(IOException ok){assert ok.getMessage().contains("mismatch");}
 try{Motion.frame(55,55);throw new AssertionError();}catch(IOException ok){}
 try{Motion.check(-1,0);throw new AssertionError();}catch(IOException ok){}
 Fake fail=new Fake();fail.drop=true;
 Motion m=new Motion("[G54:-9.475,62.175,0.000]");
 try{m.move(fail,0,0,Motion.frame(35,35));throw new AssertionError();}catch(IOException ok){assert m.details().contains("Leg 2/5");assert fail.legs==2;}
 assert !f.log.toString().contains("G4 ");
 System.out.println("Motion PASS");
 }}
