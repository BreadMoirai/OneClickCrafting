extra["swaps"] = mapOf(
    // MC 26.3 swapped GLFW for SDL: org.lwjgl.glfw.GLFW is gone from the client classpath and
    // InputConstants.Type.KEYSYM/SCANCODE became a single KEYBOARD constant. Key/mouse codes and
    // InputConstants.UNKNOWN are unchanged, so only the enum constant needs a swap.
    // The client-gametest API jumped to 6.x for 26.3 and moved the chunk-load/level accessors off
    // TestSingleplayerContext onto a new TestServerConnection (test code only).
    // Entries are ordered NEWEST FIRST so switching down unwinds a twice-renamed symbol
    // (getClientWorld -> getClientLevel -> getConnection) newest-rename-first.
    "26.4" to mapOf(
        "menu.getNumberOfVisibleRecipes()" to "menu.getVisibleRecipes().size()",
    ),
    "26.3" to mapOf(
        "InputConstants.Type.KEYSYM" to "InputConstants.Type.KEYBOARD",
        "getClientLevel" to "getConnection",
    ),
    "26.1" to mapOf(
        "net.minecraft.client.resources.sounds" to "net.minecraft.client.sounds",
        "net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper" to "net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper",
        "KeyBindingHelper.registerKeyBinding" to "KeyMappingHelper.registerKeyMapping",
        "getClientWorld" to "getClientLevel",
        "ClickType" to "ContainerInput",
        "handleInventoryMouseClick" to "handleContainerInput",
        "getHoverName()" to "getItemName()",

    ),
    "1.21.11" to mapOf(
        "ResourceLocation" to "Identifier",
    ),
    "1.21.9" to mapOf(
        "DEFAULT_REPEAT_INTERVAL = 1" to "DEFAULT_REPEAT_INTERVAL = 0",

        // InputConstants.MOD_SHIFT only exists from 1.21.9 on; GLFW_MOD_SHIFT, the value before it, is 1.
        "MOD_SHIFT = 1;" to "MOD_SHIFT = InputConstants.MOD_SHIFT;",
    ),
    "1.21.1" to mapOf(
        "oneclickcrafting.mixin.v20_1" to "oneclickcrafting.mixin.v21_1",
    ),
)
