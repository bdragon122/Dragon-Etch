package uk.kes.etch;

/** Geometry in preview mm, Y down. Only frame() converts to machine Y. */
final class Grip {
 final double x,y,w,h,c,s;
 final int angle;
 final boolean fx,fy;
 Grip(double x,double y,double w,double h,int degrees,boolean fx,boolean fy){
  this.x=x;this.y=y;this.w=w;this.h=h;this.fx=fx;this.fy=fy;
  angle=Math.floorMod(degrees,360);
  c=Math.cos(Math.toRadians(angle));s=Math.sin(Math.toRadians(angle));
 }
 static Grip from(Placement p){return new Grip(p.x+p.w/2,55-p.y-p.h/2,p.w,p.h,0,false,false);}
 double width(){return Math.abs(c)*w+Math.abs(s)*h;}
 double height(){return Math.abs(s)*w+Math.abs(c)*h;}
 double px(double u,double v){return x+c*u-s*v;}
 double py(double u,double v){return y+s*u+c*v;}
 double localX(double dx,double dy){return c*dx+s*dy;}
 double localY(double dx,double dy){return -s*dx+c*dy;}
 boolean fits(){return width()<=51.0000001&&height()<=51.0000001;}
 Grip move(double a,double b){
  double l=width()/2,t=height()/2;
  return new Grip(Math.max(2+l,Math.min(53-l,a)),Math.max(2+t,Math.min(53-t,b)),w,h,angle,fx,fy);
 }
 Grip mirror(boolean horizontal){return new Grip(x,y,w,h,-angle,fx^horizontal,fy^!horizontal);}
 Grip rotate(int deg){return new Grip(x,y,w,h,deg,fx,fy);}
 Grip fit(){
  double k=51/Math.max(width(),height());
  return new Grip(27.5,27.5,w*k,h*k,angle,fx,fy);
 }
 // Project the pointer onto local axes and leave the opposite grip fixed.
 Grip resize(int u,int v,double dx,double dy,boolean lock){
  double a=u*localX(dx,dy),b=v*localY(dx,dy);
  if(lock){
   double k=(a*w+b*h)/(u*u*w*w+v*v*h*h);
   a=k*w;b=k*h;
  }
  double f=1;
  if(a<0)f=Math.min(f,(w-Math.min(w,1))/(-a));
  if(b<0)f=Math.min(f,(h-Math.min(h,1))/(-b));
  // Every corner moves linearly. Clip the gesture before any corner leaves the bed.
  for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
   double l=px(i*w/2,j*h/2),t=py(i*w/2,j*h/2);
   double du=(u+i)*a/2,dv=(v+j)*b/2;
   f=Math.min(f,limit(l,c*du-s*dv));f=Math.min(f,limit(t,s*du+c*dv));
  }
  f=Math.max(0,f);
  return new Grip(px(u*a*f/2,v*b*f/2),py(u*a*f/2,v*b*f/2),w+a*f,h+b*f,angle,fx,fy);
 }
 static double limit(double p,double d){return d>0?(53-p)/d:d<0?(2-p)/d:1;}
 Placement frame(double pitch){
  // Round outwards so the raster contains the rotated image, including its corners.
  double a=Math.ceil(width()/pitch-1e-7)*pitch,b=Math.ceil(height()/pitch-1e-7)*pitch;
  return new Placement(Placement.clamp(x-a/2,a),Placement.clamp(55-y-b/2,b),a,b,0,false,false);
 }
}
