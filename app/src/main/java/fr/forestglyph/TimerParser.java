package fr.forestglyph;
import java.util.regex.*;
import java.util.Locale;
import java.text.Normalizer;
final class TimerParser {
    static final Pattern CLOCK=Pattern.compile("(?<![\\d:])(?:(\\d{1,2}):)?(\\d{1,3}):([0-5]\\d)(?![\\d:])");
    static final Pattern WORDS=Pattern.compile("(?:(\\d{1,3})\\s*(?:hours?|heures?|h)\\s*)?(\\d{1,3})\\s*(?:minutes?|mins?|min|m)(?:\\s*(\\d{1,2})\\s*(?:seconds?|secondes?|secs?|s))?\\b",Pattern.CASE_INSENSITIVE);
    static long remaining(String text){Matcher m=CLOCK.matcher(text);if(m.find()){long h=m.group(1)==null?0:Long.parseLong(m.group(1));return (h*3600+Long.parseLong(m.group(2))*60+Long.parseLong(m.group(3)))*1000;}m=WORDS.matcher(text);if(m.find())return ((m.group(1)==null?0:Long.parseLong(m.group(1)))*3600+Long.parseLong(m.group(2))*60+(m.group(3)==null?0:Long.parseLong(m.group(3))))*1000;return -1;}
    static String norm(String text){return Normalizer.normalize(text,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
    static boolean success(String t){t=norm(t);return t.matches("(?s).*(successfully planted|session complete[d]?|focus complete[d]?|tree planted|session terminee|arbre plante).*" );}
    static boolean failed(String t){t=norm(t);return t.matches("(?s).*(tree (has )?withered|session (aborted|cancelled|canceled)|focus failed|arbre (mort|fane)|session annulee|abandonne).*" );}
}
