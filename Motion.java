package uk.kes.etch;
import java.io.*;
import java.net.*;
/** Checks session offsets, travel limits and reported endpoints for moves and frames. */
class Motion extends Home {
 Head.Listener tracking;
 void track(String state){if(tracking!=null)tracking.sample(Head.parse(state));}
 static void check(double x,double y)throws IOException{
 if(!(x>=0&&x<=53&&y>=0&&y<=53))throw new IOException("Outside test area (0–53 mm)");
 }
 String offset;
 Motion(){}
 Motion(String expected){offset=expected;}
 static String unique(String report,String prefix)throws IOException{
  String found=null;
  for(String line:report.split("\n"))if(line.startsWith(prefix)){
   if(found!=null)throw new IOException("Duplicate "+prefix);
   found=line;
  }
  if(found==null)throw new IOException("Missing "+prefix);
  return found;
 }
 static String coordinates(String r)throws IOException{
  verify(r);
  String gc=unique(r,"[GC:");
  String g=unique(r,"[G54:");
  if(!gc.contains(" G94 ")||!gc.contains(" G54 ")||!gc.contains(" G21 ")||!gc.contains(" G90 ")||
     !g.matches("\\[G54:-?[0-9]{1,6}\\.[0-9]{3},-?[0-9]{1,6}\\.[0-9]{3},0\\.000\\]")||
     !unique(r,"[G92:").equals("[G92:0.000,0.000,0.000]")||
     (r.contains("[TLO:")&&!unique(r,"[TLO:").equals("[TLO:0.000]")))
   throw new IOException("Check coordinates and offsets");
  return g;
 }
 void position(String r,double x,double y)throws IOException{
  // Each machine may have its own G54. A changed offset makes the previously checked origin unreliable.
  if(!coordinates(r).equals(offset))throw new IOException("G54 changed or unverified. Home X/Y again.");
  checkPosition(unique(r,"<"),x,y);
 }
 static void checkPosition(String state,double x,double y)throws IOException{
  if(!state.startsWith("<Idle|")||state.indexOf("|WPos:")!=state.lastIndexOf("|WPos:"))
   throw new IOException("Ambiguous position");
  int i=state.indexOf("|WPos:");
  if(i<0)throw new IOException("Missing work position");
  String[] p=state.substring(i+6).split("[|>]")[0].split(",",-1);
  if(p.length!=3)throw new IOException("Invalid work position");
  for(String v:p)if(!v.matches("-?[0-9]{1,6}(\\.[0-9]{1,4})?"))throw new IOException("Invalid coordinates");
  if(!(Math.abs(Double.parseDouble(p[0])-x)<.025&&Math.abs(Double.parseDouble(p[1])-y)<.025&&Double.parseDouble(p[2])==0))
   throw new IOException("Position mismatch. Check bottom-left home.");
 }
 @Override String run(Socket s)throws IOException{
  String before=coordinates(Report.collect(s));
  if(offset!=null&&!offset.equals(before))throw new IOException("G54 changed before home");
  String after=super.run(s);
  String old=offset;
  offset=before;
  try{position(after,0,0);return after;}
  catch(IOException ex){offset=old;throw ex;}
 }
 static double[][] frame(double w,double h)throws IOException{
 return frame((55-w)/2,(55-h)/2,w,h);
 }
 static double[][] frame(double l,double b,double w,double h)throws IOException{
 double r=Double.parseDouble(Engine.f(l+w)),t=Double.parseDouble(Engine.f(b+h));
 if(!(l>=2&&b>=2&&w>=.099&&h>=.099&&l+w<=53.000001&&b+h<=53.000001))throw new IOException("Frame outside artwork area");
 check(l,b);check(r,t);
 return new double[][]{{l,b},{r,b},{r,t},{l,t},{l,b}};
 }
 String homeThenMove(Socket s,double[][] points)throws IOException{
  String report=run(s);
  position(report,0,0);
  if(cancelled)throw new IOException("Stopped after homing");
  if(points.length==1&&points[0][0]==0&&points[0][1]==0)return report;
  track(report);
  return move(s,0,0,points);
 }
 String move(Socket s,double x,double y,double[][] points)throws IOException{
 return trace(s,x,y,points,0);
 }
 static void checkPower(String r)throws IOException{
  for(String line:new String[]{"$30=1000.000","$31=0.000","$110=1000.000","$111=1000.000"}){
   if(!unique(r,line.substring(0,line.indexOf('=')+1)).equals(line))throw new IOException("Check "+line);
  }
  if(r.contains("|Ov:")&&!r.matches("(?s).*\\|Ov:100,100,100[|>].*"))throw new IOException("Check controller overrides");
 }
 String visible(Socket s,double x,double y,double[][] points,int level)throws IOException{
  if(level<5||level>30||points.length!=5)throw new IOException("Invalid visible frame");
  double w=points[1][0]-points[0][0],h=points[2][1]-points[1][1];
  if(!(w>=.099&&h>=.099&&w<=51.00001&&h<=51.00001))throw new IOException("Invalid frame size");
  // Rebuild the rectangle before allowing laser output. Never accept arbitrary waypoints here.
  double[][] expected=frame(points[0][0],points[0][1],w,h);
  for(int i=0;i<5;i++)for(int j=0;j<2;j++)
   if(!(Math.abs(expected[i][j]-points[i][j])<.0001))throw new IOException("Invalid frame path");
  return trace(s,x,y,expected,level);
 }
 private String trace(Socket s,double x,double y,double[][] points,int level)throws IOException{
 socket=s;last="Before move · read report";
 for(double[] p:points)check(p[0],p[1]);
 String pre=Report.collect(s);
 position(pre,x,y);
 if(level>0)checkPower(pre);
 send("M5");
 String result="";
 try{
 int leg=0;
 for(double[] p:points){
 leg++;
 segment="Leg "+leg+"/"+points.length+" to X"+Engine.f(p[0])+" Y"+Engine.f(p[1]);
 s.setSoTimeout(25000);
 armed=true;
 String target=" X"+Engine.f(p[0])+" Y"+Engine.f(p[1]);
 // Leg one positions the head with the beam off. Each subsequent edge gets its own M4 and M5.
 if(level>0&&leg>1){
  send("M4 S0");
  send("G1"+target+" F1000 S"+level);
  send("M5 S0");
 }else send("G0"+target+" S0");
 s.setSoTimeout(8000);
 last="? · wait for motion to finish";
 long end=System.nanoTime()+25000000000L;
 while(true){
 if(cancelled)throw new IOException("Stopped");
 if(System.nanoTime()>end)throw new IOException("Still moving after 25 seconds");
 try{Thread.sleep(200);}catch(InterruptedException ex){throw new IOException("Interrupted");}
 s.getOutputStream().write("?".getBytes("US-ASCII"));
 String state=new BufferedReader(new InputStreamReader(s.getInputStream(),"US-ASCII")).readLine();
 if(state==null)throw new IOException("Disconnected");
 track(state);
 if(state.startsWith("<Idle|")&&state.endsWith(">"))break;
 if(!state.startsWith("<Run|"))throw new IOException("Unexpected state: "+state);
 }
 last="After move · read report";
 result=Report.collect(s);position(result,p[0],p[1]);
 if(level>0)checkPower(result);
 armed=false;
 }
 if(cancelled)throw new IOException("Stopped");
 return result;
 }catch(IOException|RuntimeException failure){
 if(armed)try{s.getOutputStream().write(24);}catch(Exception ignored){}
 throw failure;
 }finally{armed=false;}
 }
}
