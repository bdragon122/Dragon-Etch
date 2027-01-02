package uk.kes.etch;
import android.app.*;
import android.os.*;
import android.net.*;
import android.widget.*;
import android.graphics.*;
import android.view.*;
import android.content.*;
import java.io.*;
import java.net.Socket;

/** Hosts the Android tabs and coordinates artwork, confirmation dialogs and machine sessions. */
public class Main extends Activity {
 LinearLayout root,controls;
 TextView log,info; EditText port,rs,rp,vs,vp,minimum;
 Button sample;Bitmap original,strip;TextView levels;CheckBox outer;SeekBar threshold;
 RadioGroup modes;View bed;Bitmap source,preview;Engine e;
 boolean busy;

 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 final int ink=0xff10191e,panel=0xff1a282e,muted=0xffadbec1,cream=0xfff4f2e8,accent=0xffffbd78,teal=0xff7ae0c6;
 LinearLayout body,canvas,deck,pages[],nav,host;
 ScrollView sc,left;
 Button[] tabs=new Button[5];
 int page=0;
 boolean wide;
 TextView limit;
 android.graphics.drawable.GradientDrawable tile(int color,int radius){
  android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
  d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 void space(View v,int top){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);controls.addView(v,p);
 }
 TextView label(String s,int n){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(n);t.setTextColor(n>=18?cream:muted);
  t.setPadding(0,dp(6),0,dp(4));if(n>=18)t.setTypeface(Typeface.DEFAULT_BOLD);controls.addView(t);return t;
 }
 void skin(Button b,int bg,int fg){
  b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),tile(bg,12),null));
  b.setStateListAnimator(null);b.setTextColor(fg);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setMinimumWidth(0);b.setMinWidth(0);b.setMinimumHeight(dp(48));b.setPadding(dp(6),dp(8),dp(6),dp(8));
 }
 Button button(String s,Runnable action){
  Button b=new Button(this);skin(b,0xff293d45,cream);b.setText(s);b.setOnClickListener(v->action.run());space(b,8);return b;
 }
 EditText field(String name,String val){
  LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);
  TextView t=new TextView(this);t.setText(name);t.setTextSize(15);t.setTextColor(cream);l.addView(t,new LinearLayout.LayoutParams(0,-2,1));
  EditText a=new EditText(this);a.setInputType(2);a.setSingleLine();a.setText(val);a.setHint("Set");a.setHintTextColor(muted);a.setTextColor(teal);a.setTextSize(17);a.setGravity(Gravity.CENTER);
  a.setBackground(tile(ink,10));a.setMinHeight(dp(48));a.setSelectAllOnFocus(true);a.setId(1000+View.generateViewId());t.setLabelFor(a.getId());
  l.addView(a,dp(86),-2);space(l,8);return a;
 }
 void section(int index,String name){
  controls=pages[index]=column();controls.setPadding(dp(14),dp(10),dp(14),dp(16));controls.setBackground(tile(panel,18));deck.addView(controls);
  label(name,19);
 }
 // Position zero is a prompt. Positions 1 through 26 map to S5 through S30 at $30=1000.
 static String[] frameChoices(){String[] options=new String[27];options[0]="Choose power";for(int i=5;i<=30;i++)options[i-4]=(i/10)+"."+(i%10)+"%";return options;}
 CheckBox litFrame;
 Button frameButton;
 Spinner frameLevel;
 LinearLayout frameSettings;
 int frameEpoch;
 void disarmFrame(){
  frameEpoch++;
  if(litFrame!=null)litFrame.setChecked(false);
 }
 void select(int idx){
  if(idx!=2)disarmFrame();
  page=idx;
  if(getCurrentFocus()!=null)getCurrentFocus().clearFocus();
  for(int i=0;i<5;i++){
   pages[i].setVisibility(i==idx?0:8);skin(tabs[i],i==idx?accent:ink,i==idx?ink:muted);
   tabs[i].setTextSize(13);tabs[i].setSelected(i==idx);
   tabs[i].setPadding(0,dp(8),0,dp(8));
  }
  canvas.setVisibility(wide||tracking||idx==0||idx==1||idx==4?0:8);
  sc.scrollTo(0,0);
 }
 void arrange(){
  float density=getResources().getDisplayMetrics().density;
  int w=root.getWidth()-root.getPaddingLeft()-root.getPaddingRight();
  if(w<=0)return;
  LayoutPlan plan=new LayoutPlan((int)(w/density),(int)(root.getHeight()/density));
  wide=plan.split;
  int margin=dp(plan.margin);
  body.setPadding(margin,dp(6),margin,dp(8));
  LinearLayout.LayoutParams bp=(LinearLayout.LayoutParams)bed.getLayoutParams();
  if(bp.height!=dp(plan.preview)){bp.height=dp(plan.preview);bed.setLayoutParams(bp);}
  if(canvas.getParent()!=(wide?left:host)){
   if(canvas.getParent()!=null)((ViewGroup)canvas.getParent()).removeView(canvas);
   if(wide)left.addView(canvas,new ScrollView.LayoutParams(-1,-2));
   else host.addView(canvas,0,new LinearLayout.LayoutParams(-1,-2));
   left.setVisibility(wide?0:8);select(page);
  }
  if(wide){
   int usable=w-2*margin-dp(plan.gap);
   int right=w/density<900?usable/2:Math.min(dp(460),usable*42/100);
   LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)left.getLayoutParams();
   if(lp.width!=usable-right||lp.rightMargin!=dp(plan.gap)){
    lp.width=usable-right;lp.rightMargin=dp(plan.gap);left.setLayoutParams(lp);
   }
  }
 }
 Head head;
 TextView readout;
 boolean tracking;
 Path outline;
 Engine cached;
 final Runnable expire=()->showHead(head,false);
 void showHead(Head h,boolean live){
  bed.removeCallbacks(expire);
  head=h;
  boolean current=live&&h!=null&&h.fresh(Head.now());
  readout.setTextColor(current?0xff66e9ff:muted);
  readout.setText(h==null?"Head position unavailable":String.format(java.util.Locale.UK,"%s   X %.2f   Y %.2f mm",current?"LIVE":"Last",h.x,h.y));
  if(current)bed.postDelayed(expire,Math.max(1,Head.STALE_MS-(Head.now()-h.time)));
  bed.invalidate();
 }
 void follow(Motion link){
  tracking=true;
  showHead(null,false);
  link.tracking=h->runOnUiThread(()->{
   if(active==link&&!link.cancelled&&!isDestroyed())showHead(h,true);
  });
  canvas.setVisibility(0);
  sc.scrollTo(0,0);left.scrollTo(0,0);
 }
 void endTrack(String report,boolean success){
  tracking=false;
  showHead(success?Head.parse(report):null,false);
  canvas.setVisibility(wide||page<2||page==4?0:8);
 }
 void mark(Canvas c,float scale){
  if(head==null)return;
  int checkpoint=c.save();
  c.translate((float)head.x,(float)head.screenY());
  c.scale(1/scale,1/scale);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  float r=dp(7),d=dp(11);
  for(int i=0;i<2;i++){
   p.setColor(i==0?0xff07171e:tracking&&head.fresh(Head.now())?0xff24eeff:0xffb4bbbf);
   p.setStrokeWidth(dp(i==0?4:2));c.drawCircle(0,0,r,p);
   c.drawLine(-d,0,d,0,p);c.drawLine(0,-d,0,d,p);
  }
  c.restoreToCount(checkpoint);
 }
 void setup(){
  root=column();root.setFocusableInTouchMode(true);root.requestFocus();root.setBackgroundColor(ink);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());v.post(this::arrange);return i;});
  setContentView(root);controls=root;
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(16),dp(6),dp(16),0);root.addView(header);
  ImageView logo=new ImageView(this);
  logo.setImageResource(getResources().getIdentifier("etch","drawable",getPackageName()));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(32),dp(32));lp.rightMargin=dp(8);header.addView(logo,lp);
  TextView title=new TextView(this);title.setText("Dragon Etch");title.setTextSize(22);title.setMaxLines(1);title.setAutoSizeTextTypeUniformWithConfiguration(13,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);title.setTextColor(cream);title.setTypeface(Typeface.DEFAULT_BOLD);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView badge=new TextView(this);badge.setText("T1 PRO   /   0.15.0-rc3");badge.setTextSize(12);badge.setLetterSpacing(.07f);badge.setTextColor(accent);header.addView(badge);
  log=label("Ready to design   ·   55 × 55 mm",13);log.setPadding(dp(16),dp(4),dp(16),dp(6));log.setMaxLines(3);log.setTextIsSelectable(true);
  warning=button("SD status unknown · Check machine · Recovery",()->select(3));
  skin(warning,0xffa63226,Color.WHITE);warning.setVisibility(pending().isEmpty()?8:0);
  stop=button("STOP   ·   Request reset",this::abort);skin(stop,0xffb33240,Color.WHITE);stop.setVisibility(8);
  nav=new LinearLayout(this);nav.setPadding(dp(8),0,dp(8),0);root.addView(nav);
  String[] names={"Design","Passes","Move","Device","Photo"};
  for(int i=0;i<5;i++){
   final int j=new int[]{0,4,1,2,3}[i];Button t=tabs[j]=new Button(this);t.setText(names[j]);t.setAllCaps(false);t.setMaxLines(1);t.setAutoSizeTextTypeUniformWithConfiguration(9,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);t.setOnClickListener(v->{
    ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);select(j);});
   nav.addView(t,new LinearLayout.LayoutParams(0,-2,1));
  }
  body=new LinearLayout(this);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
  left=new ScrollView(this);body.addView(left,new LinearLayout.LayoutParams(0,-1));
  sc=new ScrollView(this);body.addView(sc,new LinearLayout.LayoutParams(0,-1,1));
  host=column();sc.addView(host);canvas=column();canvas.setPadding(dp(10),dp(6),dp(10),dp(12));canvas.setBackground(tile(panel,18));
  deck=column();deck.setPadding(0,dp(8),0,0);host.addView(deck);
  pages=new LinearLayout[5];controls=canvas;
  label("WORK AREA     /     55 × 55 mm",13).setTextColor(teal);
  root.addOnLayoutChangeListener((v,a,b,c,d,f,g,h,i)->{if(c-a!=h-f||d-b!=i-g)root.post(this::arrange);});
 }
 int num(EditText a,int lo,int hi){try{int v=Integer.parseInt(a.getText().toString());if(v>=lo&&v<=hi)return v;}catch(Exception ignored){}
 if(a==minimum||a==rs||a==rp||a==vs||a==vp)select(1);else if(a==port)select(3);a.requestFocus();a.setError(lo+" to "+hi);throw new IllegalArgumentException("Check highlighted setting");}
 int mode(){return modes.getCheckedRadioButtonId()-10;}
 public void onCreate(Bundle b){
 super.onCreate(b);setup();
 bed=new View(this){protected void onDraw(Canvas c){
 float scale=Math.max(1,Math.min(getWidth(),getHeight())-dp(28))/55f;c.translate((getWidth()-55*scale)/2,dp(14));c.scale(scale,scale);
 Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0xfff4efdf);c.drawRect(0,0,55,55,p);p.setColor(0x22453215);
 for(int k=0;k<=55;k+=5){c.drawLine(k,0,k,55,p);c.drawLine(0,k,55,k,p);}
 if(e==null){p.setTextSize(3);p.setColor(0xff715d48);p.setTextAlign(Paint.Align.CENTER);
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.32f);p.setColor(0xff94603b);
 for(int n=0;n<3;n++){float mid=21+n*2.1f;Path layer=new Path();layer.moveTo(22,mid);layer.lineTo(27.5f,mid-2.6f);layer.lineTo(33,mid);layer.lineTo(27.5f,mid+2.6f);layer.close();c.drawPath(layer,p);}
 p.setStyle(Paint.Style.FILL);p.setTextSize(2.65f);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("Import artwork",27.5f,33,p);
 p.setTextSize(2);p.setTypeface(Typeface.DEFAULT);c.drawText("PNG   /   JPEG   /   SVG",27.5f,37,p);mark(c,scale);return;}
 c.save();
 if(drag!=null){renderArt(c,source,drag);handles(c,drag,scale);c.restore();mark(c,scale);return;}
 float x=(float)e.X(0),y=55-(float)e.Y(0);
 RectF rect=new RectF(x,y,x+(float)(e.w*e.step),y+(float)(e.h*e.step));
 if(mode()!=1)c.drawBitmap(preview,null,rect,new Paint(Paint.FILTER_BITMAP_FLAG));
 if(mode()!=0){p.setColor(0xffe34a19);p.setStrokeWidth(.19f);p.setStyle(Paint.Style.STROKE);p.setAntiAlias(true);
 if(cached!=e){cached=e;Path q=outline=new Path();for(int[] a:e.paths){q.moveTo((float)e.X(a[0]),55-(float)e.Y(a[0]));for(int j=1;j<a.length;j++)q.lineTo((float)e.X(a[j]),55-(float)e.Y(a[j]));}}c.drawPath(outline,p);}if(page==0&&strip==null&&art!=null)handles(c,art,scale);c.restore();mark(c,scale);
 }};
 bed.setOnTouchListener(this::dragDesign);bed.setOnClickListener(v->{if(source==null&&!busy)pick();});
 controls.addView(bed,-1,dp(260));bed.setContentDescription("Engraving preview with a 5 millimetre grid");
 readout=label("Head position unavailable",14);
 info=label("5 mm grid   ·   Orange marks the outline",13);
 section(0,"Artwork");
 skin(button("Import PNG, JPEG or SVG   +",this::pick),teal,ink);
 label("Import here for standard artwork. Use Photo for dithering.",14);
 label("ENGRAVING MODE",13);
 modes=new RadioGroup(this);modes.setOrientation(0);controls.addView(modes);
 int i=10;for(String s:new String[]{"Image","Vector","Multi"}){RadioButton r=new RadioButton(this);r.setText(s);r.setButtonDrawable((android.graphics.drawable.Drawable)null);r.setGravity(Gravity.CENTER);r.setMinHeight(dp(48));r.setPadding(0,0,0,0);r.setTextSize(14);
 android.graphics.drawable.StateListDrawable state=new android.graphics.drawable.StateListDrawable();
 state.addState(new int[]{android.R.attr.state_checked},tile(teal,12));state.addState(new int[]{},tile(ink,12));r.setBackground(state);
 r.setTextColor(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{ink,cream}));r.setId(i++);modes.addView(r,new RadioGroup.LayoutParams(0,-2,1));}modes.check(12);
 placementControls();outer=new CheckBox(this);outer.setText("Outside edges only");outer.setMinHeight(dp(48));outer.setButtonTintList(android.content.res.ColorStateList.valueOf(teal));outer.setChecked(true);controls.addView(outer);
 limit=label("Trace threshold   ·   128",14);threshold=new SeekBar(this);threshold.setMinimumHeight(dp(48));threshold.setThumbTintList(android.content.res.ColorStateList.valueOf(teal));threshold.setProgressTintList(android.content.res.ColorStateList.valueOf(teal));threshold.setMax(254);threshold.setProgress(127);controls.addView(threshold);
 threshold.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
 public void onProgressChanged(SeekBar s,int v,boolean u){limit.setText("Trace threshold   ·   "+(v+1));}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){if(source!=null)refresh();}});
 modes.setOnCheckedChangeListener((g,id)->{framed=null;bed.invalidate();syncMode();});outer.setOnCheckedChangeListener((v,z)->{if(source!=null)refresh();});
 hatchBox=new CheckBox(this);hatchBox.setText("Crosshatch fill  ±45°");hatchBox.setMinHeight(dp(48));
 hatchBox.setButtonTintList(android.content.res.ColorStateList.valueOf(teal));controls.addView(hatchBox);
 gapText=label("",14);gap=slider(11,3);
 insetText=label("",14);insetBar=slider(5,0);
 SeekBar.OnSeekBarChangeListener listener=new SeekBar.OnSeekBarChangeListener(){
 public void onProgressChanged(SeekBar s,int v,boolean user){if(user)options();}
 public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}};
 gap.setOnSeekBarChangeListener(listener);insetBar.setOnSeekBarChangeListener(listener);
 hatchBox.setOnCheckedChangeListener((v,z)->options());
 label("Hatch spacing controls fill density. Inset can remove fine outlines. Check the orange preview.",13);
 button("Fit to bed · 51 mm",()->{if(editable())setPlace(art.fit());});
 button("Update size & preview",this::refresh);
 button("Next   ·   Set passes",()->select(1));
 section(4,"Photo studio");
 skin(button("Import photo   +",this::pick),teal,ink);
 label("Imports fit to 51 mm in Image mode. Adjust size or add a Multi outline in Design.",14);
 label("Fill method",14);
 method=new Spinner(this);method.setMinimumHeight(dp(48));
 method.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,Photo.names));
 controls.addView(method);
 label("Choose Standard to turn photo processing off. Dots use black power. White stays blank.",14);
 adjustments=column();controls.addView(adjustments);controls=adjustments;
 bright=slider("Brightness",100,50,-50);
 contrast=slider("Contrast %",150,75,25);
 gamma=slider("Gamma × 100",150,50,50);
 cut=slider("Darkness threshold",254,127,1);
 sharp=check("Sharpen fine detail");
 coarse=check("0.20 mm dot spacing · Image only");
 button("Reset adjustments",()->{bright.setProgress(50);contrast.setProgress(75);gamma.setProgress(50);cut.setProgress(127);sharp.setChecked(false);coarse.setChecked(false);});
 controls=pages[4];
 button("Next   ·   Set passes",()->select(1));
 method.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
  public void onItemSelected(AdapterView<?> a,View v,int n,long id){if(n!=lastMethod){lastMethod=n;rp.setText("");changed();}}
  public void onNothingSelected(AdapterView<?> a){}
 });
 section(1,"Material & passes");
 label("Fitted module · select manually",14);
 module=new Spinner(this);module.setMinimumHeight(dp(48));
 module.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"1.6 W","0.5 W"}));controls.addView(module);
 material=label("Manual settings",15);material.setTextColor(teal);
 button("Load or manage materials",this::openMaterials);
 label("Presets store speed and power for the selected module, mode and fill. Check the module before use.",13);
 label("Speed in mm/min   ·   Power in %",14);rs=field("Image · mm/min","");minimum=field("Lightest mark · %","0");rp=field("Black power · %","");vs=field("Outline · mm/min","");vp=field("Outline · %","");
 label("Dots use black power. Greyscale also uses the lightest mark. The test strip always uses greyscale.",14);
 levels=label("",14);
 sample=button("Load 11-step test strip",this::toggleSample);
 android.text.TextWatcher watcher=new android.text.TextWatcher(){
 public void beforeTextChanged(CharSequence t,int a,int b,int c){}
 public void onTextChanged(CharSequence t,int a,int b,int c){}
 public void afterTextChanged(android.text.Editable t){clearPreset();legend();}
 };
 for(EditText f:new EditText[]{minimum,rp,rs,vs,vp})f.addTextChangedListener(watcher);
 module.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
  int prior=0;
  public void onNothingSelected(AdapterView<?> a){}
  public void onItemSelected(AdapterView<?> a,View v,int n,long id){
   if(n!=prior){prior=n;disarmFrame();framed=null;rp.setText("");vp.setText("");minimum.setText("0");log.setText("Module changed · check power and frame again");}
  }
 });
 button("Save material",this::saveMaterial);
 label("The selected mode determines which passes run. Set 1–1000 mm/min and 1–100% power.",14);
 skin(button("Simulate job · offline",this::simulate),accent,ink);
 skin(button("Next   ·   Position & frame",()->select(2)),teal,ink);
 section(2,"Position & frame");
 button("Home X/Y",()->new AlertDialog.Builder(this).setTitle("Home T1 Pro?").setMessage("The head will move towards the bottom-left switches. Clear the bed, close the enclosure and keep the physical power switch within reach. Wi-Fi stop can fail.").setNegativeButton("Cancel",null).setPositiveButton("Start homing",(d,k)->diagnose(true)).show());
 
 pos=label("Home X/Y and confirm bottom-left first",15);
 label("Jog increment",14);steps=new Spinner(this);steps.setMinimumHeight(dp(48));
 steps.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"0.1 mm","1 mm","5 mm","10 mm"}));steps.setSelection(1);controls.addView(steps);
 LinearLayout row=new LinearLayout(this);controls.addView(row);
 for(int j=0;j<4;j++){final int k=j;Button a=new Button(this);skin(a,ink,teal);a.setText(new String[]{"← X","X →","↓ Y","Y ↑"}[j]);a.setOnClickListener(v->{
 double d=new double[]{.1,1,5,10}[steps.getSelectedItemPosition()]*(k%2==0?-1:1);
 request(k<2?d:0,k>=2?d:0,4);});row.addView(a,new LinearLayout.LayoutParams(0,-2,1));}
 button("Return to home position · 0, 0",()->{if(!positioned){x=y=0;}request(-x,-y,4);});
 litFrame=new CheckBox(this);litFrame.setText("Visible laser framing · one pass");litFrame.setMinHeight(dp(48));
 litFrame.setSaveEnabled(false);litFrame.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
 controls.addView(litFrame);
 LinearLayout moveControls=controls;
 frameSettings=column();controls.addView(frameSettings);controls=frameSettings;
 TextView powerLabel=label("Framing power",15);
 frameLevel=new Spinner(this);frameLevel.setMinimumHeight(dp(48));frameLevel.setSaveEnabled(false);
 frameLevel.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
   frameChoices()));
 controls.addView(frameLevel);
 label("Experimental · uses the engraving laser. Even low output can injure eyes or mark material. Keep the enclosure closed and use suitable laser protection.",14);
 controls=moveControls;frameSettings.setVisibility(8);
 frameButton=button("Frame artwork · laser off",()->request(0,0,5));skin(frameButton,teal,ink);
 litFrame.setOnCheckedChangeListener((v,on)->{
  frameSettings.setVisibility(on?0:8);
  frameButton.setText(on?"Frame artwork · LASER ON":"Frame artwork · laser off");
  skin(frameButton,on?accent:teal,ink);
  if(on){
   int index=module.getSelectedItemPosition();
   powerLabel.setText("Framing power · "+module.getSelectedItem()+" selected in Passes");
   int saved=getSharedPreferences("framePermille",0).getInt("module"+index,0);frameLevel.setSelection(saved>=5&&saved<=30?saved-4:0);
  }
 });
 skin(button("Review engraving",this::review),0xffa33323,Color.WHITE);
 label("Laser-off moves use rapid speed. Travel limited to 0–53 mm. Frame artwork up to 51 mm. Each engraving homes automatically. Re-home after a reset. Use 1–1000 mm/min and 1–100% power.",14);
 section(3,"Hanboost T1 Pro");label("Wi-Fi   /   192.168.4.1",14);port=field("GRBL TCP port","8080");
 button("Open Wi-Fi settings",()->startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)));
 skin(button("Read machine report",()->diagnose(false)),teal,ink);
 button("Reconnect to SD job",this::reconnect);
 recover=button("Resolve after physical reset",this::resolve);
 recover.setVisibility(pending().isEmpty()?8:0);
 if(!pending().isEmpty())log.setText("SD job may still be running · "+pending()+" · Reconnect");
 button("Check SD card · read only",()->execute(false,null,null,true));
 button("Test SD upload and playback",()->new AlertDialog.Builder(this).setTitle("Run laser-off SD test?").setMessage("Adds one new DE…NC file to the card. Reads it back, then runs four one-second waits with the laser off. No axis moves. Stay at the machine and keep the enclosure closed. The file remains on the card.").setNegativeButton("Cancel",null).setPositiveButton("Run test",(d,k)->execute(false,null,null,false,true)).show());
 label("Wait for SD running before switching apps. Watch the machine throughout. Each job stays on the card.",14);
 label("Support Dragon Etch",19);
 Button coffee=button("☕  Buy me a coffee",this::coffee);
 skin(coffee,accent,ink);
 controls=body;
 syncMode();select(pending().isEmpty()?0:3);
 root.post(this::arrange);
 }
 static final String COFFEE_URL="https://pay.sumup.com/b2c/QTFR0YQD";
 void coffee(){
  if(COFFEE_URL.isEmpty()||busy)return;
  if(!pending().isEmpty()){log.setText("Check your SD job first");return;}
  new AlertDialog.Builder(this).setTitle("Support Dragon Etch").setMessage("Open the SumUp page in your browser?\n"+COFFEE_URL+"\n\nCheck the amount and recipient before paying. Leaving the app clears the current frame.")
  .setNegativeButton("Cancel",null).setPositiveButton("Open page",(d,k)->{
   if(busy||!pending().isEmpty())return;
   try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(COFFEE_URL)));}
   catch(ActivityNotFoundException err){log.setText("No browser available");}
  }).show();
 }
 void pick(){startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE),1);}
 CheckBox hatchBox;
 SeekBar gap,insetBar;
 TextView gapText,insetText;
 SeekBar slider(int max,int value){
  SeekBar a=new SeekBar(this);a.setMax(max);a.setProgress(value);a.setMinimumHeight(dp(48));
  a.setThumbTintList(android.content.res.ColorStateList.valueOf(teal));a.setProgressTintList(android.content.res.ColorStateList.valueOf(teal));
  controls.addView(a);return a;
 }
 int spacing(){return mode()!=1&&hatchBox.isChecked()?gap.getProgress()+3:0;}
 int inset(){return mode()==0?0:insetBar.getProgress();}
 String spacingText(){return Engine.f(Math.round((gap.getProgress()+3)*Math.sqrt(.005)*(coarse!=null&&bigDots()?2:1)*100)/100.0)+" mm";}
 void options(){
  if(loadedData!=null&&!loadedData.startsWith(contextKey()+"|"))clearPreset();
  gapText.setText("Hatch spacing · "+spacingText());
  insetText.setText("Outline inset · "+Engine.f(inset()/10.0)+" mm");
  hatchBox.setVisibility(mode()==1?8:0);
  gap.setVisibility(spacing()>0?0:8);gapText.setVisibility(gap.getVisibility());
  insetText.setVisibility(mode()==0?8:0);insetBar.setVisibility(insetText.getVisibility());
  if(source!=null)refresh();
 }
 int lastMethod;
 Spinner method;
 LinearLayout adjustments;
 SeekBar bright,contrast,gamma,cut;
 CheckBox sharp,coarse;
 int filter(){return strip!=null?5:Math.max(0,method.getSelectedItemPosition());}
 boolean bigDots(){return mode()==0&&filter()>0&&filter()<5&&coarse.isChecked();}
 void changed(){framed=null;syncMode();}
 CheckBox check(String name){
  CheckBox b=new CheckBox(this);b.setText(name);b.setMinHeight(dp(48));controls.addView(b);
  b.setOnCheckedChangeListener((v,on)->changed());return b;
 }
 SeekBar slider(String name,int max,int start,int offset){
  LinearLayout row=column();controls.addView(row);
  TextView t=new TextView(this);t.setTextColor(cream);row.addView(t);
  SeekBar b=new SeekBar(this);row.addView(b,-1,dp(44));b.setMax(max);b.setProgress(start);
  t.setText(name+"   ·   "+(start+offset));
  b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar bar,int value,boolean user){
    t.setText(name+"   ·   "+(value+offset));framed=null;
    bed.removeCallbacks(redraw);bed.postDelayed(redraw,80);
   }
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){}
  });return b;
 }
 final Runnable redraw=()->{if(source!=null&&!busy)refresh();};
 void legend(){
  try{
   int low=Integer.parseInt(minimum.getText().toString()),high=Integer.parseInt(rp.getText().toString());
   if(low<0||high>100||low>=high)throw new IllegalArgumentException();
   levels.setText(source==strip&&strip!=null?Photo.legend(low,high):"Mid-grey · "+Photo.power(128,high*10,low*10)/10.0+"%");
  }catch(IllegalArgumentException ex){levels.setText("Choose a black power above the lightest mark, up to 100%.");}
 }
 void toggleSample(){
  rp.setText("");
  framed=null;
  if(strip==null){
   original=source;priorPlace=place;priorArt=art;
   strip=Bitmap.createBitmap(Photo.strip(),330,20,Bitmap.Config.ARGB_8888);
   source=strip;place=Placement.fit(330,20,33);art=Grip.from(place);modes.check(10);hatchBox.setChecked(false);
   sample.setText("Close strip · restore artwork");
  }else{
   source=original;original=null;strip=null;place=priorPlace;art=priorArt;
   sample.setText("Load 11-step test strip");
  }
  if(source==null){e=null;bed.invalidate();info.setText("Import a photo");}else refresh();
  syncMode();log.setText(strip==null?"Test strip closed":"Test strip · 33 × 2 mm · frame before engraving");
 }
 Burn selectedJob(int mode)throws IOException{
  int imageSpeed=mode==1?0:num(rs,1,1000);
  int black=mode==1?0:num(rp,1,100);
  int outlineSpeed=mode==0?0:num(vs,1,1000);
  int outlinePower=mode==0?0:num(vp,1,100);
  if(mode!=1&&filter()==5)e.floorPower=num(minimum,0,black-1)*10;
  return new Burn(e,mode,imageSpeed,black,outlineSpeed,outlinePower);
 }
 void syncMode(){
 if(rs==null)return;options();
 adjustments.setVisibility(filter()==0||strip!=null||mode()==1?8:0);
 ((View)cut.getParent()).setVisibility(filter()==4?0:8);
 coarse.setVisibility(mode()==0&&filter()<5?0:8);
 levels.setVisibility(mode()==1||filter()!=5?8:0);legend();
 for(EditText field:new EditText[]{rs,rp,minimum,vs,vp}){
 boolean image=field==rs||field==rp||field==minimum;
 ((View)field.getParent()).setVisibility(mode()==(image?1:0)||field==minimum&&filter()!=5?8:0);
 }
 for(View v:new View[]{limit,outer,threshold})v.setVisibility(mode()==0?8:0);
 }
 // A successful frame belongs to this bitmap, size and port. Clear it on edits or movement.
 Bitmap framed;int framedPort;
 void simulate(){
 if(busy||!pending().isEmpty()){log.setText("Check the current job first");return;}
 try{
 prepare();
 SimulatorView.open(this,selectedJob(mode()));
 }catch(Exception ex){log.setText(ex.getMessage());}
 }
 Spinner module;
 TextView material;
 String loadedName,loadedData;
 SharedPreferences materials(){return getSharedPreferences("materials_v1",MODE_PRIVATE);}
 String contextKey(){
  String key=module.getSelectedItem()+" · "+new String[]{"Image","Vector","Multi"}[mode()];
  if(mode()!=1)key+=" · "+Photo.names[filter()]+(bigDots()?" · 0.20 mm":" · 0.10 mm")+
    (spacing()>0?" · hatch "+spacingText():" · plain");
  return key;
 }
 Preset currentPreset(){
  int m=mode(),b=m==1?0:num(rp,1,100);
  return new Preset(contextKey(),m==1?0:num(rs,1,1000),b,m!=1&&filter()==5?num(minimum,0,b-1):0,
   m==0?0:num(vs,1,1000),m==0?0:num(vp,1,100));
 }
 void clearPreset(){
  loadedName=loadedData=null;
  material.setText("Manual settings");
 }
 void saveMaterial(){
  try{
   if(strip!=null)throw new IllegalArgumentException("Close the test strip before saving");
   Preset p=currentPreset();
   EditText name=new EditText(this);name.setHint("Material and thickness");name.setSingleLine();
   name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(48)});
   new AlertDialog.Builder(this).setTitle("Save pass settings").setMessage(p.describe()).setView(name)
    .setNegativeButton("Cancel",null).setPositiveButton("Save",(d,i)->{
     String n=name.getText().toString().trim();
     if(n.isEmpty()){log.setText("Enter a material name");return;}
     Runnable save=()->{
      materials().edit().putString(n,p.encode()).apply();
      loadedName=n;loadedData=p.encode();material.setText("Saved · "+n);
     };
     if(materials().contains(n))new AlertDialog.Builder(this).setTitle("Replace "+n+"?")
      .setMessage(p.describe()).setNegativeButton("Cancel",null).setPositiveButton("Replace",(a,k)->save.run()).show();
     else save.run();
    }).show();
  }catch(IllegalArgumentException ex){log.setText(ex.getMessage());}
 }
 void openMaterials(){
  if(strip!=null){log.setText("Close the test strip first");return;}
  String[] names=materials().getAll().keySet().toArray(new String[0]);
  java.util.Arrays.sort(names,String.CASE_INSENSITIVE_ORDER);
  if(names.length==0){log.setText("Enter tested speeds and powers, then tap Save material.");return;}
  new AlertDialog.Builder(this).setTitle("Saved materials").setItems(names,(dialog,index)->{
   String n=names[index];String data=materials().getString(n,"");
   AlertDialog.Builder box=new AlertDialog.Builder(this).setTitle(n).setNegativeButton("Cancel",null)
    .setNeutralButton("Delete",(d,k)->new AlertDialog.Builder(this).setTitle("Delete "+n+"?")
      .setNegativeButton("Cancel",null).setPositiveButton("Delete",(x,y)->{
       materials().edit().remove(n).apply();if(n.equals(loadedName))clearPreset();
      }).show());
   try{
    Preset p=Preset.read(data);
    boolean fits=p.context.equals(contextKey())&&(mode()==1?p.imageSpeed==0:p.imageSpeed>0)
     &&(mode()==0?p.outlineSpeed==0:p.outlineSpeed>0);
    box.setMessage(p.describe()+(fits?"\n\nCheck the fitted module and material. Applying clears the frame.":"\n\nMatch the settings above first. Current selection\n"+contextKey()));
    if(fits)box.setPositiveButton("Apply",(d,k)->{
     framed=null;
     if(mode()!=1){rs.setText(""+p.imageSpeed);rp.setText(""+p.black);minimum.setText(""+p.minimum);}
     if(mode()!=0){vs.setText(""+p.outlineSpeed);vp.setText(""+p.outline);}
     loadedName=n;loadedData=data;material.setText("Applied · "+n);log.setText("Check settings and frame again");
    });
   }catch(IllegalArgumentException err){box.setMessage("Unreadable preset. Delete and save again.");}
   box.show();
  }).show();
 }
 void review(){
 if(busy)return;
 try{
 if(!positioned||source==null||framed!=source||framedPlace!=place||framedPort!=num(port,1,65535))
 throw new IOException("Frame this artwork and size first.");
 prepare();if(framedPlace!=place||framed==null)throw new IOException("Frame this placement first");int m=mode();
 Burn job=selectedJob(m);
 String msg="Module selected · "+module.getSelectedItem()+"\n"+(loadedData!=null&&loadedData.equals(currentPreset().encode())?"Material · "+loadedName+"\n":"Manual settings\n")+"Homes X/Y, returns to the frame corner with the laser off, then uploads and runs the SD job. Wait for SD running before switching apps.\n"+info.getText().toString()+(m==1?"":"\nImage · "+job.rs+" mm/min · "+job.rp+"% black"+(filter()==5?" · "+(e.floorPower/10)+"% minimum":"")+" · white off"+(strip!=null?"\n"+Photo.legend(e.floorPower/10,job.rp):""))+(m==0?"":"\nOutline · "+job.vs+" mm/min · "+job.vp+"%")+
 "\n\nConfirm the frame matches the material, settings suit the module, enclosure is closed and extraction is running. Stay at the power switch. Wireless stop can fail.";
 ProgressDialog wait=ProgressDialog.show(this,"Checking job","Estimating motion time…",true,true);
 new Thread(()->{
  try{
   Simulation estimate=new Simulation(job);
   String summary="Estimated motion · "+Preset.duration(estimate.total)+"\nExcludes acceleration, homing and upload.\n\n"+msg;
   runOnUiThread(()->{
    if(isFinishing()||isDestroyed()||!wait.isShowing())return;
    wait.dismiss();
    if(framed!=source||framed==null||busy){log.setText("Frame again before engraving");return;}
    new AlertDialog.Builder(this).setTitle("Fire laser · "+new String[]{"Image","Vector","Image then vector"}[m]).setMessage(summary).setNegativeButton("Cancel",null).setPositiveButton("Home & engrave",(dialog,k)->{
     if(framed==source&&positioned&&framed!=null)execute(false,null,job);
     else log.setText("Frame again before engraving");}).show();
   });
  }catch(Exception ex){runOnUiThread(()->{
   if(!isFinishing()&&!isDestroyed()&&wait.isShowing()){wait.dismiss();log.setText("Job check failed · "+ex.getMessage());}
  });}
 }).start();
 }catch(Exception ex){log.setText(ex.getMessage());}
 }
 boolean positioned;double x,y;TextView pos;Spinner steps;
 void updatePos(){pos.setText(!positioned?"Home X/Y and confirm bottom-left first":"X "+Engine.f(x)+"   Y "+Engine.f(y)+" mm");}
 void request(double dx,double dy,int kind){
 if(busy)return;
 if(!positioned){log.setText("Use Home X/Y and confirm the physical origin first");return;}
 try{
 final double[][] points;
 String description;
 if(kind==5){
 prepare();
 points=Motion.frame(place.x,place.y,place.w,place.h);description="From X "+Engine.f(place.x)+" Y "+Engine.f(place.y)+" mm, trace the "+Engine.f(e.w*e.step)+" × "+Engine.f(e.h*e.step)+" mm rectangle.";
 }else{
 Motion.check(x+dx,y+dy);points=new double[][]{{x+dx,y+dy}};
 description="Move to X "+Engine.f(x+dx)+"   Y "+Engine.f(y+dy)+" mm.";
 }
 if(kind==5&&litFrame.isShown()&&litFrame.isChecked()){
  final int power=frameLevel.getSelectedItemPosition()+4,index=module.getSelectedItemPosition();
  if(power<5||power>30||index<0){log.setText("Choose framing power first");return;}
  final String detail=module.getSelectedItem()+" · "+frameLevel.getSelectedItem()+" · one circuit";
  disarmFrame();framed=null;
  // A dialog can outlive the state it describes. Disarming again invalidates its confirmation.
  final int epoch=frameEpoch;
  new AlertDialog.Builder(this).setTitle("Fire engraving laser for framing?")
   .setMessage(detail+"\n"+description+"\nCheck the fitted module, protection, extraction and closed enclosure. The beam may mark or ignite material. Stay at the physical cutoff. Wi-Fi stop can fail.")
   .setNegativeButton("Cancel",null).setPositiveButton("Fire once",(d,k)->{
    if(epoch!=frameEpoch||index!=module.getSelectedItemPosition()||busy||!positioned||page!=2){
     log.setText("Frame cancelled · check position");return;
    }
    getSharedPreferences("framePermille",0).edit().putInt("module"+index,power).apply();
    execute(false,points,null,false,false,power);
   }).show();return;
 }
 new AlertDialog.Builder(this).setTitle("Laser-off move").setMessage((positioned?"":"Home X/Y first, then move. ")+description+" Clear the bed and keep the power switch within reach. Cancel if the machine was restarted or moved.").setNegativeButton("Cancel",null).setPositiveButton("Move",(d,k)->execute(false,points)).show();
 }catch(Exception ex){log.setText(ex.getMessage());}
 }
 protected void onActivityResult(int req,int result,Intent data){
 super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null)return;
 strip=null;original=null;framed=null;sample.setText("Load 11-step test strip");
 final Uri uri=data.getData();final boolean photoImport=page==4;
 busy=true;enable(nav,false);enable(controls,false);log.setText("Opening artwork…");
 new Thread(()->{
 try{Bitmap source;
 BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
 try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
 if(o.outWidth>65536||o.outHeight>65536)throw new IOException("Oversized image");
 o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>1800)o.inSampleSize*=2;o.inJustDecodeBounds=false;
 try(InputStream in=getContentResolver().openInputStream(uri)){source=BitmapFactory.decodeStream(in,null,o);}
 boolean svg=source==null;
 if(!svg){
  int orientation=1;
  try(InputStream in=getContentResolver().openInputStream(uri)){
   orientation=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);
  }catch(IOException|RuntimeException ignored){}
  Matrix mat=new Matrix();
  switch(orientation){
   case 2:mat.setScale(-1,1);break;
   case 3:mat.setRotate(180);break;
   case 4:mat.setScale(1,-1);break;
   case 5:mat.setRotate(90);mat.postScale(-1,1);break;
   case 6:mat.setRotate(90);break;
   case 7:mat.setRotate(-90);mat.postScale(-1,1);break;
   case 8:mat.setRotate(-90);break;
  }
  if(!mat.isIdentity())source=Bitmap.createBitmap(source,0,0,source.getWidth(),source.getHeight(),mat,true);

 }
 if(svg)try(InputStream in=getContentResolver().openInputStream(uri)){source=Artwork.svg(in);}
 final Bitmap decoded=source;
 runOnUiThread(()->{
 if(isFinishing()||isDestroyed())return;
 busy=false;enable(nav,true);enable(controls,true);this.source=decoded;place=Placement.fit(decoded.getWidth(),decoded.getHeight(),photoImport&&!svg?51:35);art=Grip.from(place);ratioLock.setChecked(true);
 if(photoImport&&!svg){modes.check(10);hatchBox.setChecked(false);}
  lastMethod=photoImport&&!svg?Math.max(1,filter()):0;method.setSelection(lastMethod);rp.setText("");syncMode();refresh();log.setText("Artwork imported");if(svg)log.setText("SVG · visible edges traced at 0.1 mm. Check fine strokes.");

 });
 }catch(Exception | StackOverflowError | OutOfMemoryError ex){
 runOnUiThread(()->{
 if(isFinishing()||isDestroyed())return;
 busy=false;enable(nav,true);enable(controls,true);
 source=null;e=null;bed.invalidate();info.setText("Import failed");log.setText("Try a smaller PNG, JPEG or plain SVG up to 4 MB");
 });
 }
 }).start();
 }
 void refresh(){try{prepare();}catch(Exception ex){log.setText(ex.getMessage());}}
 Placement place,priorPlace,framedPlace;
 float touchX,touchY;
 boolean editable(){
  if(busy||source==null||strip!=null||place==null||!pending().isEmpty()){
   log.setText("Import artwork, close the test strip or resolve the current job first");return false;
  }
  return true;
 }
 void setPlace(Grip next){
  framed=null;disarmFrame();art=next;refresh();
 }
 void row(String[] titles, java.util.function.IntConsumer action){
  LinearLayout line=new LinearLayout(this);space(line,6);
  for(int i=0;i<titles.length;i++){
   final int n=i;Button b=new Button(this);skin(b,0xff293d45,cream);b.setText(titles[i]);
   b.setOnClickListener(v->{if(editable())action.accept(n);});
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);line.addView(b,lp);
  }
 }
 CheckBox ratioLock;
 Grip art,priorArt,drag;
 int handleX,handleY;
 boolean rotating,blocked;
 void placementControls(){
  row(new String[]{"Flip ↔","Centre","Flip ↕"},n->setPlace(n==1?art.move(27.5,27.5):art.mirror(n==0)));
  ratioLock=new CheckBox(this);ratioLock.setText("Lock aspect ratio");ratioLock.setChecked(true);
  ratioLock.setMinHeight(dp(48));controls.addView(ratioLock);
  label("Drag inside to move. Pull teal handles to resize. Drag the orange handle to rotate. Unlock to stretch.",14);
 }
 // Both the live drag and the job raster use the original bitmap and the same transform.
 void renderArt(Canvas c,Bitmap image,Grip g){
  c.save();c.translate((float)g.x,(float)g.y);c.rotate(g.angle);
  c.scale(g.fx?-1:1,g.fy?-1:1);
  float a=(float)g.w/2,b=(float)g.h/2;
  c.drawBitmap(image,null,new RectF(-a,-b,a,b),new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG));
  c.restore();
 }
 double arm(Grip g,float scale){
  double top=-g.h/2-dp(29)/scale;
  double u=g.px(0,top),v=g.py(0,top);
  if(u>=1&&u<=54&&v>=1&&v<=54)return top;
  double bottom=-top;
  u=g.px(0,bottom);v=g.py(0,bottom);
  if(u>=1&&u<=54&&v>=1&&v<=54)return bottom;
  return -Math.max(g.h/4,g.h/2-dp(26)/scale);
 }
 void handles(Canvas c,Grip g,float scale){
  c.save();c.translate((float)g.x,(float)g.y);c.rotate(g.angle);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  float a=(float)g.w/2,b=(float)g.h/2,r=dp(5)/scale,t=(float)arm(g,scale);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1)/scale);p.setColor(0xff09695f);
  c.drawRect(-a,-b,a,b,p);c.drawLine(0,t<0?-b:b,0,t,p);
  p.setStyle(Paint.Style.FILL);
  for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
   if(i==0&&j==0||i==0&&a<2*r||j==0&&b<2*r)continue;
   p.setColor(Color.WHITE);c.drawCircle(i*a,j*b,r*1.23f,p);
   p.setColor(0xff08786c);c.drawCircle(i*a,j*b,r,p);
  }
  p.setColor(0xff562806);c.drawCircle(0,t,1.85f*r,p);
  p.setColor(0xffffae53);c.drawCircle(0,t,1.5f*r,p);
  p.setColor(0xff562806);c.drawCircle(0,t,.55f*r,p);
  c.restore();
 }
 String dimensions(Grip g){
  return Engine.f(Math.round(g.w*100)/100.)+" × "+Engine.f(Math.round(g.h*100)/100.)+" mm  ·  "+g.angle+"°";
 }
 boolean dragDesign(View view,MotionEvent event){
  float scale=Math.max(1,Math.min(view.getWidth(),view.getHeight())-dp(28))/55f;
  float u=(event.getX()-view.getWidth()/2f)/scale+27.5f,t=(event.getY()-dp(14))/scale;
  int action=event.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   if(page!=0||busy||strip!=null||art==null||source==null||e==null||!pending().isEmpty())return false;
   double a=art.w/2,b=art.h/2,l=art.localX(u-art.x,t-art.y),m=art.localY(u-art.x,t-art.y);
   double distance=dp(17)/scale;
   handleX=handleY=0;blocked=false;
   rotating=Math.hypot(l,m-arm(art,scale))<distance;
   if(!rotating){
    boolean inside=Math.abs(l)<=a&&Math.abs(m)<=b;
    boolean centre=Math.abs(l)<a*.45&&Math.abs(m)<b*.45;
    if(!centre)for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
     if(i==0&&j==0||i==0&&a<2*dp(5)/scale||j==0&&b<2*dp(5)/scale)continue;
     double d=Math.hypot(l-i*a,m-j*b);
     if(d<distance){handleX=i;handleY=j;distance=d;}
    }
    if(!inside&&handleX==0&&handleY==0)return false;
   }
   touchX=u;touchY=t;drag=art;view.getParent().requestDisallowInterceptTouchEvent(true);return true;
  }
  if(drag==null)return false;
  boolean done=action==MotionEvent.ACTION_UP;
  if(done||action==MotionEvent.ACTION_MOVE){
   double dx=u-touchX,dy=t-touchY;
   if(rotating){
    double rad=Math.atan2(t-art.y,u-art.x)-Math.atan2(touchY-art.y,touchX-art.x);
    Grip candidate=art.rotate(art.angle+(int)Math.round(Math.toDegrees(rad)));
    blocked=!candidate.fits();
    if(!blocked)drag=candidate.move(art.x,art.y);
   }else if(handleX!=0||handleY!=0)drag=art.resize(handleX,handleY,dx,dy,ratioLock.isChecked());
   else drag=art.move(art.x+dx,art.y+dy);
   Placement frame=drag.frame(.1);
   info.setText(blocked?"Too large to rotate · resize first":dimensions(drag)+"  ·  X "+Engine.f(frame.x)+" Y "+Engine.f(frame.y));
  }
  if(done||action==MotionEvent.ACTION_CANCEL){
   Grip next=drag;drag=null;view.getParent().requestDisallowInterceptTouchEvent(false);
   if(done&&!busy&&!blocked)setPlace(next);else refresh();
   if(blocked)log.setText("Rotation cancelled · resize first");
  }
  bed.invalidate();return true;
 }
 void prepare(){
 if(source==null)throw new IllegalArgumentException("Choose artwork first");
 if(strip!=null&&(mode()!=0||hatchBox.isChecked()))throw new IllegalArgumentException("Close the strip in Passes or use Image, 33 mm, crosshatch off");
 double pitch=bigDots()?.2:.1;
 Placement bounds=art.frame(pitch);
 if(place==null||place.x!=bounds.x||place.y!=bounds.y||place.w!=bounds.w||place.h!=bounds.h){
  place=bounds;framed=null;
 }
 int w=(int)Math.round(place.w/pitch),h=(int)Math.round(place.h/pitch);
 double mm=Math.max(place.w,place.h);
 Bitmap small=source;
 while(filter()!=0&&small.getWidth()>2*art.w/pitch&&small.getHeight()>2*art.h/pitch)
  small=Bitmap.createScaledBitmap(small,small.getWidth()/2,small.getHeight()/2,true);
 int chosen=filter();
 int[] a=new int[w*h],gray=new int[w*h];
 Bitmap rasterImage=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
 Canvas target=new Canvas(rasterImage);
 target.scale((float)(1/pitch),(float)(1/pitch));
 target.translate((float)-place.x,(float)(place.y+place.h-55));
 renderArt(target,small,art);
 rasterImage.getPixels(a,0,w,0,0,w,h);rasterImage.recycle();
 boolean any=false;
 for(int j=0;j<a.length;j++){
  int c=a[j];
  int dark=(255-(299*Color.red(c)+587*Color.green(c)+114*Color.blue(c))/1000)*Color.alpha(c)/255;
  a[j]=chosen==0?Math.round(dark/17f)*17:Photo.darkness(c);
 }
 // Darkness stops at 255. Threshold 256 skips contour creation for image-only jobs.
 e=new Engine(w,h,a,mode()==0?256:threshold.getProgress()+1,mm,outer.isChecked(),spacing(),inset(),place);
 if(mode()!=1&&strip==null&&filter()!=0){
  int[] raster=Photo.process(a,w,filter(),bright.getProgress()-50,contrast.getProgress()+25,gamma.getProgress()+50,sharp.isChecked(),cut.getProgress()+1);
  System.arraycopy(raster,0,a,0,a.length);
 }
 for(int j=0;j<a.length;j++){gray[j]=Color.argb(a[j],0,0,0);any|=a[j]>0;}
 if(spacing()>0)for(int i=0;i<gray.length;i++)if(!e.marked(i%w,i/w))gray[i]=0;
 preview=Bitmap.createBitmap(gray,w,h,Bitmap.Config.ARGB_8888);
 info.setText(dimensions(art)+"  ·  Frame X "+Engine.f(place.x)+"   Y "+Engine.f(place.y)+" mm   ·   "+Engine.f(w*e.step)+" × "+Engine.f(h*e.step)+" mm"+(mode()==1?"":" · "+Photo.names[filter()]+" · "+Engine.f(e.step)+" mm")+(mode()==0?"":" · "+e.paths.size()+" contours")+(spacing()>0?" · Crosshatch "+spacingText():"")+(inset()>0?" · Inset "+Engine.f(inset()*.1)+" mm":""));bed.invalidate();
 if(!any)throw new IllegalArgumentException("Artwork is blank");}
 void enable(View v,boolean on){v.setEnabled(on);if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)enable(g.getChildAt(i),on);}}

 String report;
 void showReport(){
 TextView t=new TextView(this);t.setText(report);t.setTextSize(15);t.setTextIsSelectable(true);t.setPadding(dp(18),dp(8),dp(18),dp(8));
 ScrollView sc=new ScrollView(this);sc.addView(t);
 new AlertDialog.Builder(this).setTitle("T1 Pro · Machine report").setView(sc)
 .setPositiveButton("Copy report",(d,k)->{getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("T1 Pro",report));log.setText("Report copied");})
 .setNegativeButton("Close",null).show();
 }
 Button stop;Home active;
 void abort(){if(active!=null){active.cancel();showHead(null,false);log.setText("Stop requested · check machine immediately");}}
 SdJob sd;boolean watching;
 String verifiedOffset;
 int verifiedPort;
 Button warning,recover;
 void invalidatePosition(){
  framed=null;verifiedOffset=null;positioned=false;updatePos();
 }
 void lockStatus(){
  boolean pendingJob=!pending().isEmpty();
  warning.setVisibility(pendingJob?0:8);recover.setVisibility(pendingJob?0:8);
  if(pendingJob){invalidatePosition();select(3);}
 }
 void confirmOrigin(String key,int tcp){
  invalidatePosition();
  new AlertDialog.Builder(this).setTitle("Check the physical origin")
   .setMessage("The controller reports X0 Y0 after homing. Confirm the head is physically at the bottom-left home position on your T1 Pro. If unsure, cancel.\n"+key+"\nNo offsets have been written.")
   .setNegativeButton("Cancel",null).setPositiveButton("At bottom left",(d,k)->{
    if(busy||!pending().isEmpty()||isFinishing()||isDestroyed())return;
    verifiedOffset=key;verifiedPort=tcp;x=y=0;positioned=true;updatePos();log.setText("Home checked · frame before engraving");
   }).show();
 }
 void resolve(){
  String file=pending();
  if(busy||file.isEmpty())return;
  new AlertDialog.Builder(this).setTitle("Unknown outcome · "+file)
   .setMessage("Reconnect first if the job might still be running. Continue only after you have physically verified the machine has stopped, power cycled the same engraver and rejoined its Wi-Fi. This checks idle status and clears the local lock. It cannot prove completion or stop a running job.")
   .setNegativeButton("Cancel",null).setPositiveButton("I power cycled · check idle",(d,k)->{
    if(!busy&&file.equals(pending()))reconnect(true);
   }).show();
 }
 String pending(){return getSharedPreferences("sd",0).getString("file","");}
 SdJob.Ui updates(Motion c){return new SdJob.Ui(){
 public void update(String t){runOnUiThread(()->{if(active==c&&!c.cancelled)log.setText(t);});}
 public void record(String f)throws IOException{SharedPreferences prefs=getSharedPreferences("sd",0);
 String prior=pending();
 if(!prefs.edit().putString("file",f).commit()){
  if(f.isEmpty())prefs.edit().putString("file",prior).commit();
  throw new IOException("Could not save job state");
 }}
 };}
 void reconnect(){reconnect(false);}
 // Observe the saved job without issuing another playback command.
 void reconnect(boolean resolving){
 if(busy)return;
 String file=pending();if(file.isEmpty()){log.setText("No pending SD job");return;}
 Motion c=new Motion();active=c;busy=true;watching=true;follow(c);enable(nav,false);enable(controls,false);stop.setVisibility(0);log.setText("Checking "+file);
 new Thread(()->{
 String message;
 try{
 ConnectivityManager cm=getSystemService(ConnectivityManager.class);Network wifi=null;
 for(Network n:cm.getAllNetworks()){NetworkCapabilities cap=cm.getNetworkCapabilities(n);if(cap!=null&&cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))wifi=n;}
 if(wifi==null)throw new IOException("Join the T1 Wi-Fi");
 try(Socket s=wifi.getSocketFactory().createSocket()){
 s.connect(new java.net.InetSocketAddress("192.168.4.1",getSharedPreferences("sd",0).getInt("port",8080)),3000);
 if(resolving){
  for(int i=0;i<3;i++){
   if(c.cancelled)throw new IOException("Cancelled");
   Home.verify(Report.collect(s));if(i<2)Thread.sleep(500);
  }
  message="Lock cleared after manual reset · outcome unknown · Home X/Y required";
 }else message=SdJob.monitor(s,file,c,updates(c));
 if(c.cancelled||!file.equals(pending()))throw new IOException("Check pending job");
 updates(c).record("");
 }
 }catch(Exception ex){message="Check machine. "+ex.getMessage();}
 String msg=message;runOnUiThread(()->{watching=false;endTrack(msg,!c.cancelled&&msg.contains("End of report"));active=null;busy=false;positioned=false;updatePos();enable(nav,true);enable(controls,true);stop.setVisibility(8);invalidatePosition();lockStatus();log.setText(msg);if(!pending().isEmpty()&&!isFinishing()&&!isDestroyed()){report=msg;showReport();}});
 }).start();}
 protected void onPause(){
 disarmFrame();
 framed=null;
 if(!watching&&active!=null){
 synchronized(active){if(sd==null||!sd.started)abort();}
 }
 super.onPause();}

 void diagnose(boolean home){execute(home,null);}
 void execute(boolean home,double[][] points){
 execute(home,points,null);}
 void execute(boolean home,double[][] points,Burn job){execute(home,points,job,false);}
 void execute(boolean home,double[][] points,Burn job,boolean card){execute(home,points,job,card,false);}
 void execute(boolean home,double[][] points,Burn job,boolean card,boolean trial){
 execute(home,points,job,card,trial,0);
 }
 void execute(boolean home,double[][] points,Burn job,boolean card,boolean trial,int light){
 disarmFrame();
 if(!pending().isEmpty()){log.setText("Check machine and reconnect to SD job first");return;}
 if(trial)framed=null;
 boolean burn=job!=null,motion=points!=null,travel=motion||home||burn;
 if(travel)framed=null;
 if(busy)return;final int tcp;try{tcp=num(port,1,65535);}catch(Exception ex){return;}
 if((motion||burn)&&(!positioned||verifiedOffset==null||tcp!=verifiedPort)){
  invalidatePosition();select(2);log.setText("Use Home X/Y and confirm the physical origin first");return;
 }
 if(home)invalidatePosition();
 sd=null;final Motion cycle=travel?new Motion(verifiedOffset):null;active=cycle;if(travel)follow(cycle);
 stop.setVisibility(travel?0:8);root.setKeepScreenOn(travel);
 busy=true;enable(nav,false);enable(controls,false);log.setText(light>0?"LASER FRAME · stay at the cutoff":trial?"Testing SD card · laser off":burn?"Preparing SD job · keep app open":motion?"Moving · laser off":home?"Checking settings and homing…":"Reading T1 Pro settings…");
 new Thread(()->{
 String result;
 try{
 ConnectivityManager cm=getSystemService(ConnectivityManager.class);Network wifi=null;
 for(Network n:cm.getAllNetworks()){NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c!=null&&c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))wifi=n;}
 if(wifi==null)throw new IOException("Join the T1 Wi-Fi first");

 try(Socket s=wifi.getSocketFactory().createSocket()){
 s.connect(new java.net.InetSocketAddress("192.168.4.1",tcp),3000);
 if(burn){
 updates(cycle).update("Homing before engraving · laser off");
 cycle.homeThenMove(s,new double[][]{{x,y}});
 if(cycle.cancelled)throw new IOException("Stopped");
 if(!getSharedPreferences("sd",0).edit().putInt("port",tcp).commit())throw new IOException("Cannot save connection");
 SdJob run=new SdJob(wifi.getSocketFactory(),job);
 synchronized(cycle){sd=run;}
 result=run.play(cycle,s,x,y,updates(cycle));
 updates(cycle).record("");
 }else if(light>0){
  result=cycle.visible(s,x,y,points,light);
 }else result=trial?new SdTrial(wifi.getSocketFactory()).run(s):card?Card.inspect(s,wifi.getSocketFactory()):motion?(positioned?cycle.move(s,x,y,points):cycle.homeThenMove(s,points)):home?cycle.run(s):Report.collect(s);
 if(home)cycle.position(result,0,0);
 if(travel)result="Verified\n"+result;}
 }catch(Exception ex){result=(burn&&cycle.last.startsWith("Second preflight")?"SD uploaded · playback not requested. Check machine.\n":light>0?"Laser state unverified. Check machine immediately.\n":travel?"Position unverified. Check machine.\n":"Connection: ")+ex.getMessage()+(travel?cycle.details():"");}
 String msg=result;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;if(travel)endTrack(msg,!cycle.cancelled&&msg.startsWith("Verified"));else if(!trial&&!card)showHead(Head.parse(msg),false);active=null;stop.setVisibility(8);root.setKeepScreenOn(false);busy=false;enable(nav,true);enable(controls,true);report=msg;lockStatus();
 if(travel){
 if(msg.startsWith("Verified")&&!cycle.cancelled){
 if(burn){
 try{double[] end=Burn.coords(msg);x=end[0];y=end[1];updatePos();log.setText("SD ended · idle · laser off");}
 catch(Exception ex){positioned=false;updatePos();log.setText("Check final position");}return;}
 if(motion&&points.length==5){framed=source;framedPlace=place;framedPort=tcp;}
 if(home){confirmOrigin(cycle.offset,tcp);return;}else{double[] last=points[points.length-1];x=last[0];y=last[1];positioned=true;}
 updatePos();log.setText(pos.getText());return;
 }
 invalidatePosition();
 if(light>0){log.setText("Laser state unknown · check machine immediately");showReport();return;}}
 log.setText(pending().isEmpty()?"Machine report ready":"Check machine · SD job may still run · Reconnect");showReport();});
 }).start();}
}
