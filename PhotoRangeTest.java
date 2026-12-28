package uk.kes.etch;
import java.util.*;
class PhotoRangeTest{
 public static void main(String[] args)throws Exception{
 for(int high=1;high<=100;high++)for(int low=0;low<high;low++){
  int prev=0;
  for(int i=0;i<256;i++){
   int v=Photo.power(i,high*10,low*10);
   assert v>=prev&&v<=high*10;
   if(i==0)assert v==0;
   if(i==1&&low>0)assert v==low*10;
   if(low==0)assert v==Photo.power(i,high*10);
   prev=v;
  }
  assert prev==high*10;
 }
 int[] strip=Photo.strip();for(int i=0;i<strip.length;i++)strip[i]=Photo.darkness(strip[i]);
 Engine e=new Engine(330,20,strip,128,33,false);e.floorPower=100;
 List<String> commands=new ArrayList<>();e.job(0,600,600,0,0,commands::add);
 int marks=0;
 for(String l:commands){
  if(l.startsWith("G0 "))assert l.endsWith(" S0");
  if(l.startsWith("G1 ")){
   int n=marks%11;if((marks/11)%2==1)n=10-n;
   assert l.endsWith(" S"+Photo.power(Photo.patch(n),600,100));marks++;
  }
 }
 assert marks==220;
 System.out.println(Photo.legend(10,60));
 System.out.println("Calibration ramp and 1,292,800 shade values PASS");
 }}
