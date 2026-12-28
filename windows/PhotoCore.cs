using System;
namespace DragonEtch.Windows {
// Port of the platform-independent image transforms in Dragon Etch Android Photo.java.
// GPL-3.0-only; original project: https://github.com/bdragon122/Dragon-Etch
public static class PhotoCore {
 public static readonly string[] Names={"Standard","Jarvis (JJN)","Floyd–Steinberg","Stucki","Threshold","Greyscale"};
 static readonly int[][] Kernels={new int[0],new[]{7,5,3,5,7,5,3,1,3,5,3,1},new[]{7,0,0,3,5,1,0},new[]{8,4,2,4,8,4,2,1,2,4,2,1}};
 static int Clamp(int v,int l,int h){return Math.Max(l,Math.Min(h,v));}
 static int Round(double v){return (int)Math.Floor(v+.5);}
 public static int[] Fit(int w,int h,int mm){if(w<=0||h<=0||mm<1||mm>51)throw new ArgumentOutOfRangeException();double k=10.0*mm/Math.Max(w,h);return new[]{Math.Max(1,Round(w*k)),Math.Max(1,Round(h*k))};}
 public static int Darkness(byte r,byte g,byte b,byte a){return ((255-(299*r+587*g+114*b+500)/1000)*a+127)/255;}
 public static int[] Process(int[] src,int w,int mode,int brightness,int contrast,int gamma,bool sharp,int cutoff){
 if(src==null||w<=0||src.Length==0||src.Length%w!=0||mode<0||mode>=Names.Length||gamma<=0||cutoff<0||cutoff>255)throw new ArgumentException("Invalid image settings");
 int[] result=new int[src.Length],curve=new int[256];float[] error=new float[src.Length];int h=src.Length/w;
 int[] weights=mode<4?Kernels[mode]:Kernels[0];int divisor=0;foreach(int k in weights)divisor+=k;
 for(int i=0;i<256;i++){double light=(.5-i/255.0)*contrast/100+.5+brightness/100.0;curve[i]=Round(255*(1-Math.Pow(Math.Max(0,Math.Min(1,light)),100.0/gamma)));}
 for(int y=0;y<h;y++){int dir=y%2==0?1:-1;for(int n=0;n<w;n++){int x=dir>0?n:w-1-n,i=y*w+x,d=src[i];if(d==0)continue;if(mode==0){result[i]=d;continue;}
 if(sharp){int neighbours=src[x==0?i:i-1]+src[x==w-1?i:i+1]+src[y==0?i:i-w]+src[y==h-1?i:i+w];d=Clamp(2*d-neighbours/4,0,255);}d=curve[d];if(mode==5){result[i]=d;continue;}if(mode==4){result[i]=d>=cutoff?255:0;continue;}
 float value=d+error[i];result[i]=value>=127.5f?255:0;float diff=(value-result[i])/divisor;for(int j=0;j<weights.Length;j++){int xx=x+dir*(j<2?j+1:(j-2)%5-2),yy=y+(j<2?0:1+(j-2)/5);if(xx>=0&&xx<w&&yy<h)error[yy*w+xx]+=diff*weights[j];}}}return result;
 }
 // Preview-only contour mask; machine-ready contour paths are deliberately not produced.
 public static bool[] Contour(int[] src,int w,int cutoff){int h=src.Length/w;bool[] edges=new bool[src.Length];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=y*w+x;if(src[i]<cutoff)continue;edges[i]=x==0||y==0||x==w-1||y==h-1||src[i-1]<cutoff||src[i+1]<cutoff||src[i-w]<cutoff||src[i+w]<cutoff;}return edges;}
 public static bool InBed(double x,double y,double w,double h){return !(double.IsNaN(x)||double.IsNaN(y)||double.IsNaN(w)||double.IsNaN(h))&&w>0&&h>0&&x>=2&&y>=2&&x+w<=53&&y+h<=53;}
}
}
