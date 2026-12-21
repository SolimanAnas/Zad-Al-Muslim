package com.solimananas.zad;

import android.content.Intent;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import org.json.JSONException;

@CapacitorPlugin(name = "ZadTasbihWidget")
public class ZadTasbihWidgetPlugin extends Plugin {
    @PluginMethod public void getBatch(PluginCall call) {
        try {
            call.resolve(JSObject.fromJSONObject(ZadTasbihWidget.getBatch(getContext())));
        } catch (JSONException error) {
            call.reject("Could not read pending widget counts", error);
        }
    }

    @PluginMethod public void report(PluginCall call) {
        try {
            ZadTasbihWidget.report(getContext(), call.getString("batchId", ""),
                call.getString("day", ""), Math.min(9_007_199_254_740_991L, call.getLong("today", 0L)),
                call.getString("lang", ""));
            call.resolve();
        } catch (JSONException error) {
            call.reject("Could not reconcile widget counts", error);
        }
    }

    @PluginMethod public void takeOpenRequest(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            Intent intent = getActivity().getIntent();
            boolean open = intent != null && intent.getBooleanExtra(ZadTasbihWidget.OPEN_KEY, false);
            if (open) intent.removeExtra(ZadTasbihWidget.OPEN_KEY);
            JSObject result = new JSObject();
            result.put("open", open);
            call.resolve(result);
        });
    }
}
