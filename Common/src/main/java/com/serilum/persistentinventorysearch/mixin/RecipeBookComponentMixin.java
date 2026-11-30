package com.serilum.persistentinventorysearch.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.serilum.persistentinventorysearch.config.ConfigHandler;
import com.serilum.persistentinventorysearch.util.Util;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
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
	@Shadow @Final protected RecipeBookMenu menu;
	@Shadow @Final private List<RecipeBookTabButton> tabButtons;
	@Shadow private RecipeBookTabButton selectedTab;
	@Shadow private EditBox searchBox;
	@Shadow private String lastSearch;
	@Shadow protected abstract void replaceSelected(RecipeBookTabButton tabButton);
	@Shadow protected abstract void updateCollections(boolean resetPage, boolean isFiltering);
	@Shadow protected abstract boolean isFiltering();
	@Shadow protected abstract void checkSearchStringUpdate();
	@Shadow public abstract boolean isVisible();

	@Unique private static final HashMap<RecipeBookType, String> persistentInventorySearch$searchQueries = new HashMap<>();
	@Unique private static final HashMap<RecipeBookType, ExtendedRecipeBookCategory> persistentInventorySearch$selectedCategories = new HashMap<>();
	@Unique private boolean persistentInventorySearch$hasRestored = false;
	@Unique private boolean persistentInventorySearch$selectOnFirstClick = false;

	@Inject(method = {"init(IILnet/minecraft/client/Minecraft;Z)V", "setVisible(Z)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;initVisuals()V", shift = At.Shift.AFTER))
	private void RecipeBookComponent_initVisuals(CallbackInfo ci) {
		if (persistentInventorySearch$hasRestored) {
			return;
		}

		persistentInventorySearch$hasRestored = true;

		RecipeBookType recipeBookType = menu.getRecipeBookType();

		ExtendedRecipeBookCategory keptCategory = persistentInventorySearch$selectedCategories.get(recipeBookType);
		if (ConfigHandler.keepRecipeBookTab && keptCategory != null) {
			RecipeBookTabButton keptTab = Util.getVisibleTabButton(tabButtons, keptCategory);
			if (keptTab != null) {
				replaceSelected(keptTab);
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

		updateCollections(true, isFiltering());
	}

	@Inject(method = "checkSearchStringUpdate()V", at = @At(value = "TAIL"))
	private void RecipeBookComponent_checkSearchStringUpdate(CallbackInfo ci) {
		persistentInventorySearch$searchQueries.put(menu.getRecipeBookType(), searchBox.getValue());
		persistentInventorySearch$selectOnFirstClick = false;
	}

	@Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "HEAD"), cancellable = true)
	private void RecipeBookComponent_mouseClicked_head(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!ConfigHandler.rightClickClearsSearch || event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
			return;
		}

		if (!isVisible() || searchBox == null || !searchBox.isMouseOver(event.x(), event.y())) {
			return;
		}

		searchBox.setValue("");
		searchBox.setFocused(true);
		checkSearchStringUpdate();
		cir.setReturnValue(true);
	}

	@Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setFocused(Z)V", ordinal = 0, shift = At.Shift.AFTER))
	private void RecipeBookComponent_mouseClicked_searchBox(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!persistentInventorySearch$selectOnFirstClick) {
			return;
		}

		persistentInventorySearch$selectOnFirstClick = false;
		Util.selectAllText(searchBox);
	}

	@Inject(method = "onTabButtonPress(Lnet/minecraft/client/gui/components/Button;)V", at = @At(value = "TAIL"))
	private void RecipeBookComponent_onTabButtonPress(Button button, CallbackInfo ci) {
		persistentInventorySearch$selectedCategories.put(menu.getRecipeBookType(), selectedTab.getCategory());
	}
}
