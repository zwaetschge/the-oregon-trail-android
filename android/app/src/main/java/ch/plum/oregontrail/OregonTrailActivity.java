package ch.plum.oregontrail;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import org.libsdl.app.SDLActivity;

/**
 * Runs The Oregon Trail via Clean-Room Cranelift Lazy JIT:
 * SDL3 hosts the Vulkan surface, input and audio; libmain.so hosts the Win64 runtime,
 * Cranelift ARM64 JIT, XAudio2.9 mixer, and Direct3D 11 via DXVK Native.
 */
public class OregonTrailActivity extends SDLActivity {
    /** Longest side of the render surface unless the player asked for full resolution. */
    static final int RENDER_MAX = 1280;
    private int renderW = 1280, renderH = 720;
    private String aspectMode = "auto";
    private int layoutW = 0, layoutH = 0;

    @Override protected String[] getLibraries() {
        return new String[] { "SDL3", "main" };
    }

    @Override protected String[] getArguments() {
        return new String[] { Launcher.gameDir(this).getAbsolutePath(), Launcher.userDir(this).getAbsolutePath() };
    }

    static native void nativeSetPad(int buttons, int lt, int rt, int lx, int ly, int rx, int ry);
    static native void nativeTap(float x, float y);
    static native void nativeLook(float dx, float dy);

    private void applySurfaceLayout(int cw, int ch) {
        if (mSurface == null || renderW <= 0 || renderH <= 0) return;
        RelativeLayout.LayoutParams lp;
        if ("stretch".equals(aspectMode) || cw <= 0 || ch <= 0) {
            lp = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            double target = (double) renderW / (double) renderH;
            double screen = (double) cw / (double) ch;
            int vw, vh;
            if (Math.abs(target - screen) < 0.008) {
                vw = cw; vh = ch;
            } else if (screen > target) {
                vh = ch; vw = Math.max(1, (int) Math.round(ch * target));
            } else {
                vw = cw; vh = Math.max(1, (int) Math.round(cw / target));
            }
            lp = new RelativeLayout.LayoutParams(vw, vh);
        }
        lp.addRule(RelativeLayout.CENTER_IN_PARENT, RelativeLayout.TRUE);
        mSurface.setLayoutParams(lp);
        mSurface.getHolder().setFixedSize(renderW, renderH);
        Log.i("OregonTrail", "render surface " + renderW + "x" + renderH + " aspect=" + aspectMode
                + " container=" + cw + "x" + ch + " view=" + lp.width + "x" + lp.height);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (mSurface == null) return;
        SharedPreferences prefs = getSharedPreferences(Launcher.PREFS, MODE_PRIVATE);
        CustomDriverManager drvMgr = new CustomDriverManager(this, prefs);
        String drvMode = drvMgr.getMode();
        nativeSetenv("HP_VK_DRIVER", drvMode);
        nativeSetenv("HP_CACHE_DIR", getCacheDir().getAbsolutePath());
        if ("custom".equals(drvMode) && drvMgr.hasInstalled()) {
            nativeSetenv("HP_VK_DRIVER_DIR", drvMgr.getDir());
            nativeSetenv("HP_VK_DRIVER_LIB", drvMgr.getLib());
            nativeSetenv("HP_VK_DRIVER_NAME", drvMgr.getName());
        } else {
            nativeSetenv("HP_VK_DRIVER_DIR", "");
            nativeSetenv("HP_VK_DRIVER_LIB", "");
            nativeSetenv("HP_VK_DRIVER_NAME", "");
        }

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);
        int dispW = Math.max(dm.widthPixels, dm.heightPixels), dispH = Math.min(dm.widthPixels, dm.heightPixels);
        if (dispW <= 0 || dispH <= 0) { dispW = 1280; dispH = 720; }
        String resTier = prefs.getString(Launcher.PREF_RES, prefs.getBoolean(Launcher.PREF_FULL_RES, false) ? "native" : "720p");
        aspectMode = prefs.getString(Launcher.PREF_ASPECT, "auto");
        double targetAspect;
        if ("4:3".equals(aspectMode)) targetAspect = 4.0 / 3.0;
        else if ("16:10".equals(aspectMode)) targetAspect = 16.0 / 10.0;
        else if ("16:9".equals(aspectMode)) targetAspect = 16.0 / 9.0;
        else targetAspect = (double) dispW / (double) dispH;

        int th;
        if ("native".equals(resTier)) th = dispH;
        else if ("1080p".equals(resTier)) th = 1080;
        else if ("900p".equals(resTier)) th = 900;
        else if ("540p".equals(resTier)) th = 540;
        else th = 720;
        renderW = Math.max(320, ((int) Math.round(th * targetAspect)) & ~1);
        renderH = Math.max(240, th & ~1);

        if (mLayout != null) {
            mLayout.setBackgroundColor(Color.BLACK);
            mLayout.addView(new PadView(this, mSurface), new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            mLayout.addOnLayoutChangeListener((v, l, t, r, bot, ol, ot, or, ob) -> {
                int cw = r - l, ch = bot - t;
                if (cw > 0 && ch > 0 && (cw != layoutW || ch != layoutH)) {
                    layoutW = cw; layoutH = ch;
                    applySurfaceLayout(cw, ch);
                }
            });
        }
        applySurfaceLayout(dispW, dispH);
        nativeSetenv("W64_RENDER_SIZE", renderW + "x" + renderH);
        nativeSetenv("W64_SCREEN", renderW + "x" + renderH);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (isFinishing()) System.exit(0);
    }
}
