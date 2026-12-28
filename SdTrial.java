package uk.kes.etch;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.net.SocketFactory;
import java.nio.charset.StandardCharsets;

/** Tests upload and playback with a laser-off dwell file. SdJob reuses the HTTP helpers. */
class SdTrial {
 final SocketFactory wifi;
 final String file="DE"+UUID.randomUUID().toString().substring(0,6).toUpperCase(Locale.ROOT)+".NC";
 String data="M5\nG4 P1\nG4 P1\nG4 P1\nG4 P1\nM5\n";
 final String boundary="DragonEtch"+UUID.randomUUID();
 SdTrial(SocketFactory factory){wifi=factory;}
 String form(){
 String part="--"+boundary+"\r\nContent-Disposition: form-data; name=\"";
 return part+"path\"\r\n\r\n/\r\n"+part+"/"+file+"S\"\r\n\r\n"+data.length()+"\r\n"+part+"myfile[]\"; filename=\"/"+file+"\"\r\nContent-Type: application/octet-stream\r\n\r\n"+data+"\r\n--"+boundary+"--\r\n";
 }
 String http(String path,String body)throws IOException{
 try(Socket s=wifi.createSocket()){
 s.connect(new InetSocketAddress("192.168.4.1",80),4000);s.setSoTimeout(60000);
 String req=(body==null?"GET ":"POST ")+path+" HTTP/1.0\r\nHost: 192.168.4.1\r\nConnection: close\r\n";
 if(body!=null)req+="Content-Type: multipart/form-data; boundary="+boundary+"\r\nContent-Length: "+body.length()+"\r\n";
 s.getOutputStream().write((req+"\r\n"+(body==null?"":body)).getBytes(StandardCharsets.US_ASCII));
 BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream(),StandardCharsets.ISO_8859_1));
 String line=r.readLine();if(line==null||!line.startsWith("HTTP/1.")||!line.contains(" 200 "))throw new IOException("HTTP response "+line);
 int length=-1;
 while((line=r.readLine())!=null&&!line.isEmpty()){
 if(line.toLowerCase(Locale.ROOT).startsWith("content-length:"))length=Integer.parseInt(line.substring(15).trim());
 if(line.toLowerCase(Locale.ROOT).contains("chunked"))throw new IOException("Chunked response");}
 StringBuilder out=new StringBuilder();
 while(out.length()!=length){
 int c=r.read();if(c<0)break;if(out.length()>12582912)throw new IOException("Response too large");out.append((char)c);}
 if(length>=0&&length!=out.length())throw new IOException("Incomplete response");
 return out.toString();
 }}
 static void idle(Socket s)throws IOException{
 String report=Report.collect(s);Home.verify(report);
 if(report.contains("|SD:"))throw new IOException("SD busy");
 }
 String run(Socket s){
 StringBuilder b=new StringBuilder("Dragon Etch 0.14.4-beta2 · SD trial\n"+file+" · "+data.length()+" bytes\n");
 String phase="Idle check";
 try{
 idle(s);
 phase="Card listing";
 String list=http("/upload?path=/",null);
 if(!list.contains("\"files\"")||!list.contains("\"total\"")||list.toUpperCase(Locale.ROOT).contains(file))throw new IOException("Cannot confirm new filename");
 phase="Upload";http("/upload",form());
 b.append("Upload HTTP 200\n");
 phase="Readback";
 String read=http("/SD/"+file,null);
 if(!data.equals(read))throw new IOException("Contents differ, playback blocked");
 b.append("Readback exact\n");
 phase="Second idle check";idle(s);
 phase="Playback";s.setSoTimeout(6500);
 BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream(),"US-ASCII"));
 s.getOutputStream().write(("$SD/Run=/"+file+"\n").getBytes(StandardCharsets.US_ASCII));
 Thread.sleep(200);s.getOutputStream().write(63);
 SdJob.Playback playback=new SdJob.Playback();boolean ok=false;int polls=0;
 for(int i=0;i<80;i++){
 String line=r.readLine();if(line==null)throw new EOFException("Disconnected");
 if(line.startsWith("error")||line.startsWith("ALARM")||line.startsWith("[MSG:ERR"))return b.toString()+line;
 if(line.equals("ok"))ok=true;
 if(line.startsWith("<")){
 if(line.contains("|SD:")){
  if(!playback.seen&&b.length()<1500)b.append("SD sample ").append(line).append("\n");
  playback.observe(line,file);
 }
 if(SdJob.idleOff(line)&&!line.contains("|SD:")&&playback.seen)
 return b+"SD file observed running, then idle with zero output.\n"+line;
 if(++polls>22)return b+"Playback unconfirmed. Last status "+line;
 }else if(i<5)b.append(line+"\n");
 if(ok||line.startsWith("<")||line.startsWith("[MSG:")){
 Thread.sleep(250);
 s.getOutputStream().write('?');
 }
 }
 return b+"Playback unconfirmed";
 }catch(Exception ex){return b.toString()+phase+": "+ex.getMessage()+"\nNo automatic retry.";}
 }
}
