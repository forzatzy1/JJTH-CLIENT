package dev.forzatzy.aurora;
import java.util.Properties;
final class AutoSharing {
 static String value(Properties p,String key,String fallback){
  return "1".equals(p.getProperty("jjthSharingDefaults"))?p.getProperty(key,fallback):"true";
 }
 static void mark(Properties p){p.setProperty("jjthSharingDefaults","1");}
}
