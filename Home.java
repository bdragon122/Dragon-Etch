package uk.kes.etch;
import java.io.*;
import java.net.*;
import java.util.*;
/** Handles homing and command acknowledgements. Motion adds checks for the current work coordinates. */
class Home {
 volatile boolean cancelled,armed;
 volatile Socket socket;
 synchronized void cancel(){
 cancelled=true;
 // Byte 24 is GRBL soft reset. A failed connection can prevent delivery, so cancellation cannot prove a stop.
 if(armed) new Thread(()->{try{socket.getOutputStream().write(24);}catch(Exception ignored){}}).start();
 }
 static void verify(String report)throws IOException{
 if(!report.contains("\n<Idle|")||!report.endsWith("End of report"))throw new IOException(report);
 List<String> lines=Arrays.asList(report.split("\n"));
 for(String expected:new String[]{"$3=2","$13=0","$21=1","$22=1","$23=3","$27=1.000","$32=1","$130=55.000","$131=55.000"})
 if(!lines.contains(expected))throw new IOException("Profile mismatch. Expected "+expected);
 if(report.contains("|SD:")||!report.contains(" M5 ")||!report.contains("|FS:0,0>")&&!report.contains("|FS:0,0|")||report.contains("|Pn:"))throw new IOException("Check switches and laser state before homing.");
 }
 String segment="",last="Connecting",ok="none";
 String details(){return "\n"+segment+"\nLast request: "+last+"\nLast acknowledged: "+ok+"\nNo move retried.";}
 void send(String line)throws IOException{
 if(cancelled)throw new IOException("Stopped");
 last=line;
 socket.getOutputStream().write((line+"\n").getBytes("US-ASCII"));
 String reply=new BufferedReader(new InputStreamReader(socket.getInputStream(),"US-ASCII")).readLine();
 if(reply==null||!"ok".equals(reply.trim()))throw new IOException("Controller: "+reply);
 ok=line;
 }
 String run(Socket s)throws IOException{
 socket=s;last="Pre-home checks";verify(Report.collect(s));
 send("M5");
 s.setSoTimeout(90000);
 armed=true;
 try{
 send("$H");
 armed=false;
 if(cancelled)throw new IOException("Stopped");
 last="After home · read report";
 String after=Report.collect(s);
 if(!after.endsWith("End of report"))return "Home acknowledged. Position unverified.\n"+after;
 return "Home acknowledged · idle\n"+after;
 }catch(IOException ex){
 if(armed)try{s.getOutputStream().write(24);}catch(Exception ignored){}
 throw ex;
 }finally{armed=false;}
 }
}
