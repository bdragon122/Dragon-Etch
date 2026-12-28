package uk.kes.etch;
import java.io.*;
import java.net.*;
import javax.net.SocketFactory;
/** Inspects SD support without uploading a job. */
class Card {
 static String inspect(Socket s,SocketFactory wifi)throws IOException{
 StringBuilder b=new StringBuilder("Dragon Etch 0.14.4-beta2 · SD check\n");
 s.setSoTimeout(6000);
 BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8"));
 for(String q:new String[]{"?","$I","$SD/List"}){
 b.append(q+"  ");
 try{
 s.getOutputStream().write((q.equals("?")?q:q+"\n").getBytes("US-ASCII"));
 int count=0;
 for(;;){
 String line=in.readLine();if(line==null)throw new EOFException("Closed");
 line=line.trim();
 if(q.equals("?")){
 b.append(line+"\n");
 if(!line.startsWith("<Idle|")||line.contains("|SD:")||!(line.contains("|FS:0,0>")||line.contains("|FS:0,0|")))return b+"Check stopped. Requires idle and zero output.";
 break;}
 if(line.startsWith("ALARM"))return b+line;
 if(line.equals("ok")||line.startsWith("error")){b.append(line+" ("+count+" response lines)\n");break;}
 if(++count>1024)return b+"Listing limit reached";
 if(q.equals("$I")&&(line.startsWith("[VER:")||line.startsWith("[OPT:")))b.append(line+"\n");
 if(q.equals("$SD/List")&&count<=5)b.append(line.startsWith("[MSG:")&&!line.contains("/")?line+"\n":"Entry hidden\n");
 }
 }catch(IOException ex){return b+"Request failed: "+ex.getMessage();}
 }
 if(wifi!=null)try(Socket web=wifi.createSocket()){
 web.connect(new InetSocketAddress("192.168.4.1",80),3500);web.setSoTimeout(4000);
 web.getOutputStream().write("GET /upload?path=/ HTTP/1.0\r\nHost: 192.168.4.1\r\nConnection: close\r\n\r\n".getBytes("US-ASCII"));
 BufferedReader r=new BufferedReader(new InputStreamReader(web.getInputStream(),"UTF-8"));
 b.append("Card web interface: "+r.readLine()+"\n");
 String line;
 while((line=r.readLine())!=null&&!line.isEmpty())if(line.toLowerCase().startsWith("content-type:"))b.append(line+"\n");
 char[] buf=new char[4096];int n=r.read(buf);
 if(n>0){String body=new String(buf,0,n);b.append("Recognised fields:");
 for(String key:new String[]{"files","path","status","total","used","name","size"})if(body.contains("\""+key+"\""))b.append(" "+key);}
 }catch(IOException ex){b.append("Web check: "+ex.getMessage());}
 return b.toString();
 }
}
