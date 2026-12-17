package com.axion.ffpanel;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

public class OverlayService extends Service {

    private static final String CHANNEL_ID = "ff_panel_channel";

    private WindowManager windowManager;
    private WebView panelView;
    private WebView espView;
    private WindowManager.LayoutParams panelParams;
    private WindowManager.LayoutParams espParams;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private volatile boolean running = true;

    private final PanelState state = new PanelState();

    private int dragStartX;
    private int dragStartY;
    private int dragOrigX;
    private int dragOrigY;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForeground(1, buildNotification());

        Native.load();

        createEspOverlay();
        createPanelOverlay();

        Thread espThread = new Thread(this::espLoop, "esp-loop");
        espThread.setDaemon(true);
        espThread.start();
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "FF Panel", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(channel);
        }
        return new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("FF Panel ativo")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
    }

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void configureWebView(WebView view) {
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        view.setBackgroundColor(0x00000000);
        view.setWebViewClient(new WebViewClient());
    }

    private void createPanelOverlay() {
        panelView = new WebView(this);
        configureWebView(panelView);
        panelView.addJavascriptInterface(new PanelBridge(), "NativeBridge");
        panelView.loadUrl("file:///android_asset/panel.html");

        panelParams = new WindowManager.LayoutParams(
                340,
                520,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = 24;
        panelParams.y = 24;

        windowManager.addView(panelView, panelParams);
    }

    private void createEspOverlay() {
        espView = new WebView(this);
        configureWebView(espView);
        espView.setClickable(false);
        espView.setFocusable(false);
        espView.loadUrl("file:///android_asset/esp.html");

        espParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        espParams.gravity = Gravity.TOP | Gravity.START;

        windowManager.addView(espView, espParams);
    }

    private void espLoop() {
        while (running) {
            try {
                if (state.espActive()) {
                    String json = Native.computeEsp(state.toJson());
                    if (json != null) {
                        uiHandler.post(() -> espView.evaluateJavascript(
                                "EspBridge.update(" + json + ")", null));
                    }
                    Thread.sleep(16);
                } else {
                    uiHandler.post(() -> espView.evaluateJavascript(
                            "EspBridge.clear()", null));
                    Thread.sleep(250);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Throwable t) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        running = false;
        try {
            if (panelView != null) {
                windowManager.removeView(panelView);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (espView != null) {
                windowManager.removeView(espView);
            }
        } catch (Throwable ignored) {
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private class PanelBridge {

        @JavascriptInterface
        public void beginDrag(float x, float y) {
            dragStartX = (int) x;
            dragStartY = (int) y;
            dragOrigX = panelParams.x;
            dragOrigY = panelParams.y;
        }

        @JavascriptInterface
        public void updateDrag(float x, float y) {
            panelParams.x = dragOrigX + ((int) x - dragStartX);
            panelParams.y = dragOrigY + ((int) y - dragStartY);
            uiHandler.post(() ->
                    windowManager.updateViewLayout(panelView, panelParams));
        }

        @JavascriptInterface
        public void endDrag() {
        }

        @JavascriptInterface
        public void resizePanel(int width, int height) {
            uiHandler.post(() -> {
                panelParams.width = Math.max(80, width);
                panelParams.height = Math.max(60, height);
                windowManager.updateViewLayout(panelView, panelParams);
            });
        }

        @JavascriptInterface
        public void apply(String json) {
            try {
                state.apply(new JSONObject(json));
                Native.applyConfig(json);
            } catch (Exception ignored) {
            }
        }
    }
}
