package life.draftmode.widgets;
import android.app.*;
import android.appwidget.*;
import android.os.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.*;
import android.view.*;
import android.net.Uri;

public class Setup extends Activity {
 static final String[] MODES={"Family Today","Family Week","What matters","Quick Launch"};
 static final int MINT=0xff2ee6c6, MID=0xff0f1720;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("widgets",0);}
 static boolean valid(String s){try{Uri u=Uri.parse(s);return "https".equals(u.getScheme())&&u.getHost()!=null&&u.getUserInfo()==null&&!s.contains("\n")&&!s.contains("\r");}catch(Exception e){return false;}}
 LinearLayout l; int id; boolean home;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 @Override public void onCreate(Bundle b){super.onCreate(b);id=getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);home=id<0;setResult(RESULT_CANCELED);if(home)dashboard();else editor();}
 @Override public void onResume(){super.onResume();if(home&&showingDashboard)dashboard();}
 boolean showingDashboard;
 void page(String heading){l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(36),dp(20),dp(36));l.setBackgroundColor(MID);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.addView(l);setContentView(sc);text("LIGHTTOOLS · V005",13,MINT);text(heading,30,Color.WHITE);}
 TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(8),0,dp(8));l.addView(t);return t;}
 Button button(String title,boolean primary,Runnable click){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(16);b.setMinHeight(dp(52));b.setTextColor(primary?MID:Color.WHITE);b.setBackgroundTintList(ColorStateList.valueOf(primary?MINT:0xff34424c));l.addView(b);b.setOnClickListener(v->click.run());return b;}
 void dashboard(){showingDashboard=true;page("Your widgets");button("+ Add a LightTool",true,()->{id=-1;editor();});button("Try with LightToolBox (public)",false,()->{id=-1;editor();desk.setText("https://lighttools-box.netlify.app/");name.setText("LightToolBox");});text("Installed widgets",18,MINT);int[] ids=AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this,Widgets.class));if(ids.length==0)text("No widgets yet. Add a LightTool above. You can also add LightTools Widgets from your Android home-screen widget picker.",16,Color.LTGRAY);
 for(int wid:ids){String d=prefs(this).getString(wid+"desk","");String label=prefs(this).getString(wid+"name","");if(label.isEmpty())label=valid(d)?Uri.parse(d).getHost():"Unconfigured widget";text(label,20,Color.WHITE);if(valid(d))button("Open Desk",false,()->open(d));button("Edit widget",false,()->{id=wid;editor();});}
 text("To remove a widget, long-press it on your Android home screen.",14,Color.LTGRAY);}
 EditText name,desk,feed,token; RadioGroup mode; CheckBox reveal; TextView feedback;
 void editor(){showingDashboard=false;page(id<0?"Add a LightTool":"Edit widget");if(home)button("Back to widgets",false,()->dashboard());text("Desk name",15,Color.WHITE);name=field("e.g. Family Box",prefs(this).getString(id+"name",""));text("Private Desk link",15,Color.WHITE);desk=field("https://…",prefs(this).getString(id+"desk",""));desk.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);button("Paste Desk link",false,()->{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm.hasPrimaryClip()){CharSequence v=cm.getPrimaryClip().getItemAt(0).coerceToText(this);if(v!=null)desk.setText(v.toString().trim());}else feedback.setText("Clipboard is empty.");});button("Test open Desk",false,()->{String d=desk.getText().toString().trim();if(valid(d))open(d);else desk.setError("Paste a complete HTTPS Desk link");});
 feedback=text("",15,MINT);
 button(id<0?"Add to home screen":"Save widget",true,()->save());
 text("Widget type",16,Color.WHITE);mode=new RadioGroup(this);mode.setOrientation(1);int selected=prefs(this).getInt(id+"mode",3);for(int n:new int[]{3,0,1,2}){RadioButton b=new RadioButton(this);b.setId(100+n);b.setText(MODES[n]);b.setTextColor(Color.WHITE);b.setMinHeight(dp(48));mode.addView(b);}mode.check(100+Math.max(0,Math.min(3,selected)));l.addView(mode);
 text("Optional live feed · for later",15,Color.LTGRAY);feed=field("HTTPS widget feed",prefs(this).getString(id+"feed",""));token=field("Read token",prefs(this).getString(id+"token",""));token.setInputType(129);reveal=new CheckBox(this);reveal.setText("Show private event / task text");reveal.setTextColor(Color.WHITE);reveal.setChecked(prefs(this).getBoolean(id+"reveal",false));l.addView(reveal);text("Quick Launch already works with ordinary Desk links. Other widget types require a compatible live feed.",14,Color.LTGRAY);}
 EditText field(String hint,String value){EditText e=new EditText(this);e.setHint(hint);e.setHintTextColor(0xffb4c0c8);e.setTextColor(Color.WHITE);e.setTextSize(16);e.setMinHeight(dp(48));e.setSingleLine(true);e.setText(value);l.addView(e);return e;}
 void open(String d){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(d)));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_LONG).show();}}
 void save(){String d=desk.getText().toString().trim(),f=feed.getText().toString().trim(),n=name.getText().toString().trim();if(!valid(d)){desk.setError("Paste a complete HTTPS Desk link");feedback.setText("A Desk link is required.");return;}if(!f.isEmpty()&&!valid(f)){feed.setError("Use a complete HTTPS feed link");feedback.setText("Check the optional feed link.");return;}if(n.isEmpty())n=Uri.parse(d).getHost();int m=mode.getCheckedRadioButtonId()-100;String t=token.getText().toString().trim();boolean r=reveal.isChecked();
 if(id>=0){store(this,id,n,d,f,t,r,m);Widgets.refresh(this,id);setResult(RESULT_OK,new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));if(home){dashboard();}else finish();return;}
 AppWidgetManager manager=AppWidgetManager.getInstance(this);if(!manager.isRequestPinAppWidgetSupported()){feedback.setText("This launcher does not support adding widgets from apps. Long-press your home screen, select Widgets, then LightTools Widgets.");return;}
 String nonce=java.util.UUID.randomUUID().toString();
 // Keep credentials in private app storage, not in the launcher callback.
 prefs(this).edit().putString("pin."+nonce+".name",n).putString("pin."+nonce+".desk",d).putString("pin."+nonce+".feed",f).putString("pin."+nonce+".token",t).putInt("pin."+nonce+".mode",m).putBoolean("pin."+nonce+".reveal",r).apply();
 Intent cb=new Intent(this,Widgets.class).setAction(Widgets.PINNED).setData(Uri.parse("lightwidgets://pin/"+nonce));PendingIntent pi=PendingIntent.getBroadcast(this,0,cb,PendingIntent.FLAG_ONE_SHOT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));try{if(manager.requestPinAppWidget(new ComponentName(this,Widgets.class),null,pi)){feedback.setText("Confirm the Android Add widget prompt. Then return to your home screen.");}else{pi.cancel();feedback.setText("Launcher declined the request. Use the home-screen widget picker.");}}catch(Exception e){pi.cancel();feedback.setText("Unable to pin from this launcher. Use the home-screen widget picker.");}}
 static void store(Context c,int id,String n,String d,String f,String t,boolean r,int m){prefs(c).edit().putString(id+"name",n).putString(id+"desk",d).putString(id+"feed",f).putString(id+"token",t).putBoolean(id+"reveal",r).putInt(id+"mode",m).apply();}
}
