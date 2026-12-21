package com.solimananas.zad;

import android.content.Intent;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONObject;

@CapacitorPlugin(name = "ZadQuranWidget")
public class ZadQuranWidgetPlugin extends Plugin {
    @PluginMethod public void update(PluginCall call) {
        JSONObject progress = call.getObject("progress");
        if (progress == null || progress.toString().length() > 4096) {
            call.reject("Invalid Quran widget reading position");
            return;
        }
        ZadQuranWidget.save(getContext(), progress);
        call.resolve();
    }

    @PluginMethod public void takeOpenRequest(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            Intent intent = getActivity().getIntent();
            boolean open = intent != null && intent.getBooleanExtra(ZadQuranWidget.OPEN_KEY, false);
            if (open) intent.removeExtra(ZadQuranWidget.OPEN_KEY);
            JSObject result = new JSObject();
            result.put("open", open);
            if (open) {
                JSONObject reading = ZadQuranWidget.read(getContext());
                result.put("page", reading.optInt("page"));
                result.put("mode", reading.optString("mode"));
            }
            call.resolve(result);
        });
    }
}
