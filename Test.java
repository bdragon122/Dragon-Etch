package uk.kes.etch;
import java.util.*;
class Test{
 public static void main(String[] args)throws Exception{
 for(int mask=0;mask<65536;mask++){
 int[] p=new int[16];for(int i=0;i<16;i++)p[i]=255*((mask>>i)&1);
 Engine e=new Engine(4,4,p,128,55,false);
 for(int[] path:e.paths)for(int k:path)assert e.X(k)>=0&&e.Y(k)>=0&&e.X(k)<=55&&e.Y(k)<=55;
 }
 int[] p={255,255,255,255,0,255,255,255,255};
 assert new Engine(3,3,p,128,30,true).paths.size()==1;
 Engine e=new Engine(3,3,p,128,30,false);assert e.paths.size()==2;
 for(int m=0;m<3;m++){
 ArrayList<String> a=new ArrayList<>();e.job(m,900,100,800,70,a::add);
 String code=a.toString();assert code.contains("F900")== (m!=1);assert code.contains("F800")== (m!=0);
 if(m==2)assert code.lastIndexOf("F900")<code.indexOf("F800");
 assert a.get(a.size()-1).equals("M5");}
 System.out.println("PASS");
 }}
