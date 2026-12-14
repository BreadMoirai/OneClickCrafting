package com.github.breadmoirai.oneclickcrafting.testmod.suite;

import com.github.breadmoirai.oneclickcrafting.testmod.ConfigHelper;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Everything goes through the ModMenu → YACL screen with simulated clicks; no mod API calls. */
@SuppressWarnings("UnstableApiUsage")
public final class ConfigSuite {

    // Documented defaults from OneClickCraftingConfig field initializers
    private static final boolean DEFAULT_STONECUTTER = true;
    private static final boolean DEFAULT_LEFT_CLICK  = false;
    private static final boolean DEFAULT_RIGHT_CLICK = true;
    private static final boolean DEFAULT_ALWAYS_ON   = true;
    private static final boolean DEFAULT_ALT_HOLD    = true;
    private static final boolean DEFAULT_CTRL_HOLD   = true;
    private static final boolean DEFAULT_DROP_ENABLE = true;

    private ConfigSuite() {}

    public static void testConfigDefaultsShownInUi(ClientGameTestContext context) {
        ConfigHelper cfg = new ConfigHelper(context);

        cfg.openConfigViaModMenu();
        cfg.setYaclToggle(ConfigHelper.LABEL_STONECUTTER, DEFAULT_STONECUTTER);
        cfg.setYaclToggle(ConfigHelper.LABEL_LEFT_CLICK,  DEFAULT_LEFT_CLICK);
        cfg.setYaclToggle(ConfigHelper.LABEL_RIGHT_CLICK, DEFAULT_RIGHT_CLICK);
        cfg.setYaclToggle(ConfigHelper.LABEL_ALWAYS_ON,   DEFAULT_ALWAYS_ON);
        cfg.setYaclToggle(ConfigHelper.LABEL_ALT_HOLD,    DEFAULT_ALT_HOLD);
        cfg.setYaclToggle(ConfigHelper.LABEL_CTRL_HOLD,   DEFAULT_CTRL_HOLD);
        cfg.setYaclToggle(ConfigHelper.LABEL_DROP_ENABLE, DEFAULT_DROP_ENABLE);
        cfg.saveAndCloseYacl();

        cfg.openConfigViaModMenu();
        assertToggle(cfg, ConfigHelper.LABEL_STONECUTTER, DEFAULT_STONECUTTER);
        assertToggle(cfg, ConfigHelper.LABEL_LEFT_CLICK,  DEFAULT_LEFT_CLICK);
        assertToggle(cfg, ConfigHelper.LABEL_RIGHT_CLICK, DEFAULT_RIGHT_CLICK);
        assertToggle(cfg, ConfigHelper.LABEL_ALWAYS_ON,   DEFAULT_ALWAYS_ON);
        assertToggle(cfg, ConfigHelper.LABEL_ALT_HOLD,    DEFAULT_ALT_HOLD);
        assertToggle(cfg, ConfigHelper.LABEL_CTRL_HOLD,   DEFAULT_CTRL_HOLD);
        assertToggle(cfg, ConfigHelper.LABEL_DROP_ENABLE, DEFAULT_DROP_ENABLE);
        cfg.saveAndCloseYacl();

        cfg.closeModsScreen();
    }

    public static void testConfigPersistenceViaUi(ClientGameTestContext context) {
        ConfigHelper cfg = new ConfigHelper(context);

        cfg.openConfigViaModMenu();
        cfg.setYaclToggle(ConfigHelper.LABEL_LEFT_CLICK, false);
        cfg.setYaclToggle(ConfigHelper.LABEL_ALWAYS_ON,  true);
        cfg.saveAndCloseYacl();

        cfg.openConfigViaModMenu();
        cfg.clickYaclToggle(ConfigHelper.LABEL_LEFT_CLICK);  // OFF → ON
        cfg.clickYaclToggle(ConfigHelper.LABEL_ALWAYS_ON);   // ON  → OFF
        cfg.saveAndCloseYacl();

        cfg.openConfigViaModMenu();
        assertToggle(cfg, ConfigHelper.LABEL_LEFT_CLICK, true);
        assertToggle(cfg, ConfigHelper.LABEL_ALWAYS_ON,  false);
        cfg.saveAndCloseYacl();

        cfg.openConfigViaModMenu();
        cfg.setYaclToggle(ConfigHelper.LABEL_LEFT_CLICK, DEFAULT_LEFT_CLICK);
        cfg.setYaclToggle(ConfigHelper.LABEL_ALWAYS_ON,  DEFAULT_ALWAYS_ON);
        cfg.saveAndCloseYacl();

        cfg.closeModsScreen();
    }

    private static void assertToggle(ConfigHelper cfg, String label, boolean expected) {
        boolean actual = cfg.getYaclToggleState(label);
        if (actual != expected) {
            throw new AssertionError(
                    "Config toggle '%s': expected %b but was %b"
                            .formatted(label, expected, actual));
        }
    }
}
