using System;
using DragonEtch.Windows;
class CoreTests {
 static void Check(bool ok,string name){if(!ok)throw new Exception(name);Console.WriteLine("PASS: "+name);}
 static int Main(){try{
  Check(PhotoCore.Darkness(0,0,0,255)==255 && PhotoCore.Darkness(255,255,255,255)==0 && PhotoCore.Darkness(0,0,0,0)==0,"alpha-composited luma");
  Check(PhotoCore.Fit(1200,600,51)[0]==510&&PhotoCore.Fit(1200,600,51)[1]==255,"aspect fit and sample size");
  int[] v={0,64,128,255};foreach(int mode in new[]{1,2,3,4}){var o=PhotoCore.Process(v,2,mode,0,100,100,false,128);Check(o[0]==0&&o[3]==255&&Array.TrueForAll(o,x=>x==0||x==255),"binary mode "+PhotoCore.Names[mode]);}
  Check(PhotoCore.Process(v,2,0,0,100,100,false,128)[1]==64,"standard identity");
  Check(PhotoCore.Process(v,2,5,0,100,100,false,128)[2]==128,"greyscale identity");
  Check(PhotoCore.Contour(new[]{255,255,255,255,255,255,255,255,255},3,128)[4]==false,"contour interior excluded");
  Check(PhotoCore.InBed(2,2,51,51)&&!PhotoCore.InBed(1,2,51,51)&&!PhotoCore.InBed(2,2,52,51)&&!PhotoCore.InBed(double.NaN,2,1,1),"bed bounds");
  return 0;}catch(Exception e){Console.Error.WriteLine(e.Message);return 1;}}
}
