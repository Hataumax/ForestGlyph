package fr.forestglyph;
import android.app.Notification;
import android.os.*;
import android.service.notification.*;
import android.content.*;

public final class ForestListener extends NotificationListenerService {
    static final String FOREST="cc.forestapp";
    private final Handler h=new Handler(Looper.getMainLooper());
    @Override public void onListenerConnected(){super.onListenerConnected();scan();}
    private void scan(){try{StatusBarNotification[] all=getActiveNotifications();if(all!=null)for(StatusBarNotification s:all)if(FOREST.equals(s.getPackageName()))read(s);}catch(RuntimeException ignored){}}
    @Override public void onNotificationPosted(StatusBarNotification s){if(s!=null&&FOREST.equals(s.getPackageName()))read(s);}
    private void read(StatusBarNotification s){Notification n=s.getNotification();Bundle e=n.extras;if(e==null)return;StringBuilder t=new StringBuilder();for(String k:new String[]{Notification.EXTRA_TITLE,Notification.EXTRA_TEXT,Notification.EXTRA_BIG_TEXT,Notification.EXTRA_SUB_TEXT,Notification.EXTRA_INFO_TEXT}){CharSequence v=e.getCharSequence(k);if(v!=null)t.append(v).append('\n');}String text=t.toString();
        if(TimerParser.failed(text)){Session.status(this,Session.FAILED,"Notification d’abandon");return;}if(TimerParser.success(text)){Session.status(this,Session.SUCCESS,"Notification de réussite",Math.max(1,Session.now()-Math.max(0,System.currentTimeMillis()-s.getPostTime())));return;}
        boolean ongoing=(n.flags&Notification.FLAG_ONGOING_EVENT)!=0;boolean count=e.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN,false);boolean chrono=e.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER,false);long remain=-1;String source="";
        if(count&&chrono&&n.when>System.currentTimeMillis()){remain=n.when-System.currentTimeMillis();source="Chronomètre Android";}
        else if(ongoing||count){remain=TimerParser.remaining(text);source="Texte de notification";}
        if(remain>0&&remain<=24*3600000L){long full=remain;int max=e.getInt(Notification.EXTRA_PROGRESS_MAX,0), progress=e.getInt(Notification.EXTRA_PROGRESS,0);if(max>0&&progress>=0&&progress<max&&!e.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE,false))full=Math.min(24*3600000L,Math.round(remain/(1-progress/(double)max)));Session.active(this,s.getKey(),Session.now()+remain,full,source);}
        else if(ongoing&&Session.state(this)!=Session.ACTIVE)Session.status(this,Session.UNKNOWN,"Notification Forest sans compte à rebours lisible");
    }
    @Override public void onNotificationRemoved(StatusBarNotification s){if(s==null||!FOREST.equals(s.getPackageName())||!s.getKey().equals(Session.prefs(this).getString("key","")))return;h.postDelayed(()->{try{StatusBarNotification[] all=getActiveNotifications();if(all!=null)for(StatusBarNotification a:all)if(FOREST.equals(a.getPackageName())&&a.getKey().equals(s.getKey()))return;}catch(RuntimeException ignored){}if(s.getKey().equals(Session.prefs(this).getString("key",""))&&Session.prefs(this).getInt("state",0)==Session.ACTIVE)Session.status(this,Session.remaining(this)<=2000?Session.ENDED:Session.UNKNOWN,"Notification disparue : résultat non confirmé");},1500);}
    @Override public void onListenerDisconnected(){if(Session.state(this)==Session.ACTIVE)Session.status(this,Session.UNKNOWN,"Accès notifications déconnecté");super.onListenerDisconnected();}
    @Override public void onDestroy(){h.removeCallbacksAndMessages(null);super.onDestroy();}
}
