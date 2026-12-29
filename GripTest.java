package uk.kes.etch;
class GripTest {
 public static void main(String[] args)throws Exception{
  Grip base=new Grip(27.5,27.5,19,8,0,false,false);
  for(int deg=0;deg<360;deg++){
   Grip g=base.rotate(deg);
   for(int u=-1;u<=1;u++)for(int v=-1;v<=1;v++)if(u!=0||v!=0)
    for(boolean lock:new boolean[]{true,false})for(double z:new double[]{-100,0,4,100}){
     Grip r=g.resize(u,v,z,z/2,lock);
     assert r.fits()&&r.w>=.9999&&r.h>=.9999;
     if(lock)assert Math.abs(r.w/r.h-19./8)<1e-6;
     assert Math.abs(g.px(-u*g.w/2,-v*g.h/2)-r.px(-u*r.w/2,-v*r.h/2))<1e-6;
     assert Math.abs(g.py(-u*g.w/2,-v*g.h/2)-r.py(-u*r.w/2,-v*r.h/2))<1e-6;
     for(double pitch:new double[]{.1,.2}){
      Placement p=r.frame(pitch);
      Motion.frame(p.x,p.y,p.w,p.h);
      assert p.w+.0001>=r.width()&&p.h+.0001>=r.height();
     }
    }
  }
  assert !base.fit().rotate(20).fits();
  assert base.rotate(90).frame(.1).w==8;
  System.out.println("Rotated grips, limits, aspect lock and framing PASS");
 }
}
