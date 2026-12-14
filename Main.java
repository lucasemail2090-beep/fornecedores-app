package br.app.coladinho;
import android.app.*;
import android.os.*;
import android.webkit.*;
import android.view.*;
import org.json.*;

public class Main extends Activity {
 WebView web;
 public void onCreate(Bundle b){
  super.onCreate(b);
  web=new WebView(this);
  web.setBackgroundColor(0xfffffbf3);
  getWindow().getDecorView().setSystemUiVisibility(8208);
  getWindow().setStatusBarColor(0xfffffbf3);
  getWindow().setNavigationBarColor(0xfffffbf3);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(web);
  if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{
   android.graphics.Insets p=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
   v.setPadding(p.left,p.top,p.right,p.bottom);return WindowInsets.CONSUMED;});
  setContentView(root);
  web.getSettings().setJavaScriptEnabled(true);
  web.getSettings().setAllowFileAccess(false);
  web.getSettings().setAllowContentAccess(false);
  web.setWebChromeClient(new WebChromeClient());
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest r){return true;}
  });
  web.addJavascriptInterface(new Storage(),"Phone");
  web.loadUrl("file:///android_asset/index.html");
 }
 public void onBackPressed(){web.evaluateJavascript("back()",s->{if(!"true".equals(s))moveTaskToBack(true);});}
 public class Storage {
  @JavascriptInterface public String read(){return getSharedPreferences("notes",0).getString("data","");}
  @JavascriptInterface public boolean save(String data){
   try{
    JSONArray old=new JSONArray(read().isEmpty()?"[]":read()), next=new JSONArray(data);
    if(!getSharedPreferences("notes",0).edit().putString("data",data).commit())return false;
    Reminder.sync(Main.this,old,true);Reminder.sync(Main.this,next,false);return true;
   }catch(Exception e){return false;}
  }
  @JavascriptInterface public void alerts(){
   if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
    runOnUiThread(()->requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1));
  }
 }
 public void onRequestPermissionsResult(int id,String[] p,int[] g){
  if(g.length==0||g[0]!=0)android.widget.Toast.makeText(this,"Ative as notificações nas configurações para receber avisos.",1).show();
 }
}
