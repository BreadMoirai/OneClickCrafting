package com.github.breadmoirai.oneclickcrafting.testmod.context;

import com.github.breadmoirai.oneclickcrafting.testmod.suite.TestSuite;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** One crafting surface (recipe book or stonecutter), so a test can loop over all of them. Call prepare before click. */
@SuppressWarnings("UnstableApiUsage")
public abstract class CraftContext extends TestSuite {

    public final String inputItem;
    public final int inputCount;
    public final String outputItem;
    public final int outputCount;

    public CraftContext(ClientGameTestContext context, TestSingleplayerContext world, String inputItem, int inputCount, String outputItem, int outputCount) {
       super(context, world);
       this.inputItem = inputItem;
        this.inputCount = inputCount;
        this.outputItem = outputItem;
        this.outputCount = outputCount;
    }

    /** Clears the inventory first, so callers need not. */
    public abstract void prepare(int operations);

    public abstract void click(int mouseButton);

    public abstract String featureToggleLabel();

    /** Unlike {@link #prepare}, leaves the inventory as it is. */
    public abstract void open();

    public abstract void close();

    public void prepare() {
        prepare(1);
    }


}
