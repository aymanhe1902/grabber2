package com.you.grabber;

import android.media.MediaPlayer;
import android.net.Uri;
import android.webkit.WebView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class Hook implements IXposedHookLoadPackage {
  static final String TARGET = "com.famspace.app.android";

  static void out(String src, Object a) {
    try {
      if (a == null) return;
      String s = a.toString();
      if (!s.startsWith("http")) return;
      if (s.contains("applovin") || s.contains("applvn")) return;
      if (s.length() > 200) s = s.substring(0, 200);
      XposedBridge.log("GRAB[" + src + "] " + s);
    } catch (Throwable t) { }
  }

  static void hookCls(ClassLoader cl, String cn, String m, XC_MethodHook h) {
    try {
      Class<?> c = XposedHelpers.findClassIfExists(cn, cl);
      if (c == null) { XposedBridge.log("GRAB nocls " + cn); return; }
      XposedBridge.hookAllMethods(c, m, h);
      XposedBridge.log("GRAB hooked " + cn + "." + m);
    } catch (Throwable t) { XposedBridge.log("GRAB err " + cn); }
  }

  @Override
  public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
    if (!TARGET.equals(lp.packageName)) return;
    XposedBridge.log("GRAB LOADED v3");

    XC_MethodHook h = new XC_MethodHook() {
      @Override protected void beforeHookedMethod(MethodHookParam p) {
        for (Object a : p.args) out(p.method.getName(), a);
      }
    };

    try { XposedBridge.hookAllMethods(MediaPlayer.class, "setDataSource", h); } catch (Throwable t) { }
    try { XposedBridge.hookAllMethods(Uri.class, "parse", h); } catch (Throwable t) { }
    try { XposedBridge.hookAllConstructors(java.net.URL.class, h); } catch (Throwable t) { }
    try { XposedBridge.hookAllMethods(WebView.class, "loadUrl", h); } catch (Throwable t) { }

    ClassLoader cl = lp.classLoader;
    hookCls(cl, "okhttp3.Request$Builder", "url", h);
    hookCls(cl, "androidx.media3.common.MediaItem$Builder", "setUri", h);
    hookCls(cl, "androidx.media3.common.MediaItem", "fromUri", h);
    hookCls(cl, "com.google.android.exoplayer2.MediaItem$Builder", "setUri", h);
    hookCls(cl, "com.google.android.exoplayer2.MediaItem", "fromUri", h);
  }
}
