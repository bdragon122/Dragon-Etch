package uk.kes.etch;
class HeadTest {
 public static void main(String[] args){
 Head h=Head.parse("<Run|WPos:10.304,10.004,0.000|FS:600,700|SD:12,DE000000.NC>");
 assert h.x==10.304&&Math.abs(h.screenY()-44.996)<1e-8;
 assert h.fresh(h.time+1499)&&!h.fresh(h.time+1500);
 assert Head.parse("Verified\n<Idle|WPos:0,0,0>\nend").screenY()==55;
 assert Head.parse("<Run|WPos:55,55,0>").screenY()==0;
 for(String s:new String[]{"<Alarm|WPos:0,0,0>","<Run|MPos:2,3,0>","<Idle|WPos:9,-62,0>","<Run|WPos:NaN,2,0>","<Run|WPos:1,2>","<Run|WPos:56,1,0>","<Run|WPos:2,3,0"})assert Head.parse(s)==null;
 System.out.println("Head tracking PASS");
 }}
