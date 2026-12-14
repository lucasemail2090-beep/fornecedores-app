package br.app.coladinho;
import android.app.*;
import android.content.*;
import org.json.*;
public class Reminder extends BroadcastReceiver {
 static void sync(Context c,JSONArray a,boolean clear)throws Exception{
  AlarmManager m=c.getSystemService(AlarmManager.class);
  for(int i=0;i<a.length();i++){
   JSONObject n=a.getJSONObject(i);long t=n.optLong("due");
   if(n.optBoolean("example")||t==0||n.optBoolean("done"))continue;
   int id=n.getString("id").hashCode();
   Intent it=new Intent(c,Reminder.class).putExtra("id",id).putExtra("title",n.getString("title")).putExtra("body",n.optString("body"));
   PendingIntent p=PendingIntent.getBroadcast(c,id,it,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   if(clear)m.cancel(p);
   else if(t>System.currentTimeMillis())m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t,p);
  }
 }
 public void onReceive(Context c,Intent i){
  if(i.getAction()!=null){
   try{sync(c,new JSONArray(c.getSharedPreferences("notes",0).getString("data","[]")),false);}catch(Exception ignored){}
   return;
  }
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("avisos","Lembretes",4));
  PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
  nm.notify(i.getIntExtra("id",0),new Notification.Builder(c,"avisos").setSmallIcon(R.drawable.bell).setContentTitle(i.getStringExtra("title")).setContentText(i.getStringExtra("body")).setContentIntent(open).setAutoCancel(true).build());
 }
}
