package uk.kes.etch;

/** Axis-aligned frame in bed millimetres. Grip owns rotation and mirroring. */
final class Placement {
 final double x,y,w,h;

 Placement(double x,double y,double w,double h){
  if(!(w>=.099999&&h>=.099999&&w<=51.000001&&h<=51.000001&&x>=1.999999&&y>=1.999999&&x+w<=53.000001&&y+h<=53.000001))
   throw new IllegalArgumentException("Keep the whole design inside 2–53 mm on both axes");
  this.x=x;
  this.y=y;
  this.w=w;
  this.h=h;
 }

 static Placement fit(int a,int b,int mm){
  int[] n=Photo.fit(a,b,mm);
  double width=n[0]/10.,height=n[1]/10.;
  return new Placement(2+(51-width)/2,2+(51-height)/2,width,height);
 }

 static double clamp(double v,double size){
  return Math.max(2,Math.min(53-size,Math.round(v*100)/100.));
 }
}
