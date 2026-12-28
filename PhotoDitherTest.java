package uk.kes.etch;
import java.util.*;
class PhotoDitherTest {
 public static void main(String[] args)throws Exception{
  int[] a=new int[10000];Arrays.fill(a,128);
  for(int m=1;m<=5;m++){
   int[] b=Photo.process(a,100,m,0,100,100,false,128);
   int count=0;
   for(int v:b){
    if(m==5)assert v==128;
    else assert v==0||v==255;
    if(v==255)count++;
   }
   if(m<4)assert count>4700&&count<5300;
   if(m==4)assert count==10000;
   assert Photo.process(new int[]{255,0,255},1,m,-30,150,60,true,128)[1]==0;
   Engine e=new Engine(100,100,b,256,20,true);
   Burn burn=new Burn(e,0,600,45,0,0);
   e.job(0,600,450,0,0,line->{if(line.startsWith("G1 ")&&mBinary(b))assert line.endsWith(" S450");});
   assert Math.abs(e.X(0)-17.5)<.0001;
   try{new Burn(new Engine(100,100,b,256,60,true),0,600,45,0,0);throw new AssertionError();}catch(java.io.IOException expected){}
  }
  System.out.println("Dither density, blank protection, binary output and coarse geometry PASS");
 }
 static boolean mBinary(int[] b){return b[0]!=128;}
}
