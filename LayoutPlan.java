package uk.kes.etch;
/** Computes preview and control sizes in dp. Main converts the result to screen pixels. */
final class LayoutPlan {
 final boolean split;
 final int preview,margin,gap;
 LayoutPlan(int width,int height){
  split=width>=640;
  margin=width>=1000?24:width>=380?16:10;
  gap=split?24:0;
  int available=width-2*margin-gap;
  int pane=split?(width<900?available/2:available-Math.min(460,available*42/100)):available;
  preview=Math.max(120,Math.min(pane-24,Math.min(760,split?Math.max(196,height-210):Math.max(196,height*36/100))));
 }
}
