package com.serilum.persistentinventorysearch.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.serilum.persistentinventorysearch.config.ConfigHandler;
import com.serilum.persistentinventorysearch.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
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
import java.util.Locale;

@Mixin(value = RecipeBookComponent.class, priority = 1001)
public abstract class RecipeBookComponentMixin {
	@Shadow @Final protected RecipeBookMenu menu;
	@Shadow protected Minecraft minecraft;
	@Shadow @Final private TabManager tabManager;
	@Shadow private TabNavigationBar tabBar;
	@Shadow private EditBox searchBox;
	@Shadow private String lastSearch;
	@Shadow protected abstract void updateCollections(boolean resetPage, boolean isFiltering);
	@Shadow protected abstract boolean isFiltering();
	@Shadow protected abstract void checkSearchStringUpdate(String searchQuery);
	@Shadow public abstract boolean isActive();

	@Unique private static final HashMap<RecipeBookType, String> persistentInventorySearch$searchQueries = new HashMap<>();
	@Unique private static final HashMap<RecipeBookType, ExtendedRecipeBookCategory> persistentInventorySearch$selectedCategories = new HashMap<>();
	@Unique private boolean persistentInventorySearch$hasRestored = false;
	@Unique private boolean persistentInventorySearch$selectOnFirstClick = false;
	@Unique private boolean persistentInventorySearch$focusSearchBoxOnOpen = false;

	@Inject(method = {"init(IILnet/minecraft/client/Minecraft;)V", "setVisible(Z)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;initVisuals()V", shift = At.Shift.AFTER))
	private void RecipeBookComponent_initVisuals(CallbackInfo ci) {
		if (persistentInventorySearch$hasRestored) {
			return;
		}

		persistentInventorySearch$hasRestored = true;

		RecipeBookType recipeBookType = menu.getRecipeBookType();

		ExtendedRecipeBookCategory keptCategory = persistentInventorySearch$selectedCategories.get(recipeBookType);
		if (ConfigHandler.keepRecipeBookTab && keptCategory != null) {
			Util.selectTabWithCategory(tabBar, keptCategory);
		}

		String keptSearchQuery = persistentInventorySearch$searchQueries.getOrDefault(recipeBookType, "");
		if (ConfigHandler.keepRecipeBookSearchQuery && !keptSearchQuery.isEmpty()) {
			Util.setKeptSearchQuery(searchBox, keptSearchQuery);
			lastSearch = keptSearchQuery.toLowerCase(Locale.ROOT);
			persistentInventorySearch$selectOnFirstClick = ConfigHandler.selectKeptSearchQuery;
		}

		if (ConfigHandler.focusRecipeBookSearchOnOpen) {
			persistentInventorySearch$focusSearchBoxOnOpen = true;
			persistentInventorySearch$selectOnFirstClick = false;
		}

		updateCollections(true, isFiltering());
	}

	@Inject(method = "tick()V", at = @At(value = "HEAD"))
	private void RecipeBookComponent_tick(CallbackInfo ci) {
		if (!persistentInventorySearch$focusSearchBoxOnOpen) {
			return;
		}

		persistentInventorySearch$focusSearchBoxOnOpen = false;
		Util.focusSearchBox(minecraft, (RecipeBookComponent<?>)(Object)this);
	}

	@Inject(method = "updateCollections(ZZ)V", at = @At(value = "HEAD"))
	private void RecipeBookComponent_updateCollections(boolean resetPage, boolean isFiltering, CallbackInfo ci) {
		if (!resetPage || !persistentInventorySearch$hasRestored) {
			return;
		}

		if (tabManager.getCurrentTab() instanceof RecipeBookComponent.TabInfo tabInfo) {
			persistentInventorySearch$selectedCategories.put(menu.getRecipeBookType(), tabInfo.category());
		}
	}

	@Inject(method = "checkSearchStringUpdate(Ljava/lang/String;)V", at = @At(value = "TAIL"))
	private void RecipeBookComponent_checkSearchStringUpdate(String searchQuery, CallbackInfo ci) {
		persistentInventorySearch$searchQueries.put(menu.getRecipeBookType(), searchBox.getValue());
		persistentInventorySearch$selectOnFirstClick = false;
	}

	@Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "HEAD"), cancellable = true)
	private void RecipeBookComponent_mouseClicked_head(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!ConfigHandler.rightClickClearsSearch || event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
			return;
		}

		if (!isActive() || searchBox == null || !searchBox.isMouseOver(event.x(), event.y())) {
			return;
		}

		searchBox.setValue("");
		checkSearchStringUpdate("");
		Util.focusSearchBox(minecraft, (RecipeBookComponent<?>)(Object)this);
		cir.setReturnValue(true);
	}

	@Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "RETURN"))
	private void RecipeBookComponent_mouseClicked_searchBox(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!persistentInventorySearch$selectOnFirstClick || searchBox == null || !searchBox.isFocused()) {
			return;
		}

		persistentInventorySearch$selectOnFirstClick = false;
		Util.selectAllText(searchBox);
	}
}
