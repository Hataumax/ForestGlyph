package fr.forestglyph;
import android.app.Service;
import android.content.*;
import android.os.*;
import android.util.Log;
import java.util.Calendar;
import com.nothing.ketchum.Glyph;
import com.nothing.ketchum.GlyphToy;
import com.nothing.ketchum.GlyphMatrixManager;

public final class BonsaiToy extends Service {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private GlyphMatrixManager manager;private boolean ready=false,timer=false,aod=false;private int last=-999;private long showUntil=0;
    private final Runnable tick=new Runnable(){public void run(){if(!ready)return;render(false);long delay=Session.rewardVisible(BonsaiToy.this)?125:Session.state(BonsaiToy.this)==Session.ACTIVE?800:1000;handler.postDelayed(this,delay);}};
    private void restart(){handler.removeCallbacks(tick);if(ready)handler.post(tick);}
    private final Messenger messenger=new Messenger(new Handler(Looper.getMainLooper()){@Override public void handleMessage(Message m){if(m.what!=GlyphToy.MSG_GLYPH_TOY)return;String ev=m.getData().getString(GlyphToy.MSG_GLYPH_TOY_DATA);if(GlyphToy.EVENT_CHANGE.equals(ev)){timer=!timer;showUntil=Session.now()+8000;render(true);restart();}else if(GlyphToy.EVENT_AOD.equals(ev)){timer=false;aod=true;render(true);restart();}}});
    @Override public IBinder onBind(Intent intent){aod=false;manager=GlyphMatrixManager.getInstance(getApplicationContext());manager.init(new GlyphMatrixManager.Callback(){@Override public void onServiceConnected(ComponentName c){if(manager==null)return;try{manager.register(Glyph.DEVICE_23112);ready=true;restart();}catch(Exception ex){Log.e("ForestGlyph","Register",ex);}}@Override public void onServiceDisconnected(ComponentName c){ready=false;handler.removeCallbacks(tick);}});return messenger.getBinder();}
    private void render(boolean force){if(!ready||manager==null)return;boolean access=getSystemService(android.app.NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,ForestListener.class));int state=access?Session.state(this):Session.UNKNOWN;if(Session.now()>=showUntil)timer=false;long remaining=Session.remaining(this);int stage=Math.min(4,(int)(Session.progress(this)*5));int phase=(int)((Session.now()/800)%4);if(!Session.prefs(this).getBoolean("idle_animation",true))phase=0;
        int token;int[] pixels;
        if(access&&Session.rewardVisible(this)){int f=RewardWindow.frame(Session.now(),Session.rewardStart(this));token=5000000+f;pixels=Bonsai.coin(f);}
        else if(state==Session.ACTIVE){token=1000000+(timer?10000+(int)(remaining/1000):stage*4+phase);pixels=timer?Bonsai.time(remaining):Bonsai.tree(stage,phase);}
        else if(state==Session.UNKNOWN){token=4000000;pixels=Bonsai.unknown();}
        else if(state==Session.FAILED&&!aod){token=3000000;pixels=Bonsai.withered();}
        else{Calendar cal=Calendar.getInstance();int hour=cal.get(Calendar.HOUR_OF_DAY),minute=cal.get(Calendar.MINUTE);token=6000000+hour*60+minute;pixels=Bonsai.clock(hour,minute);}
        if(!force&&token==last)return;
        try{int[] colors=new int[625];for(int i=0;i<625;i++)colors[i]=pixels[i]*4095/255;manager.setMatrixFrame(colors);last=token;}catch(Exception ex){Log.e("ForestGlyph","Render",ex);}}
    private void stop(){ready=false;handler.removeCallbacksAndMessages(null);if(manager!=null){try{manager.turnOff();}catch(Exception ignored){}try{manager.unInit();}catch(Exception ignored){}manager=null;}last=-999;timer=false;aod=false;}
    @Override public boolean onUnbind(Intent i){stop();return false;}@Override public void onDestroy(){stop();super.onDestroy();}
}
