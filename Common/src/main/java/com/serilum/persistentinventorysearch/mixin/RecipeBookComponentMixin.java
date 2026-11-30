package com.serilum.persistentinventorysearch.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.serilum.persistentinventorysearch.config.ConfigHandler;
import com.serilum.persistentinventorysearch.util.Util;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

@Mixin(value = RecipeBookComponent.class, priority = 1001)
public abstract class RecipeBookComponentMixin {
	@Shadow protected RecipeBookMenu<?, ?> menu;
	@Shadow @Final private List<RecipeBookTabButton> tabButtons;
	@Shadow private RecipeBookTabButton selectedTab;
	@Shadow private EditBox searchBox;
	@Shadow private String lastSearch;
	@Shadow protected abstract void updateCollections(boolean resetPage);
	@Shadow protected abstract void checkSearchStringUpdate();
	@Shadow public abstract boolean isVisible();

	@Unique private static final HashMap<RecipeBookType, String> persistentInventorySearch$searchQueries = new HashMap<>();
	@Unique private static final HashMap<RecipeBookType, RecipeBookCategories> persistentInventorySearch$selectedCategories = new HashMap<>();
	@Unique private boolean persistentInventorySearch$hasRestored = false;
	@Unique private boolean persistentInventorySearch$selectOnFirstClick = false;

	@Inject(method = {"init(IILnet/minecraft/client/Minecraft;ZLnet/minecraft/world/inventory/RecipeBookMenu;)V", "setVisible(Z)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;initVisuals()V", shift = At.Shift.AFTER))
	private void RecipeBookComponent_initVisuals(CallbackInfo ci) {
		if (persistentInventorySearch$hasRestored) {
			return;
		}

		persistentInventorySearch$hasRestored = true;

		RecipeBookType recipeBookType = menu.getRecipeBookType();

		RecipeBookCategories keptCategory = persistentInventorySearch$selectedCategories.get(recipeBookType);
		if (ConfigHandler.keepRecipeBookTab && keptCategory != null) {
			RecipeBookTabButton keptTab = Util.getVisibleTabButton(tabButtons, keptCategory);
			if (keptTab != null) {
				selectedTab.setStateTriggered(false);
				keptTab.setStateTriggered(true);
				selectedTab = keptTab;
			}
		}

		String keptSearchQuery = persistentInventorySearch$searchQueries.getOrDefault(recipeBookType, "");
		if (ConfigHandler.keepRecipeBookSearchQuery && !keptSearchQuery.isEmpty()) {
			Util.setKeptSearchQuery(searchBox, keptSearchQuery);
			lastSearch = keptSearchQuery.toLowerCase(Locale.ROOT);
			persistentInventorySearch$selectOnFirstClick = ConfigHandler.selectKeptSearchQuery;
		}

		if (ConfigHandler.focusRecipeBookSearchOnOpen) {
			searchBox.setFocused(true);
			persistentInventorySearch$selectOnFirstClick = false;
		}

		updateCollections(true);
	}

	@Inject(method = "checkSearchStringUpdate()V", at = @At(value = "TAIL"))
	private void RecipeBookComponent_checkSearchStringUpdate(CallbackInfo ci) {
		persistentInventorySearch$searchQueries.put(menu.getRecipeBookType(), searchBox.getValue());
		persistentInventorySearch$selectOnFirstClick = false;
	}

	@Inject(method = "mouseClicked(DDI)Z", at = @At(value = "HEAD"), cancellable = true)
	private void RecipeBookComponent_mouseClicked_head(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (!ConfigHandler.rightClickClearsSearch || button != InputConstants.MOUSE_BUTTON_RIGHT) {
			return;
		}

		if (!isVisible() || searchBox == null || !searchBox.isMouseOver(mouseX, mouseY)) {
			return;
		}

		searchBox.setValue("");
		searchBox.setFocused(true);
		checkSearchStringUpdate();
		cir.setReturnValue(true);
	}

	@Inject(method = "mouseClicked(DDI)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setFocused(Z)V", ordinal = 0, shift = At.Shift.AFTER))
	private void RecipeBookComponent_mouseClicked_searchBox(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (!persistentInventorySearch$selectOnFirstClick) {
			return;
		}

		persistentInventorySearch$selectOnFirstClick = false;
		Util.selectAllText(searchBox);
	}

	@Inject(method = "mouseClicked(DDI)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;updateCollections(Z)V"))
	private void RecipeBookComponent_mouseClicked_tab(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		persistentInventorySearch$selectedCategories.put(menu.getRecipeBookType(), selectedTab.getCategory());
	}
}
