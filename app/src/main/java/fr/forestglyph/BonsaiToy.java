package fr.forestglyph;
import android.app.Service;
import android.content.*;
import android.os.*;
import android.util.Log;
import com.nothing.ketchum.Glyph;
import com.nothing.ketchum.GlyphToy;
import com.nothing.ketchum.GlyphMatrixManager;

public final class BonsaiToy extends Service {
    private final Handler handler=new Handler(Looper.getMainLooper());
    private GlyphMatrixManager manager;private boolean ready=false, timer=false, aod=false;private int last=-999;private long showUntil=0;
    private final Runnable tick=new Runnable(){public void run(){if(!ready||aod)return;render(false);handler.postDelayed(this,1000);}};
    private final Messenger messenger=new Messenger(new Handler(Looper.getMainLooper()){@Override public void handleMessage(Message m){if(m.what!=GlyphToy.MSG_GLYPH_TOY)return;String ev=m.getData().getString(GlyphToy.MSG_GLYPH_TOY_DATA);if(GlyphToy.EVENT_CHANGE.equals(ev)){timer=!timer;showUntil=Session.now()+8000;render(true);}else if(GlyphToy.EVENT_AOD.equals(ev)){timer=false;aod=true;handler.removeCallbacks(tick);render(true);}}});
    @Override public IBinder onBind(Intent intent){aod=false;manager=GlyphMatrixManager.getInstance(getApplicationContext());manager.init(new GlyphMatrixManager.Callback(){@Override public void onServiceConnected(ComponentName c){if(manager==null)return;try{manager.register(Glyph.DEVICE_23112);ready=true;handler.removeCallbacks(tick);if(aod)render(true);else handler.post(tick);}catch(Exception ex){Log.e("ForestGlyph","Register",ex);}}@Override public void onServiceDisconnected(ComponentName c){ready=false;handler.removeCallbacks(tick);}});return messenger.getBinder();}
    private void render(boolean force){if(!ready||manager==null)return;int state=getSystemService(android.app.NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(this,ForestListener.class))?Session.state(this):Session.UNKNOWN;if(Session.now()>showUntil)timer=false;long remaining=Session.remaining(this);int stage=Math.min(4,(int)(Session.progress(this)*5));int phase=aod?0:(int)((Session.now()/1000)%4);if(!Session.prefs(this).getBoolean("idle_animation",true))phase=0;int token=state*100000+(timer&&state==Session.ACTIVE?10000+(int)(remaining/1000):stage*4+((state==Session.ACTIVE||state==Session.SUCCESS)?phase:0));if(!force&&token==last)return;int[] pixels;if(state==Session.ACTIVE)pixels=timer?Bonsai.time(remaining):Bonsai.tree(stage,phase);else if(state==Session.SUCCESS)pixels=Bonsai.tree(5,phase);else if(state==Session.FAILED)pixels=Bonsai.withered();else if(state==Session.UNKNOWN||state==Session.ENDED)pixels=Bonsai.unknown();else pixels=Bonsai.tree(0);
        try{int[] colors=new int[625];for(int i=0;i<625;i++)colors[i]=pixels[i]*4095/255;manager.setMatrixFrame(colors);last=token;}catch(Exception ex){Log.e("ForestGlyph","Render",ex);}}
    private void stop(){ready=false;handler.removeCallbacksAndMessages(null);if(manager!=null){try{manager.turnOff();}catch(Exception ignored){}try{manager.unInit();}catch(Exception ignored){}manager=null;}last=-999;timer=false;aod=false;}
    @Override public boolean onUnbind(Intent i){stop();return false;}@Override public void onDestroy(){stop();super.onDestroy();}
}
