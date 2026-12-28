package uk.kes.etch;
class PresetTest{
 public static void main(String[] args){
  for(Preset p:new Preset[]{new Preset("Multi",600,60,20,800,70),new Preset("Vector",0,0,0,1,1),new Preset("Image",1000,100,0,0,0)})
   assert Preset.read(p.encode()).describe().equals(p.describe());
  for(String s:new String[]{"","x|0|0|0|0|0","x|1001|10|0|0|0","x|1|10|10|0|0","x|0|0|0|10|101","x|0|1|0|1|1"}){
   try{Preset.read(s);throw new AssertionError();}catch(IllegalArgumentException ok){}
  }
  assert Preset.duration(59.9).equals("1 min 0 sec");
  System.out.println("Preset round-trip, limits and time formatting PASS");
 }
}
