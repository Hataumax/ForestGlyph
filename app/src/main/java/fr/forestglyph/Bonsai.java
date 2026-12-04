package fr.forestglyph;
public final class Bonsai {
    public static final int N=25;
    private static void p(int[] a,int x,int y,int v){if(x>=0&&x<N&&y>=0&&y<N&&(x-12)*(x-12)+(y-12)*(y-12)<=144)a[y*N+x]=Math.max(a[y*N+x],v);}
    private static void line(int[] a,int v,int... xy){for(int i=0;i+3<xy.length;i+=2){int x=xy[i],y=xy[i+1],xx=xy[i+2],yy=xy[i+3];int d=Math.max(Math.abs(xx-x),Math.abs(yy-y));for(int j=0;j<=d;j++)p(a,x+(d==0?0:Math.round((xx-x)*j/(float)d)),y+(d==0?0:Math.round((yy-y)*j/(float)d)),v);}}
    private static void crown(int[] a,int x,int y,int w,int phase){for(int dy=0;dy<3;dy++){int inset=dy==0?2:dy==1?1:0;for(int dx=inset;dx<w-inset;dx++){int b=dy==0?145:dy==1?235:190; if(dx==inset||dx==w-inset-1){b=Math.min(255,Math.max(65,b+((phase==1?1:phase==3?-1:0)*(dx==inset?1:-1)*78)));} p(a,x+dx,y+dy,b);}} if(phase==1)p(a,x+w,y+2,102); if(phase==3)p(a,x-1,y+2,102);}
    public static int[] tree(int stage){return tree(stage,0);}
    public static int[] tree(int stage,int phase){phase=Math.floorMod(phase,4);int[] a=new int[625];stage=Math.max(0,Math.min(5,stage));
        line(a,75,7,21,10,20,15,20,18,21);line(a,145,9,22,12,22,15,22);
        if(stage==0){p(a,12,17,phase==1?210:phase==3?175:245);p(a,11,18,140);p(a,13,18,140);p(a,12,19,220);return a;}
        if(stage==1){line(a,230,12,20,13,17,12,14);line(a,210,12,16,9,14,8,14);line(a,210,12,15,15,12,16,12);p(a,10,14,phase==1?217:145);p(a,15,13,phase==3?217:145);p(a,7,14,phase==1?119:35);p(a,17,12,phase==3?119:35);return a;}
        if(stage==2){line(a,245,11,20,14,16,12,12,14,8);line(a,170,12,13,9,11,6,11);line(a,190,13,10,16,8,18,8);crown(a,5,9,6,phase);crown(a,14,6,6,phase);return a;}
        line(a,250,10,20,13,17,14,14,11,11,12,8,15,5);line(a,100,11,20,14,17,15,14,12,11,13,8,15,6);
        line(a,220,13,16,9,14,5,12);crown(a,2,10,9,phase);line(a,215,12,12,16,10,19,9);crown(a,15,7,8,phase);crown(a,11,3,8,phase);
        if(stage>=4){line(a,195,14,16,17,15,20,14);crown(a,17,12,6,phase);line(a,190,12,9,8,7,5,7);crown(a,4,5,7,phase);line(a,155,10,20,8,21,6,21);}
        if(stage>=5){crown(a,7,2,12,phase);crown(a,2,9,11,phase);crown(a,14,6,10,phase);line(a,185,13,19,16,21,18,21);p(a,5,16,125);p(a,20,17,100);p(a,7,15,70);}
        return a;
    }
    private static final String[] DIG={"111101101101111","010110010010111","111001111100111","111001111001111","101101111001001","111100111001111","111100111101111","111001001001001","111101111101111","111101111001111"};
    private static void digit(int[] a,int n,int x,int y){String s=DIG[n];for(int i=0;i<15;i++)if(s.charAt(i)=='1')p(a,x+i%3,y+i/3,245);}
    public static int[] time(long millis){int[] a=new int[625];long secs=Math.max(0,(millis+999)/1000);int minutes=(int)Math.min(999,secs/60);int s=(int)(secs%60);if(minutes>=100){digit(a,minutes/100,6,10);digit(a,minutes/10%10,10,10);digit(a,minutes%10,14,10);p(a,18,14,150);}else{digit(a,minutes/10,4,10);digit(a,minutes%10,8,10);p(a,12,11,150);p(a,12,13,150);digit(a,s/10,14,10);digit(a,s%10,18,10);}return a;}
    // Round arcade coin: an engraved vertical slot, raised rim and a narrow edge.
    public static int[] coin(int frame) {
        int[] a=new int[625];
        double angle=Math.floorMod(frame,16)*Math.PI/8.0;
        double facing=Math.abs(Math.cos(angle));
        double rx=8.5*facing+0.9;
        double thickness=1.5*Math.abs(Math.sin(angle));
        for(int y=3;y<=21;y++) for(int x=2;x<=22;x++) {
            double yy=(y-12)/9.0, xx=x-12;
            double back=(xx-thickness)*(xx-thickness)/(rx*rx)+yy*yy;
            if(back<=1) p(a,x,y,100);
            double front=xx*xx/(rx*rx)+yy*yy;
            if(front<=1) {
                int v=front>=0.68?240:95;
                if(front>=0.68 && (x>12||y>15))v=170;
                if(front<0.58 && facing>0.38 && Math.abs(xx)<=Math.max(0.7,1.3*facing) && Math.abs(y-12)<=4)v=250;
                if(facing<0.22)v=215;
                a[y*N+x]=v;
            }
        }
        return a;
    }
    public static int[] clock(int hour,int minute){return time((hour*60L+minute)*1000);}
    public static int[] unknown(){int[] a=new int[625];line(a,160,9,8,10,7,14,7,15,8,15,10,12,12,12,14);p(a,12,17,230);return a;}
    public static int[] withered(){int[] a=new int[625];line(a,110,10,21,13,17,12,13,14,9);line(a,100,12,14,8,12,6,12);line(a,100,13,11,17,10);p(a,7,18,95);p(a,17,20,95);return a;}
}
