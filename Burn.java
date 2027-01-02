package uk.kes.etch;
import java.io.*;
/** Validates the selected passes. rs/rp are raster speed and power, vs/vp are vector speed and power. */
class Burn {
 final Engine e;final int mode,rs,rp,vs,vp;
 Burn(Engine engine,int m,int a,int b,int c,int d)throws IOException{
 e=engine;mode=m;rs=a;rp=b;vs=c;vp=d;
 if(!(e.left>=1.999999&&e.bottom>=1.999999&&e.left+e.w*e.step<=53.000001&&e.bottom+e.h*e.step<=53.000001))throw new IOException("Artwork outside bed");
 if(m<0||m>2||e.w>510||e.h>510||!Double.isFinite(e.step)||Math.max(e.w,e.h)*e.step>51.000001||(Math.abs(e.step-.1)>1e-8&&!(m==0&&Math.abs(e.step-.2)<1e-8)))throw new IOException("Invalid job geometry");
 if(m!=1){validate(a,b);if(!e.hasShade())throw new IOException("No hatch marks. Reduce spacing or turn off crosshatch.");}
 if(m!=0){validate(c,d);if(e.paths.isEmpty())throw new IOException("No vector outline. Reduce inset or threshold.");}
 boolean ink=false;for(int i:e.ink)if(i>0)ink=true;
 if(!ink)throw new IOException("Empty artwork");
 }
 // The UI stores whole percentages. Both outputs use the controller scale of 1000.
 void emit(Engine.Sink sink)throws Exception{
  e.job(mode,rs,rp*10,vs,vp*10,sink);
 }

 static void validate(int speed,int power)throws IOException{
 if(speed<1||speed>1000||power<1||power>100)throw new IOException("Check speed and power");
 }
 static double[] coords(String r)throws IOException{
 int k=r.indexOf("|WPos:");if(k<0)throw new IOException("Work position missing");
 String[] v=r.substring(k+6).split(",");
 return new double[]{Double.parseDouble(v[0]),Double.parseDouble(v[1])};
 }
}
