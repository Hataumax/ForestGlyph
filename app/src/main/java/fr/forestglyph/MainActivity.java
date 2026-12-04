package fr.forestglyph;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public final class MainActivity extends Activity {
    private final Handler h=new Handler(Looper.getMainLooper());
    private TextView status, details; private Preview preview; private SeekBar stages; private Switch demo;
    private final Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,125);}};
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private TextView label(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);return v;}
    private void button(LinearLayout root,String text,Runnable action){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setOnClickListener(v->action.run());root.addView(b,new LinearLayout.LayoutParams(-1,-2));}
    private void launch(Intent i){try{startActivity(i);}catch(Exception e){Toast.makeText(this,"Écran indisponible. Passe par les paramètres système.",Toast.LENGTH_LONG).show();}}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.BLACK);getWindow().setNavigationBarColor(Color.BLACK);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(Color.BLACK);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(24),dp(28),dp(24),dp(30));scroll.addView(root);setContentView(scroll);
        root.addView(label("FOREST / GLYPH",29,Color.WHITE));root.addView(label("02 — BONSAÏ + COIN · PHONE (3)",13,0xffaaaaaa));
        preview=new Preview();root.addView(preview,new LinearLayout.LayoutParams(-1,dp(250)));
        status=label("",18,Color.WHITE);root.addView(status);details=label("",13,0xffaaaaaa);root.addView(details);
        demo=new Switch(this);demo.setText("Aperçu des 6 étapes + pièce");demo.setChecked(true);root.addView(demo);
        stages=new SeekBar(this);stages.setMax(6);stages.setProgress(5);root.addView(stages);stages.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int i,boolean u){refresh();}});
        demo.setOnCheckedChangeListener((v,x)->{stages.setEnabled(x);refresh();});
        Switch idle=new Switch(this);idle.setText("Animation du feuillage (+20 %)");idle.setChecked(Session.prefs(this).getBoolean("idle_animation",true));idle.setOnCheckedChangeListener((v,x)->{Session.prefs(this).edit().putBoolean("idle_animation",x).apply();refresh();});root.addView(idle);
        button(root,"1 / Autoriser les notifications",()->launch(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        button(root,"2 / Activer le Glyph Toy",()->{Intent i=new Intent();i.setComponent(new ComponentName("com.nothing.thirdparty","com.nothing.thirdparty.matrix.toys.manager.ToysManagerActivity"));launch(i);});
        button(root,"3 / Ouvrir Forest",()->{Intent i=getPackageManager().getLaunchIntentForPackage(ForestListener.FOREST);if(i!=null)launch(i);else Toast.makeText(this,"Forest officiel introuvable",Toast.LENGTH_SHORT).show();});
        TextView foot=label("Dans Réglages > Glyph Interface > Flip to Glyph > Always-on Glyph Toy, sélectionne Forest Glyph. Active les notifications de Forest puis lance une session. Pièce animée 60 s au maximum après la fin; le résultat Forest peut rester non confirmé. Ensuite retour à l’heure. Appui long sur le bouton Glyph : temps restant pendant 8 s. Le mode aperçu n’affecte jamais le vrai Glyph. Aucune connexion réseau ni compte supplémentaire. Seules les notifications Forest sont traitées.",13,0xff999999);foot.setPadding(0,dp(12),0,0);root.addView(foot);
    }
    private void refresh(){if(preview==null||demo==null||stages==null)return;NotificationManager nm=getSystemService(NotificationManager.class);boolean access=nm.isNotificationListenerAccessGranted(new ComponentName(this,ForestListener.class));int s=access?Session.state(this):Session.UNKNOWN;status.setText(access?Session.description(this):"Accès aux notifications requis");details.setText(access?Session.prefs(this).getString("source","En attente d’une notification") : "Autorise Forest Glyph dans les réglages Android.");int phase=Session.prefs(this).getBoolean("idle_animation",true)?(int)(Session.now()/800%4):0;
        if(demo.isChecked())preview.pixels=stages.getProgress()==6?Bonsai.coin((int)(Session.now()/125%16)):Bonsai.tree(stages.getProgress(),phase);else if(access&&Session.rewardVisible(this))preview.pixels=Bonsai.coin(RewardWindow.frame(Session.now(),Session.rewardStart(this)));else if(s==Session.ACTIVE)preview.pixels=Bonsai.tree(Math.min(4,(int)(Session.progress(this)*5)),phase);else if(s==Session.SUCCESS||s==Session.ENDED||s==Session.IDLE){java.util.Calendar c=java.util.Calendar.getInstance();preview.pixels=Bonsai.clock(c.get(java.util.Calendar.HOUR_OF_DAY),c.get(java.util.Calendar.MINUTE));}else if(s==Session.FAILED)preview.pixels=Bonsai.withered();else preview.pixels=Bonsai.unknown();preview.invalidate();}
    @Override protected void onResume(){super.onResume();h.removeCallbacks(tick);h.post(tick);}@Override protected void onPause(){h.removeCallbacks(tick);super.onPause();}
    private final class Preview extends View {int[] pixels=Bonsai.tree(5);Paint p=new Paint(3);Preview(){super(MainActivity.this);}protected void onDraw(Canvas c){float d=Math.min(getWidth(),getHeight())*.94f, step=d/25, left=(getWidth()-d)/2, top=(getHeight()-d)/2;p.setColor(0xff141414);c.drawCircle(getWidth()/2f,getHeight()/2f,d/2,p);for(int y=0;y<25;y++)for(int x=0;x<25;x++){if((x-12)*(x-12)+(y-12)*(y-12)>144)continue;int b=pixels[y*25+x];b=b==0?30:Math.max(30,b);p.setColor(Color.rgb(b,b,b));c.drawCircle(left+(x+.5f)*step,top+(y+.5f)*step,step*.32f,p);}}}
}
