package uk.kes.etch;

/** Converts source pixels into darkness samples. Power mapping happens later as Engine emits moves. */
final class Photo {
 static int[] fit(int width,int height,int mm){
  if(width<=0||height<=0||mm<1||mm>51)throw new IllegalArgumentException("Choose 1–51 mm");
  double ratio=10.0*mm/Math.max(width,height);
  return new int[]{Math.max(1,(int)Math.round(width*ratio)),Math.max(1,(int)Math.round(height*ratio))};
 }
 // Integer BT.601 luma, composited onto white. Darkness 255 means black.
 static int darkness(int argb){
  int luma=(299*(argb>>16&255)+587*(argb>>8&255)+114*(argb&255)+500)/1000;
  return ((255-luma)*(argb>>>24)+127)/255;
 }
 static int power(int dark,int peak){return (dark*peak+127)/255;}

 static int power(int dark,int peak,int floor){
  if(floor<0||floor>=peak)throw new IllegalArgumentException("Minimum must be below black power");
  // Keep blank pixels off even when a material needs a minimum power for the lightest mark.
  if(dark==0)return 0;
  if(floor==0)return power(dark,peak);
  return floor+((dark-1)*(peak-floor)+127)/254;
 }
 static int patch(int index){return 1+(index*254+5)/10;}
 static int[] strip(){
  int[] pixels=new int[330*20];
  for(int i=0;i<pixels.length;i++){
   int x=i%330;
   int shade=x%30>=5&&x%30<25?255-patch(x/30):255;
   pixels[i]=0xff000000|shade*0x010101;
  }
  return pixels;
 }
 static String legend(int low,int high){
  StringBuilder s=new StringBuilder("Left to right (%)\n");
  for(int i=0;i<=10;i++){
   if(i>0)s.append("  ·  ");
   int v=power(patch(i),high*10,low*10);
   s.append(v/10);if(v%10!=0)s.append(".").append(v%10);
  }
  return s.toString();
 }
 static final String[] names={"Standard","Jarvis (JJN)","Floyd–Steinberg","Stucki","Threshold","Greyscale"};
 // Forward weights followed by rows below, mirrored on alternate scan lines.
 static final int[][] kernels={
  {},{7,5,3,5,7,5,3,1,3,5,3,1},{7,0,0,3,5,1,0},{8,4,2,4,8,4,2,1,2,4,2,1}
 };
 static int[] process(int[] src,int w,int mode,int brightness,int contrast,int gamma,boolean sharp,int cutoff){
  int[] result=new int[src.length];
  float[] error=new float[src.length];
  int h=src.length/w;
  int[] weights=mode<4?kernels[mode]:kernels[0];
  int divisor=0;
  for(int k:weights)divisor+=k;
  int[] curve=new int[256];
  for(int i=0;i<256;i++){
   double light=(.5-i/255.0)*contrast/100+.5+brightness/100.0;
   curve[i]=(int)Math.round(255*(1-Math.pow(Math.max(0,Math.min(1,light)),100.0/gamma)));
  }
  for(int y=0;y<h;y++){
   int dir=y%2==0?1:-1;
   for(int n=0;n<w;n++){
    int x=dir>0?n:w-1-n,i=y*w+x,d=src[i];
    if(d==0)continue;
    if(mode==0){result[i]=d;continue;}
    if(sharp){
     int neighbours=src[x==0?i:i-1]+src[x==w-1?i:i+1]+src[y==0?i:i-w]+src[y==h-1?i:i+w];
     d=Math.max(0,Math.min(255,2*d-neighbours/4));
    }
    d=curve[d];
    if(mode==5){result[i]=d;continue;}
    if(mode==4){result[i]=d>=cutoff?255:0;continue;}
    float value=d+error[i];
    result[i]=value>=127.5f?255:0;
    float diff=(value-result[i])/divisor;
    for(int j=0;j<weights.length;j++){
     int xx=x+dir*(j<2?j+1:(j-2)%5-2),yy=y+(j<2?0:1+(j-2)/5);
     if(xx>=0&&xx<w&&yy<h)error[yy*w+xx]+=diff*weights[j];
    }
   }
  }
  return result;
 }
}
