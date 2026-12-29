package uk.kes.etch;

/** Bed coordinates in mm. The lower-left corner stays independent of the head position. */
final class Placement {
 final double x,y,w,h;
 final int turns;
 final boolean flipX,flipY;
 Placement(double x,double y,double w,double h,int turns,boolean fx,boolean fy){
  if(!(w>=.099999&&h>=.099999&&w<=51.000001&&h<=51.000001&&x>=1.999999&&y>=1.999999&&x+w<=53.000001&&y+h<=53.000001))
   throw new IllegalArgumentException("Keep the whole design inside 2–53 mm on both axes");
  this.x=x;this.y=y;this.w=w;this.h=h;this.turns=turns&3;flipX=fx;flipY=fy;
 }
 static Placement fit(int a,int b,int mm){
  int[] n=Photo.fit(a,b,mm);
  return new Placement(2,2,n[0]/10.,n[1]/10.,0,false,false).align(1,1);
 }
 Placement align(int col,int row){
  return new Placement(2+col*(51-w)/2,2+row*(51-h)/2,w,h,turns,flipX,flipY);
 }
 static double clamp(double v,double size){return Math.max(2,Math.min(53-size,Math.round(v*100)/100.));}
 Placement move(double a,double b){return new Placement(clamp(a,w),clamp(b,h),w,h,turns,flipX,flipY);}
 Placement rotate(){
  return new Placement(clamp(x+(w-h)/2,h),clamp(y+(h-w)/2,w),h,w,turns+1,flipY,flipX);
 }
 Placement mirror(boolean horizontal){return new Placement(x,y,w,h,turns,flipX^horizontal,flipY^!horizontal);}
 // Inverse-map output pixels to the scaled original. Never resample a previous rotation.
 int[] orient(int[] pixels,int width,int height){
  if(turns==0&&!flipX&&!flipY)return pixels;
  int[] out=new int[pixels.length];
  for(int i=0;i<out.length;i++){
   int a=i%width,b=i/width;
   if(flipX)a=width-1-a;
   if(flipY)b=height-1-b;
   int j=turns==0?b*width+a:turns==1?(width-1-a)*height+b:
    turns==2?(height-1-b)*width+width-1-a:a*height+height-1-b;
   out[i]=pixels[j];
  }
  return out;
 }
}
