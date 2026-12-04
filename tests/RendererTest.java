package fr.forestglyph;
public class RendererTest {
 public static void main(String[] args) {
  for(int s=0;s<6;s++) {int[] base=Bonsai.tree(s,0);if(base.length!=625)throw new AssertionError();int diff=0;for(int f=0;f<4;f++){int[] next=Bonsai.tree(s,f);for(int i=0;i<625;i++){if(next[i]<0||next[i]>255)throw new AssertionError();if(next[i]!=base[i])diff++;if(next[i]>0&&(i%25-12)*(i%25-12)+(i/25-12)*(i/25-12)>144)throw new AssertionError();}}if(diff==0)throw new AssertionError("no idle "+s);System.out.println("Stage "+s+" OK");}
  if(TimerParser.remaining("24:59")!=1499000||TimerParser.remaining("1:02:03")!=3723000||TimerParser.remaining("23 min 15 s")!=1395000||TimerParser.remaining("Forêt")!=-1)throw new AssertionError("parser");
  if(!TimerParser.failed("Arbre mort")||!TimerParser.success("Successfully planted")||TimerParser.success("Time is up"))throw new AssertionError("outcome");
  for(int i=0;i<16;i++){int[] coin=Bonsai.coin(i);if(coin.length!=625)throw new AssertionError("coin");for(int v:coin)if(v<0||v>255)throw new AssertionError("brightness");}
  if(java.util.Arrays.equals(Bonsai.coin(0),Bonsai.coin(4)))throw new AssertionError("coin rotation");
  if(!RewardWindow.visible(1000,1000)||!RewardWindow.visible(60999,1000)||RewardWindow.visible(61000,1000)||RewardWindow.visible(999,1000))throw new AssertionError("60-second window");
  System.out.println("Coin and deadline OK");
  System.out.println("Timer parsing OK");
 }
}
