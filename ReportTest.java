package uk.kes.etch;
import java.net.*;
import java.io.*;
class ReportTest{
 public static void main(String[] args)throws Exception{
 for(String state:new String[]{"Idle","Run"}){
 try(ServerSocket server=new ServerSocket(0);Socket client=new Socket("127.0.0.1",server.getLocalPort());Socket device=server.accept()){
 device.getOutputStream().write(("<"+state+"|WPos:9,-62,0>\n[GC:G54 G21]\nok\n[G54:0,0,0]\nok\n$22=1\n$130=55\n$131=55\n$Password=secret\nok\n").getBytes());
 String r=Report.collect(client);client.shutdownOutput();
 String sent=new String(device.getInputStream().readAllBytes());
 assert sent.equals(state.equals("Idle")?"?$G\n$#\n$$\n":"?");
 assert !r.contains("secret");if(state.equals("Idle"))assert r.contains("$22=1")&&r.contains("G54:")&&r.contains("$131=55");
 System.out.println(r);
 }}}
}
