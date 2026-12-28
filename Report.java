package uk.kes.etch;
import java.io.*;
import java.net.*;
/** Collects controller state and settings for diagnostics and preflight checks. */
class Report {
 static String collect(Socket socket)throws IOException{
 socket.setSoTimeout(8000);
 BufferedReader input=new BufferedReader(new InputStreamReader(socket.getInputStream(),"US-ASCII"));
 StringBuilder report=new StringBuilder("Dragon Etch 0.14.4-beta2 | T1 Pro\n");
 for(String request:new String[]{"?","$G","$#","$$"}){
 try{
 socket.getOutputStream().write((request.equals("?")?"?":request+"\n").getBytes("US-ASCII"));
 boolean done=false;
 for(int i=0;i<300;i++){
 String s=input.readLine();if(s==null)throw new EOFException("Disconnected");
 s=s.trim();
 if(s.startsWith("error")||s.startsWith("ALARM"))return report+request+" "+s;
 if(request.equals("?")){
 if(!s.startsWith("<")||!s.endsWith(">"))continue;
 report.append(s).append("\n");if(!s.startsWith("<Idle|"))return report+"Stopped: machine is not idle";
 done=true;break;
 }
 if(s.equals("ok")){done=true;break;}
 if(s.matches("\\$(3|10|13|20|21|22|23|27|30|31|32|100|101|110|111|130|131)=.*")||s.matches("\\[(GC|G5[4-9]|G92|TLO):.*"))report.append(s).append("\n");
 }
 if(!done)return report+"Incomplete response to "+request;
 }catch(IOException ex){return report+request+" failed: "+ex.getMessage();}
 }
 return report+"End of report";
 }
}
