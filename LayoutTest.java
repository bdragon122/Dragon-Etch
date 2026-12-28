package uk.kes.etch;
class LayoutTest{
 public static void main(String[] args){
 for(int w=280;w<=1600;w++)for(int h:new int[]{290,360,640,800,1200}){
 LayoutPlan p=new LayoutPlan(w,h);
 int room=w-2*p.margin-p.gap;
 assert p.preview+24<=(p.split?(w<900?room/2:room-Math.min(460,room*42/100)):room);
 assert !p.split||room/2>=290;
 }
 assert !new LayoutPlan(390,840).split;
 assert new LayoutPlan(720,780).split;
 assert new LayoutPlan(1280,800).split;
 System.out.println("Responsive sizing PASS");
 }}
