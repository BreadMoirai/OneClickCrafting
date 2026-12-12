package com.github.breadmoirai.oneclickcrafting.testmod;

import com.github.breadmoirai.oneclickcrafting.testmod.dedicated.v26_3.DedicatedServerSuite;
import com.github.breadmoirai.oneclickcrafting.testmod.inputhelper.InputHelper;
import com.github.breadmoirai.oneclickcrafting.testmod.suite.TestSuite;
import com.github.breadmoirai.oneclickcrafting.testmod.suite.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;

@SuppressWarnings("UnstableApiUsage")
public class OneClickCraftingGameTests implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        ConfigSuite.testConfigDefaultsShownInUi(context);
        ConfigSuite.testConfigPersistenceViaUi(context);

        try (TestSingleplayerContext world = TestSuite.createTestWorld(context)) {

            BasicCraftTests basicCraft = new BasicCraftTests(context, world);
            basicCraft.leftClickDisabledNoAction();
            basicCraft.leftClickMovesToInventory();
            basicCraft.rightClickMovesToInventory();
            basicCraft.rightClickDisabledNoAction();
            basicCraft.dropKeyDropsItem();
            basicCraft.dropKeyDisabledMovesToInventory();
            basicCraft.shiftDropDropsItem();

            ActivationModeTests activationModeTests = new ActivationModeTests(context, world);
            activationModeTests.alwaysOffNoModifierNoAction();
            activationModeTests.alwaysOffCtrlHoldEnables();
            activationModeTests.alwaysOnCtrlHoldDisables();
            activationModeTests.alwaysOnAltHoldDisables();

            RepeatLastTests repeatLastTests = new RepeatLastTests(context, world);
            repeatLastTests.repeatLastReCrafts();
            repeatLastTests.repeatLastStack();
            repeatLastTests.repeatLastStacksFullInventory();
            repeatLastTests.repeatLastDropKeyDropsManyItems();
            repeatLastTests.repeatWaitsForStonecutterInput();
            repeatLastTests.repeatEndsWhenMaterialRunsOut();
            repeatLastTests.repeatResumesWhenMaterialAppears();
            repeatLastTests.repeatDoesNotResumeAfterKeyRelease();

            InputHelper.REPEAT_KEY_CODE = InputConstants.KEY_SPACE;
            repeatLastTests.repeatLastReCrafts();
            repeatLastTests.repeatLastStack();
            repeatLastTests.repeatLastStacksFullInventory();
            repeatLastTests.repeatLastDropKeyDropsManyItems();

            StackAndSequenceTests stackAndSequenceTests = new StackAndSequenceTests(context, world);
            stackAndSequenceTests.rightClickPartialStack();
            stackAndSequenceTests.rightClickManyTimes();
            stackAndSequenceTests.stackAccumulation();
            stackAndSequenceTests.stackAccumulated();
            stackAndSequenceTests.stackAccumulationPartial();
            stackAndSequenceTests.stackAccumulatedPartial();
            stackAndSequenceTests.leftThenRightSequence();
            stackAndSequenceTests.leftLeftLeftRightSequence();

            RecipeAlternativesTests recipeAlternativesTests = new RecipeAlternativesTests(context, world);
            recipeAlternativesTests.multiOptionLeftClickDisabledPlacesRecipe();
            recipeAlternativesTests.multiOptionLeftClickEnabledCrafts();
            recipeAlternativesTests.multiOptionOverlayRightClickOakPlanks();
            recipeAlternativesTests.multiOptionOverlayRightClickBirchPlanks();
            recipeAlternativesTests.multiOptionOverlayLeftClickEnabledCrafts();
            recipeAlternativesTests.multiOptionOverlayRightClickDisabledNoAction();
        }

        DedicatedServerSuite.run(context);
    }
}
