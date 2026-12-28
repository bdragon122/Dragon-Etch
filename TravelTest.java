package uk.kes.etch;
import java.util.*;
class TravelTest{
 public static void main(String[] args)throws Exception{
  int[] pixels={255,0,0,255,0, 0,255,0,255,0, 1,1,1,1,1};
  for(int hatch:new int[]{0,3})for(int mode=0;mode<3;mode++){
   Engine e=new Engine(5,3,pixels,128,.5,false,hatch,0);
   List<String> lines=new ArrayList<>();
   e.job(mode,617,10,833,421,lines::add);
   for(String line:lines){
    if(line.startsWith("G0 "))assert line.endsWith(" S0")&&!line.contains(" F"):line;
    if(line.startsWith("G1 "))assert line.matches(".* F(617|833) S[1-9][0-9]*"):line;
   }
   if(mode!=1&&hatch==0){
    assert lines.contains("G0 X27.55 S0"):lines;
    assert lines.contains("G0 X27.45 S0"):lines;
    assert lines.stream().noneMatch(l->l.contains("Y27.4 "));
    assert Collections.frequency(lines,"G1 X27.65 F617 S10")==1;
   }
  }
  System.out.println("Rapid gaps, reverse scans, rounded zero and feed restoration PASS");
 }
}
