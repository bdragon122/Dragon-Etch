package uk.kes.etch;
import android.graphics.*;
import java.io.*;
import com.caverock.androidsvg.SVG;
/** Renders SVG into a bitmap so photos and SVG artwork share the same tracing pipeline. */
class Artwork{
 static Bitmap svg(InputStream input)throws Exception{
 ByteArrayOutputStream bytes=new ByteArrayOutputStream();
 byte[] buf=new byte[8192];int n;
 while((n=input.read(buf))!=-1){
 if(bytes.size()+n>4194304)throw new IOException("SVG exceeds 4 MB");
 bytes.write(buf,0,n);}
 String xml=bytes.toString("UTF-8");
 if(xml.contains("<!ENTITY")||xml.contains("<script")||xml.contains("@import"))throw new IOException("Export as plain SVG");
 int tags=0;
 for(int i=0;i<xml.length();i++)if(xml.charAt(i)=='<'&&++tags>20000)throw new IOException("Simplify SVG");
 SVG.setInternalEntitiesEnabled(false);
 SVG svg=SVG.getFromString(xml);
 float ratio=svg.getDocumentAspectRatio();
 if(!(ratio>0)||Float.isInfinite(ratio))throw new IOException("SVG needs a viewBox or dimensions");
 if(svg.getDocumentViewBox()==null)svg.setDocumentViewBox(0,0,svg.getDocumentWidth(),svg.getDocumentHeight());
 int w=Math.max(1,Math.round(1800*Math.min(1,ratio))),h=Math.max(1,Math.round(1800*Math.min(1,1/ratio)));
 svg.setDocumentWidth(w);svg.setDocumentHeight(h);
 Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
 svg.renderToCanvas(new Canvas(b));return b;
 }
}
