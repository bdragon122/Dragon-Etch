package uk.kes.etch;
import java.util.regex.*;
/** Represents a timed work-position sample for the preview. Motion verifies position separately. */
final class Head {
 interface Listener {void sample(Head value);}
 static final long STALE_MS=1500;
 static final Pattern COORD=Pattern.compile("\\|WPos:([^,|>]+),([^,|>]+),[^|>]+(?:\\||>)");
 final double x,y;
 final long time;
 Head(double x,double y,long t){this.x=x;this.y=y;time=t;}
 static long now(){return System.nanoTime()/1000000L;}
 static Head parse(String report){
  for(String s:report.split("\n")){
   if(!(s.startsWith("<Idle|")||s.startsWith("<Run|")||s.startsWith("<Jog|"))||!s.endsWith(">"))continue;
   Matcher m=COORD.matcher(s);
   if(!m.find())return null;
   try{
    double x=Double.parseDouble(m.group(1)),y=Double.parseDouble(m.group(2));
    if(x>=0&&x<=55&&y>=0&&y<=55)return new Head(x,y,now());
   }catch(NumberFormatException ignored){}
   return null;
  }
  return null;
 }
 double screenY(){return 55-y;}
 boolean fresh(long t){return t>=time&&t-time<STALE_MS;}
}
