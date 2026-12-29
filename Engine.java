package uk.kes.etch;
import java.util.*;
/** Builds contours and emits the same engraving moves for simulation and SD playback. */
class Engine {
 final double left,bottom;
 final int w,h; final int[] ink; final double step;
 final ArrayList<int[]> paths=new ArrayList<>();
 // Coordinates in half pixels. Link edge midpoints, keeping diagonal islands separate.
 Engine(int width,int height,int[] pixels,int threshold,double mm,boolean outer){
 this(width,height,pixels,threshold,mm,outer,0,0);
 }
 Engine(int width,int height,int[] pixels,int threshold,double mm,boolean outer,int spacing,int radius){
 this(width,height,pixels,threshold,mm,outer,spacing,radius,null);
 }
 Engine(int width,int height,int[] pixels,int threshold,double mm,boolean outer,int spacing,int radius,Placement place){
 if(radius<0||radius>5||spacing<0)throw new IllegalArgumentException("Invalid shading settings");
 hatch=spacing;inset=radius;
 w=width; h=height; ink=pixels; step=mm/Math.max(w,h);
 left=place==null?(55-w*step)/2:place.x;
 bottom=place==null?(55-h*step)/2:place.y;
 if(place!=null&&(Math.abs(w*step-place.w)>.00001||Math.abs(h*step-place.h)>.00001))throw new IllegalArgumentException("Grid mismatch");
 // Pad the mask with one clear pixel so even a solid image has an exterior to flood from.
 int stride=w+2,n=stride*(h+2);
 boolean[] solid=new boolean[n];
 for(int i=0;i<w*h;i++) solid[(i/w+1)*stride+i%w+1]=ink[i]>=threshold;
 // Erode the original mask, never the sparse hatch pattern.
 if(radius>0){
  boolean[] original=solid.clone();
  for(int y=1;y<=h;y++)for(int x=1;x<=w;x++){
   int index=y*stride+x;
   if(!original[index])continue;
   if(x<=radius||x>w-radius||y<=radius||y>h-radius){solid[index]=false;continue;}
   disk:for(int dy=-radius;dy<=radius;dy++)for(int dx=-radius;dx<=radius;dx++)
    if(dx*dx+dy*dy<=radius*radius&&!original[index+dy*stride+dx]){solid[index]=false;break disk;}
  }
 }
 // Only background connected to the border counts as outside. Filling enclosed holes
 // here suppresses inner contours without changing the raster samples in ink.
 if(outer){
 boolean[] seen=new boolean[n]; int[] queue=new int[n]; seen[0]=true; int end=1;
 int[] offsets={1,-1,stride,-stride};
 for(int j=0;j<end;j++)for(int d:offsets){
 int k=queue[j]+d;
 if(k>=0&&k<n&&!seen[k]&&!solid[k]){seen[k]=true;queue[end++]=k;}
 }
 for(int i=0;i<n;i++)solid[i]=!seen[i];
 }
 // Store edge midpoints on a doubled grid to represent half pixels with integers.
 // A, B, C, D run clockwise from top left. Each next entry links to the next edge of a contour.
 int[] next=new int[(2*w+2)*(2*h+2)]; Arrays.fill(next,-1);
 int s=2*w+2;
 for(int y=0;y<=h;y++)for(int x=0;x<=w;x++){
 int i=y*stride+x,c=2*y*s+2*x,t=c-s,r=c+1,b=c+s,l=c-1;
 boolean A=solid[i],B=solid[i+1],C=solid[i+stride+1],D=solid[i+stride];
 if(A&&!B)next[t]=!D?l:!C?b:r;
 if(B&&!C)next[r]=!A?t:!D?l:b;
 if(C&&!D)next[b]=!B?r:!A?t:l;
 if(D&&!A)next[l]=!C?b:!B?r:t;
 }
 int[] tmp=new int[next.length+1];
 for(int i=0;i<next.length;i++)if(next[i]>=0){
 int k=i,len=0;
 do{int j=next[k];next[k]=-1;
 if(len>=2&&Integer.signum(tmp[len-1]%s-tmp[len-2]%s)==Integer.signum(k%s-tmp[len-1]%s)&&Integer.signum(tmp[len-1]/s-tmp[len-2]/s)==Integer.signum(k/s-tmp[len-1]/s))len--;
 tmp[len++]=k;k=j;}while(k!=i);
 tmp[len++]=i;paths.add(Arrays.copyOf(tmp,len));
 }
 }
 // Image rows increase downwards, machine Y increases upwards.
 double X(int p){return left+(p%(2*w+2)*step)/2;}
 double Y(int p){return bottom+h*step-(p/(2*w+2)*step)/2;}
 static String f(double d){return Double.toString(Math.round(d*1000)/1000.0);}
 String xy(int p){return " X"+f(X(p))+" Y"+f(Y(p));}
 final int hatch,inset;
 int floorPower;
 boolean marked(int x,int y){
  return hatch==0||(x+y)%hatch==0||Math.floorMod(x-y,hatch)==0;
 }
 // Each diagonal crosses pixel centres. Join equal shades and lift across gaps.
 void shade(int speed,int power,Sink out)throws Exception{
  for(int slope:new int[]{1,-1}){
   int start=slope==1?-(w-1):0;
   int stop=slope==1?h-1:w+h-2;
   for(int k=start+Math.floorMod(-start,hatch);k<=stop;k+=hatch){
    int lo=Math.max(0,slope==1?-k:k-h+1);
    int hi=Math.min(w-1,slope==1?h-1-k:k);
    boolean moving=false;
    for(int i=lo;i<=hi;){
     int v=ink[(k+slope*i)*w+i],j=i+1;
     while(j<=hi&&ink[(k+slope*j)*w+j]==v)j++;
     int level=Photo.power(v,power,floorPower);
     if(level>0){
      if(!moving)out.send("G0"+diagonal(i,k,slope)+" S0");
      out.send("G1"+diagonal(j,k,slope)+" F"+speed+" S"+level);
     }
     moving=level>0;i=j;
    }
   }
  }
 }
 String diagonal(int col,int k,int slope){
  return " X"+f(X(0)+col*step)+" Y"+f(Y(0)-(k+slope*col+(slope<0?1:0))*step);
 }
 boolean hasShade(){
  for(int i=0;i<ink.length;i++)if(ink[i]>0&&marked(i%w,i/w))return true;
  return false;
 }
 interface Sink{void send(String line)throws Exception;}
 // 0 = image, 1 = vector, 2 = both. Multi finishes the fill before tracing any outlines.
 void job(int mode,int speed,int power,int vs,int vp,Sink out)throws Exception{
 out.send("M5");out.send("G21 G90 G94 G54");out.send("M4 S0");
 if(mode!=1&&hatch>0)shade(speed,power,out);
 else if(mode!=1){
 int dir=1;
 for(int y=0;y<h;y++){
 // Defer travel over white until another mark needs it. This skips both margins
 // and keeps empty rows from reversing the scan direction.
 boolean started=false;int gap=-1;
 for(int a=0;a<w;){
 int x=dir==1?a:w-1-a,v=ink[y*w+x],b=a+1;
 while(b<w&&ink[y*w+x+(b-a)*dir]==v)b++;
 int level=Photo.power(v,power,floorPower);
 if(level>0&&!started){
 out.send("G0 X"+f(X(0)+(dir==1?a:w-a)*step)+" Y"+f(Y(0)-(y+.5)*step)+" S0");started=true;}
 if(level==0){if(started)gap=b;}
 else{
  if(gap>=0){out.send("G0 X"+f(X(0)+(dir==1?gap:w-gap)*step)+" S0");gap=-1;}
  String target=" X"+f(X(0)+(dir==1?b:w-b)*step);
  out.send("G1"+target+" F"+speed+" S"+level);
 }
 a=b;
 }
 if(started)dir=-dir;
 }
 }
 if(mode!=0){
 out.send("M5");out.send("M4 S0");
 for(int[] path:paths){
 out.send("G0"+xy(path[0])+" S0");
 for(int i=1;i<path.length;i++)out.send("G1"+xy(path[i])+" F"+vs+" S"+vp);
 }
 }
 out.send("M5");
 }
}
