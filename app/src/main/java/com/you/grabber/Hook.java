package com.you.grabber;

import android.media.MediaPlayer;
import android.net.Uri;
import android.webkit.WebView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Hook implements IXposedHookLoadPackage {
  static final String TARGET = "com.famspace.app.android";

  @Override
  public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
    if (!TARGET.equals(lp.packageName)) return;
    XposedBridge.log("GRAB LOADED in " + lp.packageName);

    XC_MethodHook h = new XC_MethodHook() {
      @Override protected void beforeHookedMethod(MethodHookParam p) {
        try {
          for (Object a : p.args) {
            if (a == null) continue;
            String s = a.toString();
            if (s.startsWith("http"))
              XposedBridge.log("GRAB[" + p.method.getName() + "] " + s);
          }
        } catch (Throwable t) { }
      }
    };

    try { XposedBridge.hookAllMethods(MediaPlayer.class, "setDataSource", h); }
    catch (Throwable t) { XposedBridge.log("GRAB err1 " + t); }
    try { XposedBridge.hookAllMethods(Uri.class, "parse", h); }
    catch (Throwable t) { XposedBridge.log("GRAB err2 " + t); }
    try { XposedBridge.hookAllConstructors(java.net.URL.class, h); }
    catch (Throwable t) { XposedBridge.log("GRAB err3 " + t); }
    try { XposedBridge.hookAllMethods(WebView.class, "loadUrl", h); }
    catch (Throwable t) { XposedBridge.log("GRAB err4 " + t); }
  }
}
