package com.solimananas.zad;

import android.content.Intent;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONObject;

@CapacitorPlugin(name = "ZadPrayerWidget")
public class ZadPrayerWidgetPlugin extends Plugin {
    @PluginMethod public void update(PluginCall call) {
        JSONObject schedule = call.getObject("schedule");
        if (schedule == null || schedule.toString().length() > 24000) {
            call.reject("Invalid prayer widget schedule");
            return;
        }
        ZadPrayerWidget.save(getContext(), schedule);
        call.resolve();
    }

    @PluginMethod public void takeOpenRequest(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            Intent intent = getActivity().getIntent();
            boolean open = intent != null && intent.getBooleanExtra(ZadPrayerWidget.OPEN_KEY, false);
            if (open) intent.removeExtra(ZadPrayerWidget.OPEN_KEY);
            JSObject result = new JSObject();
            result.put("open", open);
            call.resolve(result);
        });
    }
}
