package com.solimananas.zad;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "ZadAdhkarWidget")
public final class ZadAdhkarWidgetPlugin extends Plugin {
    @PluginMethod public void update(PluginCall call) {
        String type = call.getString("type", ""), day = call.getString("day", "");
        int done = call.getInt("completed", -1), total = call.getInt("total", -1);
        if (!ZadAdhkarWidget.isCategory(type) || !day.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")
                || done < 0 || total < 1 || total > 200 || done > total) {
            call.reject("Invalid adhkar widget progress");
            return;
        }
        ZadAdhkarWidget.save(getContext(), type, day, done, total);
        call.resolve();
    }
}
