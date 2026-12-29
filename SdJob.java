package uk.kes.etch;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.net.SocketFactory;
/** Generates and verifies the SD file, requests playback once and monitors the named job. */
class SdJob extends SdTrial{
 interface Ui {void update(String text);void record(String file)throws IOException;}
 final Burn job;
 volatile boolean started;
 SdJob(SocketFactory wifi,Burn b){super(wifi);job=b;}
 void pre(Motion h,Socket s,double x,double y)throws IOException{
 pre(h,s,x,y,null);
 }
 private void pre(Motion h,Socket s,double x,double y,Ui afterUpload)throws IOException{
 if(Math.abs(x-job.e.X(0))>.001||Math.abs(y-(job.e.bottom))>.001)throw new IOException("Frame mismatch");
 String r=Report.collect(s);
 // Recover only an explicit rejection of the first read-only query after readback.
 // Never replay the upload, motion or playback request on a communication failure.
 if(afterUpload!=null&&!started&&!h.cancelled&&r.endsWith("\n$G error:1")){
  String state=Motion.unique(r,"<");
  if(idleOff(state)&&!state.contains("|SD:")&&(!state.contains("|Ov:")||state.matches(".*[|]Ov:100,100,100[|>].*"))){
   Motion.checkPosition(state,x,y);
   h.last="Second preflight · $G error:1 · read-only retry";
   afterUpload.update("Checking controller again · SD playback not requested");
   try{Thread.sleep(500);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new IOException("Interrupted");}
   if(h.cancelled)throw new IOException("Cancelled before recheck");
   r=Report.collect(s);
  }
 }
 h.position(r,x,y);
 String status=Motion.unique(r,"<");
 if(!idleOff(status)||status.contains("|SD:"))throw new IOException("Expected idle, zero output and no active SD job");
 for(String v:new String[]{"$30=1000.000","$31=0.000","$110=1000.000","$111=1000.000"})
 if(!r.contains("\n"+v+"\n"))throw new IOException("Check "+v);
 if(r.contains("|Ov:")&&!r.matches("(?s).*\\|Ov:100,100,100[|>].*"))throw new IOException("Check overrides");
 }
 void generate(Home h)throws Exception{
 StringBuilder b=new StringBuilder("M5 S0\nG4 P1\n");
 // Burn stores whole percentages. Convert once to the controller scale, as Simulation does.
 job.e.job(job.mode,job.rs,job.rp*10,job.vs,job.vp*10,line->{
 if(h.cancelled)throw new IOException("Cancelled before playback");
 b.append(line).append('\n');
 if(b.length()>12000000)throw new IOException("Job exceeds 12 MB");
 });
 data=b.append("M5 S0\n").toString();
 }
 String play(Motion h,Socket s,double x,double y,Ui ui)throws Exception{
 h.socket=s;h.segment="SD "+file;h.last="Preflight";pre(h,s,x,y);generate(h);
 h.last="Check filename";
 String listing=http("/upload?path=/",null);
 if(!listing.contains("\"files\"")||!listing.contains("\"total\"")||listing.toUpperCase(Locale.ROOT).contains(file))throw new IOException("Cannot confirm new file");
 if(h.cancelled)throw new IOException("Cancelled");
 ui.update("Uploading "+file+" · "+data.length()+" bytes");
 h.last="Upload";http("/upload",form());
 ui.update("Checking every byte · "+file);
 h.last="Readback";
 if(!data.equals(http("/SD/"+file,null)))throw new IOException("Readback mismatch. Playback blocked.");
 h.last="Second preflight";pre(h,s,x,y,ui);
 if(h.cancelled)throw new IOException("Cancelled before start");
 synchronized(h){
 if(h.cancelled)throw new IOException("Cancelled before start");
 // Persist before sending Run. A lost reply can leave the machine engraving while the phone reconnects.
 ui.record(file);
 h.armed=true;started=true;h.last="SD playback requested";
 s.getOutputStream().write(("$SD/Run=/"+file+"\n").getBytes("US-ASCII"));
 }
 return monitor(s,file,h,ui);
 }
 static String matchedStatus(String state,String file)throws IOException{
  String details="\nExpected "+file+"\nController "+state;
  int k=state.indexOf("|SD:");
  if(k<0||k!=state.lastIndexOf("|SD:")||!state.startsWith("<")||!state.endsWith(">"))
   throw new IOException("Ambiguous SD status"+details);
  String status=state.substring(k+4).split("[|>]",-1)[0].trim();
  int comma=status.indexOf(',');
  if(comma<0)throw new IOException("SD filename missing"+details);
  String path=status.substring(comma+1).trim().toUpperCase(Locale.ROOT);
  if(path.startsWith("/SD/"))path=path.substring(4);
  else if(path.startsWith("/"))path=path.substring(1);
  if(!path.matches("DE[0-9A-F]{6}\\.NC"))throw new IOException("Unrecognised SD filename format"+details);
  if(!path.equalsIgnoreCase(file))throw new IOException("Different SD job"+details);
  return status;
 }
 // Dwell-only files on the T1 can advance with Idle throughout.
 // A single Idle listing, even at 100%, cannot establish playback.
 static final class Playback {
  private double previous=-1;
  boolean seen;
  String observe(String state,String file)throws IOException{
   String status=matchedStatus(state,file);
   String value=status.substring(0,status.indexOf(',')).trim();
   if(!value.matches("[0-9]{1,3}(\\.[0-9]{1,6})?"))throw new IOException("Invalid SD progress\n"+state);
   double percent=Double.parseDouble(value);
   if(percent>100||percent<previous)throw new IOException("Unexpected SD progress\n"+state);
   if(state.startsWith("<Run|"))seen=true;
   else if(idleOff(state)){
    // The T1 Pro can report Idle throughout an SD dwell. Rising progress for this file proves playback.
    if(previous>=0&&percent>previous)seen=true;
   }else throw new IOException("Check SD controller state\n"+state);
   previous=percent;
   return status;
  }
 }
 static boolean idleOff(String state){
  return state.startsWith("<Idle|")&&state.endsWith(">")&&state.indexOf("|FS:")==state.lastIndexOf("|FS:")&&
    (state.contains("|FS:0,0>")||state.contains("|FS:0,0|"));
 }
 static String monitor(Socket s,String file,Motion h,Ui ui)throws Exception{
 h.socket=s;h.armed=true;s.setSoTimeout(8000);
 BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream(),"US-ASCII"));
 Playback playback=new Playback();int idle=0;
 while(!h.cancelled){
 Thread.sleep(200);
 if(h.cancelled)break;
 s.getOutputStream().write('?');
 String state="";
 for(int n=0;n<40;n++){
 state=r.readLine();if(state==null)throw new EOFException("Disconnected");
 if(state.startsWith("ALARM")||state.startsWith("error")||state.startsWith("[MSG:ERR"))throw new IOException(state);
 if(state.startsWith("<")&&state.endsWith(">"))break;
 }
 if(!state.startsWith("<")||!state.endsWith(">"))throw new IOException("No complete SD status received");
 h.track(state);
 int k=state.indexOf("|SD:");
 if(k>=0){
 String status=playback.observe(state,file);
 h.last=status;
 if(!playback.seen){
  if(++idle>=50)throw new IOException("No confirmed SD progress. Job retained.\n"+state);
  if(idle==1)ui.update("Waiting for SD progress · "+file);
  continue;
 }
 idle=0;ui.update("SD running · "+status+"\nStay at the machine");
 }else if(idleOff(state)){
 if(!playback.seen){
  if(++idle>=50)throw new IOException("Playback unconfirmed. Job retained. Check machine and reconnect.");
  if(idle==1)ui.update("Waiting for "+file+" · stay at the machine");
  continue;
 }
 h.armed=false;
 String end=Report.collect(s);Home.verify(end);
 if(h.cancelled)throw new IOException("Stopped during verification");
 return "SD playback ended · idle\n"+end;
 }else if(!state.startsWith("<Run|"))throw new IOException("Check controller "+state);
 }
 throw new IOException("Stop requested. Verify machine.");
 }
}
