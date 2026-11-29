package life.draftmode.widgets;
import android.app.Activity;import android.os.Bundle;import android.content.Intent;import android.net.Uri;
public class OpenDesk extends Activity {public void onCreate(Bundle b){super.onCreate(b);int id=getIntent().getIntExtra("id",-1);String d=Setup.prefs(this).getString(id+"desk","");if(Setup.valid(d)){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(d)));}catch(Exception ignored){}}else{startActivity(new Intent(this,Setup.class).putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,id));}finish();}}
