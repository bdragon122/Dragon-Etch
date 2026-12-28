package uk.kes.etch;
import java.net.*;
import java.io.*;
class CardTest{
 public static void main(String[] args)throws Exception{
 for(String state:new String[]{"Idle","Run","Alarm"}){
 ByteArrayOutputStream sent=new ByteArrayOutputStream();
 Socket fake=new Socket(){
 public void setSoTimeout(int n){}
 public OutputStream getOutputStream(){return sent;}
 public InputStream getInputStream(){return new ByteArrayInputStream(("<"+state+"|FS:0,0>\n[VER:1.1]\nok\n[FILE:private.nc|SIZE:919]\nok\n").getBytes());}};
 String r=Card.inspect(fake,null);assert !r.contains("private");assert sent.toString().equals(state.equals("Idle")?"?$I\n$SD/List\n":"?");System.out.println(r);
 }}
}
