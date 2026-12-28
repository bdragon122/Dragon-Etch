package uk.kes.etch;
import java.net.*;
import java.io.*;
class HomeTest{
 static String profile="<Idle|WPos:9.475,-62.175,0.000|FS:0,0>\n[GC:G0 G54 G17 G21 G90 G94 M5 M9 T0 F0 S0]\nok\n[G54:-9.475,62.175,0.000]\nok\n$3=2\n$13=0\n$21=1\n$22=1\n$23=3\n$27=1.000\n$32=1\n$130=55.000\n$131=55.000\nok\n";
 public static void main(String[] args)throws Exception{
 for(String mode:new String[]{"normal","disabled","direction","alarm","cancel"}){
 try(ServerSocket server=new ServerSocket(0);Socket client=new Socket("127.0.0.1",server.getLocalPort());Socket device=server.accept()){
 String data=mode.equals("disabled")?profile.replace("$22=1","$22=0"):mode.equals("direction")?profile.replace("$23=3","$23=0"):profile;
 BufferedReader in=new BufferedReader(new InputStreamReader(device.getInputStream()));
 PrintWriter out=new PrintWriter(device.getOutputStream(),true);
 Thread t=new Thread(()->{try{
 for(int round=0;round<2;round++){
 if(in.read()!='?')return;String[] parts=data.split("ok\n");
 int split=parts[0].indexOf('\n');out.println(parts[0].substring(0,split));
 if(!"$G".equals(in.readLine()))return;out.println(parts[0].substring(split+1)+"ok");
 if(!"$#".equals(in.readLine()))return;out.println(parts[1]+"ok");
 if(!"$$".equals(in.readLine()))return;out.println(parts[2]+"ok");
 if(round==1)return;
 if(!"M5".equals(in.readLine()))return;out.println("ok");
 if(!"$H".equals(in.readLine()))return;out.println(mode.equals("alarm")?"ALARM:9":"ok");
 }}catch(Exception ignored){}});t.start();
 Home h=new Home();if(mode.equals("cancel"))h.cancel();
 try{String r=h.run(client);assert mode.equals("normal")&&r.startsWith("Home acknowledged · idle");}
 catch(IOException ex){assert !mode.equals("normal");System.out.println(ex);}
 client.close();t.join();
 }}System.out.println("Home tests passed");}}
