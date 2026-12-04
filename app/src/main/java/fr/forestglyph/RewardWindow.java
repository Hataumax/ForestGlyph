package fr.forestglyph;
final class RewardWindow {
    static final long LENGTH=60000L;
    static boolean visible(long now,long start) {return start>0 && now>=start && now-start<LENGTH;}
    static int frame(long now,long start){return (int)((Math.max(0,now-start)/125)%16);}
}
