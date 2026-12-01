package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.HIDE_GOLD;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

@SuppressWarnings("unused")
public final class HideGold {

    private HideGold() {
    }

    public static boolean hidden() {
        return getBoolean(HIDE_GOLD);
    }
}
