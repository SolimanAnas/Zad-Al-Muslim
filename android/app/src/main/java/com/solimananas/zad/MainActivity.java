package com.solimananas.zad;

import android.content.Intent;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private boolean initialized;
    @Override public void onCreate(Bundle savedInstanceState) {
        registerPlugin(ZadPrayerWidgetPlugin.class);
        registerPlugin(ZadQuranWidgetPlugin.class);
        registerPlugin(ZadAdhkarWidgetPlugin.class);
        registerPlugin(ZadTasbihWidgetPlugin.class);
        super.onCreate(savedInstanceState);
        initialized = true;
        openAdhkarFromWidget(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (initialized && openAdhkarFromWidget(intent)) return;
        if (initialized && intent != null && (intent.getBooleanExtra(ZadPrayerWidget.OPEN_KEY, false)
            || intent.getBooleanExtra(ZadQuranWidget.OPEN_KEY, false)
            || intent.getBooleanExtra(ZadTasbihWidget.OPEN_KEY, false)) && bridge != null) {
            // Return to the bundled homepage even if Zad was left in another section.
            bridge.getWebView().loadUrl(bridge.getLocalUrl());
        }
    }
    private boolean openAdhkarFromWidget(Intent intent) {
        if (bridge == null) return false;
        String path = ZadAdhkarWidget.takeRoute(intent);
        if (path == null) return false;
        bridge.getWebView().loadUrl(bridge.getLocalUrl().replaceAll("/+$", "") + path);
        return true;
    }
}
