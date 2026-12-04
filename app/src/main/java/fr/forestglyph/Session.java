package fr.forestglyph;
import android.content.*;
import android.os.SystemClock;
final class Session {
    static final String PREF="forest_session";
    static final int IDLE=0, ACTIVE=1, SUCCESS=2, FAILED=3, UNKNOWN=4, ENDED=5;
    static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREF,0);}
    static long now(){return SystemClock.elapsedRealtime();}
    static int state(Context c){SharedPreferences p=prefs(c);int s=p.getInt("state",IDLE);if(s==ACTIVE&&(now()<p.getLong("start",0)||now()>=p.getLong("end",0)))return now()<p.getLong("start",0)?UNKNOWN:ENDED;return s;}
    static long remaining(Context c){return Math.max(0,prefs(c).getLong("end",0)-now());}
    static float progress(Context c){SharedPreferences p=prefs(c);long duration=p.getLong("duration",0);return duration<=0?0:Math.max(0,Math.min(1,1-remaining(c)/(float)duration));}
    static long rewardStart(Context c){SharedPreferences p=prefs(c);int s=state(c);if(s!=SUCCESS&&s!=ENDED)return 0;long stamp=p.getLong("reward_start",0);return stamp>0?stamp:p.getLong("end",0);}
    static boolean rewardVisible(Context c){return RewardWindow.visible(now(),rewardStart(c));}
    static void active(Context c,String key,long end,long inferredDuration,String source){SharedPreferences p=prefs(c);long n=now();boolean same=p.getInt("state",IDLE)==ACTIVE&&key.equals(p.getString("key",""))&&n>=p.getLong("start",0)&&Math.abs(end-p.getLong("end",0))<90000&&n<p.getLong("end",0)+2000;long duration=same?Math.max(p.getLong("duration",0),end-n):Math.max(inferredDuration,end-n);p.edit().putInt("state",ACTIVE).putString("key",key).putLong("start",same?p.getLong("start",n):n).putLong("end",end).putLong("duration",duration).putLong("reward_start",0).putString("source",source).apply();}
    static void status(Context c,int s,String source){status(c,s,source,now());}
    static void status(Context c,int s,String source,long eventTime){SharedPreferences p=prefs(c);int old=p.getInt("state",IDLE);long start=p.getLong("reward_start",0);if(s==SUCCESS||s==ENDED){if(start<=0){long end=p.getLong("end",0);start=(old==ACTIVE||old==ENDED)&&end>0&&end<=now()?end:eventTime;} }else start=0;p.edit().putInt("state",s).putLong("reward_start",start).putString("source",source).apply();}
    static String description(Context c){switch(state(c)){case ACTIVE:return "Session détectée · "+Math.round(progress(c)*100)+" %";case SUCCESS:return "Réussite signalée par Forest";case FAILED:return "Abandon signalé par Forest";case ENDED:return "Temps écoulé · résultat non confirmé";case UNKNOWN:return "Session non lisible ou interrompue";default:return "En attente de Forest";}}
}
