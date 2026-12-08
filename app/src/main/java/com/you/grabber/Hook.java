package com.you.grabber;

import android.media.MediaPlayer;
import android.net.Uri;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Hook implements IXposedHookLoadPackage {
  static final String[] TARGETS = {
    "com.famspace.app.android"
  };

  @Override
  public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
    boolean ok = false;
    for (String t : TARGETS) if (t.equals(lp.packageName)) ok = true;
    if (!ok) return;

    XposedHelpers.findAndHookMethod(MediaPlayer.class, "setDataSource",
      String.class, new XC_MethodHook() {
        @Override protected void beforeHookedMethod(MethodHookParam p) {
          log("MediaPlayer", (String) p.args[0]);
        }
      });

    XposedHelpers.findAndHookMethod(Uri.class, "parse", String.class,
      new XC_MethodHook() {
        @Override protected void beforeHookedMethod(MethodHookParam p) {
          String s = (String) p.args[0];
          if (s != null && s.matches("(?i).*\\.(m3u8|mp4|mpd)(\\?.*)?$"))
            log("Uri", s);
        }
      });
  }

  static void log(String src, String url) {
    XposedBridge.log("GRAB[" + src + "] " + url);
  }
}
