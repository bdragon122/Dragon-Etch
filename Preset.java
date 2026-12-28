package uk.kes.etch;

/** Stores a material profile. A zero speed and power pair represents an unused pass. */
final class Preset {
 final String context;
 final int imageSpeed,black,minimum,outlineSpeed,outline;
 Preset(String key,int a,int b,int low,int c,int d){
  if(key.isEmpty()||key.contains("|")||a<0||a>1000||b<0||b>100||
     c<0||c>1000||d<0||d>100||(a==0)!=(b==0)||(c==0)!=(d==0)||
     a+c==0||low<0||low>=Math.max(1,b))throw new IllegalArgumentException("Invalid material settings");
  context=key;imageSpeed=a;black=b;minimum=low;outlineSpeed=c;outline=d;
 }
 String encode(){return context+"|"+imageSpeed+"|"+black+"|"+minimum+"|"+outlineSpeed+"|"+outline;}
 static Preset read(String data){
  String[] v=data.split("[|]",-1);
  if(v.length!=6)throw new IllegalArgumentException("Invalid preset");
  return new Preset(v[0],Integer.parseInt(v[1]),Integer.parseInt(v[2]),Integer.parseInt(v[3]),Integer.parseInt(v[4]),Integer.parseInt(v[5]));
 }
 String describe(){
  return context+(imageSpeed>0?"\nImage   "+imageSpeed+" mm/min   "+black+"%"+(minimum>0?"   min "+minimum+"%":""):"")+
   (outlineSpeed>0?"\nOutline   "+outlineSpeed+" mm/min   "+outline+"%":"");
 }
 static String duration(double seconds){
  long s=(long)Math.ceil(seconds);
  return s/60+" min "+s%60+" sec";
 }
}
