package com.solimananas.zad;

import android.content.Intent;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private boolean initialized;
    @Override public void onCreate(Bundle savedInstanceState) {
        registerPlugin(ZadPrayerWidgetPlugin.class);
        registerPlugin(ZadQuranWidgetPlugin.class);
        super.onCreate(savedInstanceState);
        initialized = true;
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (initialized && intent != null && (intent.getBooleanExtra(ZadPrayerWidget.OPEN_KEY, false)
            || intent.getBooleanExtra(ZadQuranWidget.OPEN_KEY, false)) && bridge != null) {
            // Return to the bundled homepage even if Zad was left in another section.
            bridge.getWebView().loadUrl(bridge.getLocalUrl());
        }
    }
}
