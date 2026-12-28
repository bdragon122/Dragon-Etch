using System;
using System.IO;
using System.Globalization;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Controls.Primitives;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Media.Imaging;
using Microsoft.Win32;

namespace DragonEtch.Windows {
internal static class Program {
 [STAThread] public static void Main(){var app=new Application();app.Run(new Studio());}
}
internal class Studio:Window {
 internal static readonly SolidColorBrush Back=C("#10151B"),Panel=C("#192128"),Field=C("#242F38"),BorderInk=C("#35424D"),TextInk=C("#E8EDF2"),Muted=C("#A3B3C2"),Accent=C("#61D9AF"),DarkInk=C("#10291F");
 static SolidColorBrush C(string value){return new SolidColorBrush((Color)ColorConverter.ConvertFromString(value));}
 static void Set(SolidColorBrush brush,string color){brush.Color=(Color)ColorConverter.ConvertFromString(color);}
 bool dark;
 readonly Button theme=Btn("Dark mode",false);
 static string ThemePath(){return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"DragonEtch","Windows","theme.txt");}
 static bool LoadTheme(){try{return File.Exists(ThemePath())&&File.ReadAllText(ThemePath()).Trim()=="dark";}catch{return false;}}
 void ApplyTheme(bool useDark,bool persist){
  dark=useDark;
  if(dark){Set(Back,"#10151B");Set(Panel,"#192128");Set(Field,"#242F38");Set(BorderInk,"#35424D");Set(TextInk,"#E8EDF2");Set(Muted,"#A3B3C2");Set(Accent,"#61D9AF");Set(DarkInk,"#10291F");}
  else{Set(Back,"#EDF1F3");Set(Panel,"#FFFFFF");Set(Field,"#F2F5F6");Set(BorderInk,"#BBC9CE");Set(TextInk,"#243339");Set(Muted,"#53686E");Set(Accent,"#087A59");Set(DarkInk,"#FFFFFF");}
  theme.Content=dark?"Light mode":"Dark mode";
  theme.ToolTip=dark?"Switch to light theme":"Switch to dark theme";
  bed.SetTheme(dark);bed.InvalidateVisual();
  if(persist){try{string path=ThemePath();Directory.CreateDirectory(Path.GetDirectoryName(path));File.WriteAllText(path,dark?"dark":"light");}catch(IOException){}catch(UnauthorizedAccessException){}}
 }
 readonly Bed bed=new Bed();
 readonly ComboBox photo=new ComboBox(),mode=new ComboBox(),module=new ComboBox(),material=new ComboBox();
 readonly Slider size=NewSlider(1,51,35,1),bright=NewSlider(-50,50,0,1),contrast=NewSlider(50,150,100,1),gamma=NewSlider(50,200,100,1),threshold=NewSlider(1,255,128,1),speed=NewSlider(100,1000,600,50),power=NewSlider(1,100,20,1);
 readonly CheckBox hatch=new CheckBox{Content="Crosshatch overlay"},sharp=new CheckBox{Content="Sharpen image"};
 readonly TextBlock sourceName=T("No artwork",14,TextInk),estimate=T("Waiting for artwork",12,Muted),status=T("OFFLINE PREVIEW  •  No machine connected",12,Accent),dimensions=T("",12,Muted),bedStatus=T("",12,Muted);
 readonly Button frame=Btn("Preview frame",false),run=Btn("Simulate job",true),stop=Btn("Stop preview",false);
 BitmapSource source;
 bool ready;
 public Studio(){
  Title="Dragon Etch · Windows — Offline Alpha"; Width=1350;Height=850;MinWidth=1000;MinHeight=670;Background=Back;Foreground=TextInk;FontFamily=new FontFamily("Segoe UI");FontSize=13;
  Resources[typeof(Button)]=ButtonStyle();Resources[typeof(ComboBox)]=ComboStyle();
  var root=new DockPanel();Content=root;
  var menu=new Menu{Background=Back,Foreground=TextInk,Padding=new Thickness(8,3,8,3)};
  var file=new MenuItem{Header="_File",Foreground=TextInk,Background=Panel};file.Items.Add(Item("_Open image…",Import));file.Items.Add(Item("_Load demonstration",Demo));file.Items.Add(new Separator());file.Items.Add(Item("E_xit",Close));menu.Items.Add(file);
  var view=new MenuItem{Header="_View",Foreground=TextInk,Background=Panel};view.Items.Add(Item("_Fit workbed",()=>bed.Fit()));view.Items.Add(Item("_Refresh preview",Refresh));menu.Items.Add(view);
  var help=new MenuItem{Header="_Help",Foreground=TextInk,Background=Panel};help.Items.Add(Item("_About",()=>MessageBox.Show(this,"Dragon Etch for Windows • 0.1.1 offline alpha\nNo hardware connection or machine-ready G-code.\nGPL v3. A desktop companion to the Android project.","About")));menu.Items.Add(help);
  DockPanel.SetDock(menu,Dock.Top);root.Children.Add(menu);
  var header=new Grid{Background=Panel,Margin=new Thickness(0,0,0,1),Height=72};
  header.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(1,GridUnitType.Star)});header.ColumnDefinitions.Add(new ColumnDefinition{Width=GridLength.Auto});
  var brand=new StackPanel{Margin=new Thickness(20,9,10,8)};brand.Children.Add(T("DRAGON ETCH",23,Accent,FontWeights.SemiBold));brand.Children.Add(T("WORKSPACE  /  HANBOOST T1 PRO",11,Muted));header.Children.Add(brand);
  var actions=new StackPanel{Orientation=Orientation.Horizontal,VerticalAlignment=VerticalAlignment.Center,Margin=new Thickness(8,0,16,0)};
  var open=Btn("Open image",false);open.Click+=(s,e)=>Import();var sample=Btn("Demo",false);sample.Click+=(s,e)=>Demo();var fit=Btn("Fit view",false);fit.Click+=(s,e)=>bed.Fit();actions.Children.Add(open);actions.Children.Add(sample);actions.Children.Add(fit);theme.Click+=(s,e)=>ApplyTheme(!dark,true);actions.Children.Add(theme);Grid.SetColumn(actions,1);header.Children.Add(actions);DockPanel.SetDock(header,Dock.Top);root.Children.Add(header);
  var footer=new Grid{Background=Panel,Height=44};footer.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(1,GridUnitType.Star)});footer.ColumnDefinitions.Add(new ColumnDefinition{Width=GridLength.Auto});status.Margin=new Thickness(18,12,8,0);footer.Children.Add(status);bedStatus.Margin=new Thickness(8,12,18,0);Grid.SetColumn(bedStatus,1);footer.Children.Add(bedStatus);DockPanel.SetDock(footer,Dock.Bottom);root.Children.Add(footer);
  var main=new Grid{Margin=new Thickness(12)};main.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(254),MinWidth=220});main.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(6)});main.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(1,GridUnitType.Star),MinWidth=350});main.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(6)});main.ColumnDefinitions.Add(new ColumnDefinition{Width=new GridLength(278),MinWidth=240});root.Children.Add(main);
  var left=Side(main,0);Section(left,"01  ARTWORK");left.Children.Add(sourceName);left.Children.Add(dimensions);AddCombo(left,"Engraving mode",mode,new[]{"Raster / photo","Outline preview","Photo + outline"},0);AddSlider(left,"Artwork size (mm)",size,"0");AddCombo(left,"Image processing",photo,PhotoCore.Names,0);Section(left,"02  IMAGE ADJUSTMENT");AddSlider(left,"Brightness",bright,"0");AddSlider(left,"Contrast",contrast,"0");AddSlider(left,"Gamma ×100",gamma,"0");AddSlider(left,"Threshold",threshold,"0");StyleCheck(sharp);StyleCheck(hatch);left.Children.Add(sharp);left.Children.Add(hatch);left.Children.Add(T("Standard mode preserves the original tones. Select Greyscale or a dither mode to adjust them.",11,Muted));
  Split(main,1);Split(main,3);
  var center=new DockPanel{Background=Back};Grid.SetColumn(center,2);main.Children.Add(center);
  var titleBar=new DockPanel{Background=Panel,Height=38};var label=T("WORKBED   •   55 × 55 mm",13,TextInk,FontWeights.SemiBold);label.Margin=new Thickness(12,10,0,0);titleBar.Children.Add(label);DockPanel.SetDock(titleBar,Dock.Top);center.Children.Add(titleBar);
  var under=T("Mouse wheel: zoom  •  Right drag: pan  •  Drag a PNG/JPG/BMP here",11,Muted);under.HorizontalAlignment=HorizontalAlignment.Center;under.Margin=new Thickness(0,8,0,0);DockPanel.SetDock(under,Dock.Bottom);center.Children.Add(under);center.Children.Add(bed);
  var right=Side(main,4);Section(right,"03  JOB SETTINGS");AddCombo(right,"Laser module (reference only)",module,new[]{"1.6 W","0.5 W"},0);AddCombo(right,"Material label",material,new[]{"Custom","Card","Wood","Leather"},0);
  AddSlider(right,"Speed (mm/min, estimate)",speed,"0");AddSlider(right,"Power (%) — display only",power,"0");right.Children.Add(T("Settings are not sent to a machine. These are preview values, not recommended engraving settings.",11,Muted));
  Section(right,"04  PREVIEW");right.Children.Add(estimate);right.Children.Add(frame);right.Children.Add(run);right.Children.Add(stop);Section(right,"DEVICE");right.Children.Add(T("Offline / simulation only",15,Accent,FontWeights.SemiBold));right.Children.Add(T("Live movement, visible laser framing and SD jobs are deliberately unavailable in this alpha.",12,Muted));
  foreach(var slider in new[]{size,bright,contrast,gamma,threshold,speed,power})slider.ValueChanged+=(s,e)=>Refresh();foreach(var combo in new[]{photo,mode})combo.SelectionChanged+=(s,e)=>Refresh();sharp.Checked+=(s,e)=>Refresh();sharp.Unchecked+=(s,e)=>Refresh();hatch.Checked+=(s,e)=>Refresh();hatch.Unchecked+=(s,e)=>Refresh();
  frame.Click+=(s,e)=>{bed.ShowFrame=true;bed.InvalidateVisual();status.Text="SIMULATED FRAME  •  No laser commands generated";};run.Click+=(s,e)=>{bed.ShowFrame=true;bed.InvalidateVisual();status.Text="PREVIEW COMPLETE  •  No machine operation performed";};stop.Click+=(s,e)=>{bed.ShowFrame=false;bed.InvalidateVisual();status.Text="OFFLINE PREVIEW  •  No machine connected";};
  AllowDrop=true;DragOver+=(s,e)=>{e.Effects=e.Data.GetDataPresent(DataFormats.FileDrop)?DragDropEffects.Copy:DragDropEffects.None;e.Handled=true;};Drop+=(s,e)=>{var paths=e.Data.GetData(DataFormats.FileDrop) as string[];if(paths!=null&&paths.Length==1)Load(paths[0]);};PreviewKeyDown+=(s,e)=>{if((Keyboard.Modifiers&ModifierKeys.Control)!=0&&e.Key==Key.O){Import();e.Handled=true;}else if(e.Key==Key.Escape){bed.ShowFrame=false;bed.InvalidateVisual();status.Text="OFFLINE PREVIEW  •  No machine connected";}};
  ApplyTheme(LoadTheme(),false);ready=true;Demo();
 }
 static TextBlock T(string s,double fs,Brush fg,FontWeight? weight=null){return new TextBlock{Text=s,FontSize=fs,Foreground=fg,FontWeight=weight??FontWeights.Normal,TextWrapping=TextWrapping.Wrap,Margin=new Thickness(0,1,0,6)};}
 static Button Btn(string title,bool primary){return new Button{Content=title,Background=primary?Accent:Field,Foreground=primary?DarkInk:TextInk,MinHeight=34,Padding=new Thickness(12,6,12,6),Margin=new Thickness(3,3,3,3),FontWeight=FontWeights.SemiBold,BorderBrush=primary?Accent:BorderInk};}
 static Slider NewSlider(double min,double max,double val,double tick){return new Slider{Minimum=min,Maximum=max,Value=val,TickFrequency=tick,IsSnapToTickEnabled=true,Margin=new Thickness(0,0,0,8)};}
 static void StyleCheck(CheckBox c){c.Foreground=TextInk;c.Margin=new Thickness(0,4,0,9);}
 static MenuItem Item(string title,Action action){var i=new MenuItem{Header=title,Foreground=TextInk,Background=Panel};i.Click+=(s,e)=>action();return i;}
 static void Section(StackPanel p,string title){var t=T(title,11,Accent,FontWeights.SemiBold);t.Margin=new Thickness(0,12,0,9);p.Children.Add(t);}
 static StackPanel Side(Grid g,int col){var stack=new StackPanel{Margin=new Thickness(14,4,14,12)};var scroll=new ScrollViewer{Background=Panel,VerticalScrollBarVisibility=ScrollBarVisibility.Auto,Content=stack};Grid.SetColumn(scroll,col);g.Children.Add(scroll);return stack;}
 static void Split(Grid g,int col){var splitter=new GridSplitter{Width=6,HorizontalAlignment=HorizontalAlignment.Stretch,VerticalAlignment=VerticalAlignment.Stretch,Background=Back,ShowsPreview=true,ResizeDirection=GridResizeDirection.Columns,ResizeBehavior=GridResizeBehavior.PreviousAndNext};Grid.SetColumn(splitter,col);g.Children.Add(splitter);}
 static void AddCombo(StackPanel p,string title,ComboBox c,string[] items,int chosen){p.Children.Add(T(title,12,Muted));foreach(var v in items)c.Items.Add(v);c.SelectedIndex=chosen;c.Margin=new Thickness(0,0,0,10);c.Padding=new Thickness(7,5,7,5);p.Children.Add(c);}
 static void AddSlider(StackPanel p,string title,Slider s,string format){var row=new DockPanel();var value=T(s.Value.ToString(format),12,Accent,FontWeights.SemiBold);value.Margin=new Thickness(4,0,0,6);DockPanel.SetDock(value,Dock.Right);row.Children.Add(value);row.Children.Add(T(title,12,Muted));s.ValueChanged+=(a,e)=>value.Text=s.Value.ToString(format);p.Children.Add(row);p.Children.Add(s);}
 static Style ButtonStyle(){var style=new Style(typeof(Button));style.Setters.Add(new Setter(Control.CursorProperty,Cursors.Hand));return style;}
 static Style ComboStyle(){var style=new Style(typeof(ComboBox));style.Setters.Add(new Setter(Control.ForegroundProperty,Brushes.Black));style.Setters.Add(new Setter(Control.MinHeightProperty,30.0));return style;}
 void Import(){var d=new OpenFileDialog{Filter="Raster images (*.png;*.jpg;*.jpeg;*.bmp)|*.png;*.jpg;*.jpeg;*.bmp",CheckFileExists=true};if(d.ShowDialog(this)==true)Load(d.FileName);}
 void Load(string path){try{
  var info=new FileInfo(path);if(info.Length>24*1024*1024)throw new InvalidOperationException("Choose an image smaller than 24 MB.");string ext=info.Extension.ToLowerInvariant();if(ext!=".png"&&ext!=".jpg"&&ext!=".jpeg"&&ext!=".bmp")throw new InvalidOperationException("Choose PNG, JPEG or BMP.");
  using(var stream=File.OpenRead(path)){var decoder=BitmapDecoder.Create(stream,BitmapCreateOptions.DelayCreation,BitmapCacheOption.None);var first=decoder.Frames[0];if(first.PixelWidth<1||first.PixelHeight<1||(long)first.PixelWidth*first.PixelHeight>40000000)throw new InvalidOperationException("Image exceeds 40 megapixels. Resize it first.");stream.Position=0;var bitmap=new BitmapImage();bitmap.BeginInit();bitmap.CacheOption=BitmapCacheOption.OnLoad;bitmap.StreamSource=stream;if(first.PixelWidth>=first.PixelHeight)bitmap.DecodePixelWidth=Math.Min(1024,first.PixelWidth);else bitmap.DecodePixelHeight=Math.Min(1024,first.PixelHeight);bitmap.EndInit();bitmap.Freeze();source=bitmap;}
  sourceName.Text=info.Name;Refresh();
 }catch(Exception ex){MessageBox.Show(this,ex.Message,"Could not import image",MessageBoxButton.OK,MessageBoxImage.Warning);}}
 void Demo(){
  var visual=new DrawingVisual();using(var d=visual.RenderOpen()){d.DrawRectangle(Brushes.White,null,new Rect(0,0,480,320));var pen=new Pen(Brushes.Black,9);d.DrawEllipse(null,pen,new Point(240,123),100,73);d.DrawLine(pen,new Point(180,125),new Point(240,68));d.DrawLine(pen,new Point(240,68),new Point(300,125));d.DrawEllipse(Brushes.Black,null,new Point(240,138),27,27);d.DrawEllipse(Brushes.White,null,new Point(247,130),7,7);d.DrawGeometry(Brushes.Black,null,Geometry.Parse("M 130,195 L 165,175 L 195,195 L 240,172 L 285,195 L 315,175 L 350,195 L 350,207 L 130,207 Z"));var ft=new FormattedText("DRAGON ETCH",CultureInfo.InvariantCulture,FlowDirection.LeftToRight,new Typeface("Segoe UI Semibold"),33,Brushes.Black,VisualTreeHelper.GetDpi(this).PixelsPerDip);d.DrawText(ft,new Point((480-ft.Width)/2,233));for(int i=0;i<10;i++){byte b=(byte)(i*27);d.DrawRectangle(new SolidColorBrush(Color.FromRgb(b,b,b)),null,new Rect(90+30*i,282,26,12));}}
  var bmp=new RenderTargetBitmap(480,320,96,96,PixelFormats.Pbgra32);bmp.Render(visual);bmp.Freeze();source=bmp;sourceName.Text="Dragon Etch demonstration";Refresh();
 }
 void Refresh(){if(!ready||source==null)return;try{
  int[] dims=PhotoCore.Fit(source.PixelWidth,source.PixelHeight,(int)size.Value);int w=dims[0],h=dims[1];var scaled=new TransformedBitmap(source,new ScaleTransform((double)w/source.PixelWidth,(double)h/source.PixelHeight));var converted=new FormatConvertedBitmap(scaled,PixelFormats.Bgra32,null,0);w=converted.PixelWidth;h=converted.PixelHeight;var px=new byte[w*h*4];converted.CopyPixels(px,w*4,0);var darkness=new int[w*h];for(int i=0;i<darkness.Length;i++)darkness[i]=PhotoCore.Darkness(px[i*4+2],px[i*4+1],px[i*4],px[i*4+3]);
  var tones=PhotoCore.Process(darkness,w,photo.SelectedIndex,(int)bright.Value,(int)contrast.Value,(int)gamma.Value,sharp.IsChecked==true,(int)threshold.Value);var edges=PhotoCore.Contour(darkness,w,(int)threshold.Value);var outPx=new byte[w*h*4];int activeRows=0;for(int y=0;y<h;y++){bool active=false;for(int x=0;x<w;x++){int i=y*w+x;int v=mode.SelectedIndex==1?(edges[i]?255:0):tones[i];if(hatch.IsChecked==true&&mode.SelectedIndex!=1&&(x+y)%5!=0&&(x-y)%5!=0)v=0;if(mode.SelectedIndex==2&&edges[i])v=255;if(v>0)active=true;byte grey=(byte)(255-v);outPx[4*i]=grey;outPx[4*i+1]=grey;outPx[4*i+2]=grey;outPx[4*i+3]=255;}if(active)activeRows++;}
  var image=BitmapSource.Create(w,h,96,96,PixelFormats.Bgra32,null,outPx,w*4);image.Freeze();double scale=size.Value/Math.Max(w,h);double mmW=w*scale,mmH=h*scale;bed.Image=image;bed.ArtW=mmW;bed.ArtH=mmH;bed.ShowFrame=false;bed.InvalidateVisual();dimensions.Text=string.Format(CultureInfo.InvariantCulture,"{0:0.0} × {1:0.0} mm · {2} × {3} samples",mmW,mmH,w,h);bedStatus.Text="55 mm bed  |  2 mm preview margin  |  "+(PhotoCore.InBed((55-mmW)/2,(55-mmH)/2,mmW,mmH)?"Within preview bounds":"Check layout");
  if(mode.SelectedIndex==0&&hatch.IsChecked!=true){double mins=activeRows*mmW/speed.Value;estimate.Text=string.Format(CultureInfo.InvariantCulture,"Raster-only ideal scan: ~{0:0.0} min\nExcludes movement, acceleration and overhead.",mins);}else estimate.Text="Time estimate not implemented for outline or hatch previews.";
  status.Text="OFFLINE PREVIEW  •  No machine connected";
 }catch(Exception ex){status.Text="Preview failed: "+ex.Message;}}
}
internal class Bed:FrameworkElement {
 public BitmapSource Image;public double ArtW,ArtH;public bool ShowFrame;double zoom=1;Vector pan;Point start;bool dragging;
 static readonly Brush Surface=Studio.Back,GridInk=new SolidColorBrush(Color.FromRgb(210,215,218)),Accent=new SolidColorBrush(Color.FromRgb(20,165,112));
 readonly SolidColorBrush Ink=new SolidColorBrush(Color.FromRgb(83,104,110));
 public void SetTheme(bool dark){Ink.Color=dark?Color.FromRgb(163,179,194):Color.FromRgb(83,104,110);}
 public Bed(){Focusable=true;MouseWheel+=(s,e)=>{zoom=Math.Max(.65,Math.Min(4,zoom*(e.Delta>0?1.15:1/1.15)));InvalidateVisual();};MouseRightButtonDown+=(s,e)=>{start=e.GetPosition(this);dragging=true;CaptureMouse();e.Handled=true;};MouseRightButtonUp+=(s,e)=>{dragging=false;ReleaseMouseCapture();e.Handled=true;};MouseMove+=(s,e)=>{if(!dragging)return;Point now=e.GetPosition(this);pan+=now-start;start=now;InvalidateVisual();};RenderOptions.SetBitmapScalingMode(this,BitmapScalingMode.NearestNeighbor);}
 public void Fit(){zoom=1;pan=new Vector();InvalidateVisual();}
 protected override void OnRender(DrawingContext d){
  base.OnRender(d);d.DrawRectangle(Surface,null,new Rect(0,0,ActualWidth,ActualHeight));if(ActualWidth<90||ActualHeight<90)return;
  double step=Math.Min((ActualWidth-92)/55,(ActualHeight-84)/55)*zoom;double x0=(ActualWidth-55*step)/2+pan.X,y0=(ActualHeight-55*step)/2+pan.Y;
  d.PushClip(new RectangleGeometry(new Rect(0,0,ActualWidth,ActualHeight)));
  var area=new Rect(x0,y0,55*step,55*step);d.DrawRectangle(Brushes.White,new Pen(Ink,1),area);var gp=new Pen(GridInk,.65);var ruler=new Pen(Ink,1);
  for(int i=0;i<=55;i+=5){double x=x0+i*step,y=y0+i*step;d.DrawLine(gp,new Point(x,y0),new Point(x,y0+55*step));d.DrawLine(gp,new Point(x0,y),new Point(x0+55*step,y));if(i%10==0||i==55){var a=new FormattedText(i.ToString(),CultureInfo.InvariantCulture,FlowDirection.LeftToRight,new Typeface("Segoe UI"),10,Ink,VisualTreeHelper.GetDpi(this).PixelsPerDip);var b=new FormattedText((55-i).ToString(),CultureInfo.InvariantCulture,FlowDirection.LeftToRight,new Typeface("Segoe UI"),10,Ink,VisualTreeHelper.GetDpi(this).PixelsPerDip);d.DrawText(a,new Point(x-a.Width/2,y0+55*step+6));d.DrawText(b,new Point(x0-10-b.Width,y-b.Height/2));}}
  if(Image!=null){var rect=new Rect(x0+(55-ArtW)*step/2,y0+(55-ArtH)*step/2,ArtW*step,ArtH*step);d.DrawImage(Image,rect);d.DrawRectangle(null,new Pen(Accent,ShowFrame?2.4:1.2){DashStyle=DashStyles.Dash},rect);}
  d.Pop();
 }
}
}
