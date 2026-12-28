package uk.kes.etch;
import java.util.*;
class PhotoTest {
 public static void main(String[] args)throws Exception{
  assert Arrays.equals(Photo.fit(4000,3000,51),new int[]{510,383});
  assert Arrays.equals(Photo.fit(3000,4000,51),new int[]{383,510});
  assert Arrays.equals(Photo.fit(1600,900,32),new int[]{320,180});
  assert Photo.darkness(0)==0&&Photo.darkness(0x80000000)==128;
  assert Photo.darkness(0xffff0000)==179&&Photo.darkness(0xff00ff00)==105&&Photo.darkness(0xff0000ff)==226;
  int[] pixels=new int[256];
  for(int v=0;v<256;v++){
   pixels[v]=Photo.darkness(0xff000000|v*0x010101);
   assert pixels[v]==255-v;
   for(int p=1;p<=100;p++){
    int value=Photo.power(pixels[v],10*p);
    assert value==Math.round((255-v)*10*p/255.0);
   }
  }
  Engine e=new Engine(256,1,pixels,128,25.6,false);
  List<String> lines=new ArrayList<>();
  e.job(0,600,700,0,0,lines::add);
  int i=0;
  for(String line:lines)if(line.startsWith("G1 ")){
   assert line.endsWith(" S"+Math.round(700.0*(255-i)/255));i++;
  }
  assert i==255; assert lines.get(lines.size()-2).endsWith(" F600 S3");
  assert lines.get(lines.size()-1).equals("M5");
  System.out.println("Auto-fit, transparency, colours, 25,600 power values and 256-step G-code ramp PASS");
 }
}
