package de.iqp;

import java.util.ArrayList;
import java.util.List;

/** Eine Quest. Typen: item (Items abgeben), kill (Mobs besiegen), checkbox (manuell abhaken). */
public final class Quest {
    public String id = "";
    public String title = "";
    public String description = "";
    public String type = "item";
    public String target = "";
    public int amount = 1;
    public String rewardItem = "";
    public int rewardCount = 0;
    public List<String> requires = new ArrayList<>();

    public int needed() {
        return "checkbox".equals(type) ? 1 : Math.max(1, amount);
    }
}
