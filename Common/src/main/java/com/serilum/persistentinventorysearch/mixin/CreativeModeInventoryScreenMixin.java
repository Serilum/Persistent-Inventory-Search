package com.serilum.persistentinventorysearch.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.serilum.persistentinventorysearch.config.ConfigHandler;
import com.serilum.persistentinventorysearch.util.Util;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;

@Mixin(value = CreativeModeInventoryScreen.class, priority = 1001)
public abstract class CreativeModeInventoryScreenMixin {
	@Shadow private static CreativeModeTab selectedTab;
	@Shadow private EditBox searchBox;
	@Shadow private float scrollOffs;
	@Shadow protected abstract void refreshSearchResults();

	@Unique private static String persistentInventorySearch$searchQuery = "";
	@Unique private static final HashMap<CreativeModeTab, Float> persistentInventorySearch$tabScrolls = new HashMap<>();
	@Unique private boolean persistentInventorySearch$isInitialising = false;

	@Inject(method = "init()V", at = @At(value = "HEAD"))
	private void CreativeModeInventoryScreen_init_head(CallbackInfo ci) {
		persistentInventorySearch$isInitialising = true;
	}

	@Inject(method = "init()V", at = @At(value = "TAIL"))
	private void CreativeModeInventoryScreen_init(CallbackInfo ci) {
		persistentInventorySearch$isInitialising = false;

		if (searchBox == null) {
			return;
		}

		if (persistentInventorySearch$isSearchTabSelected()) {
			if (persistentInventorySearch$shouldRestoreSearchQuery()) {
				Util.setKeptSearchQuery(searchBox, persistentInventorySearch$searchQuery);
				refreshSearchResults();
			}
			persistentInventorySearch$restoreTabScroll();
		}
	}

	@Inject(method = "removed()V", at = @At(value = "HEAD"))
	private void CreativeModeInventoryScreen_removed(CallbackInfo ci) {
		persistentInventorySearch$rememberTabScroll();
	}

	@Inject(method = "keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At(value = "HEAD"))
	public void CreativeModeInventoryScreen_keyReleased(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
		if (searchBox.isFocused() && searchBox.isVisible()) {
			persistentInventorySearch$searchQuery = searchBox.getValue();
		}
	}

	@Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At(value = "HEAD"), cancellable = true)
	public void CreativeModeInventoryScreen_mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!ConfigHandler.rightClickClearsSearch || event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
			return;
		}

		if (!persistentInventorySearch$isSearchTabSelected() || !searchBox.isMouseOver(event.x(), event.y())) {
			return;
		}

		searchBox.setValue("");
		persistentInventorySearch$searchQuery = "";
		refreshSearchResults();
		cir.setReturnValue(true);
	}

	@Inject(method = "selectTab(Lnet/minecraft/world/item/CreativeModeTab;)V", at = @At(value = "HEAD"))
	private void selectTab_head(CreativeModeTab tab, CallbackInfo ci) {
		persistentInventorySearch$rememberTabScroll();
	}

	@Inject(method = "selectTab(Lnet/minecraft/world/item/CreativeModeTab;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;refreshSearchResults()V"))
	private void selectTab(CreativeModeTab p_98561_, CallbackInfo ci) {
		if (persistentInventorySearch$isSearchTabSelected()) {
			if (persistentInventorySearch$shouldRestoreSearchQuery()) {
				Util.setKeptSearchQuery(searchBox, persistentInventorySearch$searchQuery);
			}
		}
	}

	@Inject(method = "selectTab(Lnet/minecraft/world/item/CreativeModeTab;)V", at = @At(value = "TAIL"))
	private void selectTab_tail(CreativeModeTab tab, CallbackInfo ci) {
		persistentInventorySearch$restoreTabScroll();
	}

	@Unique
	private static boolean persistentInventorySearch$isSearchTabSelected() {
		return selectedTab.getType().equals(CreativeModeTab.Type.SEARCH);
	}

	@Unique
	private static boolean persistentInventorySearch$shouldRestoreSearchQuery() {
		return ConfigHandler.keepSearchQuery && !persistentInventorySearch$searchQuery.isEmpty();
	}

	@Unique
	private void persistentInventorySearch$rememberTabScroll() {
		if (persistentInventorySearch$isInitialising) {
			return;
		}

		persistentInventorySearch$tabScrolls.put(selectedTab, scrollOffs);
	}

	@Unique
	private void persistentInventorySearch$restoreTabScroll() {
		if (!persistentInventorySearch$shouldRestoreTabScroll()) {
			return;
		}

		Float tabScroll = persistentInventorySearch$tabScrolls.get(selectedTab);
		if (tabScroll == null) {
			return;
		}

		scrollOffs = tabScroll;
		((CreativeModeInventoryScreen)(Object)this).getMenu().scrollTo(scrollOffs);
	}

	@Unique
	private boolean persistentInventorySearch$shouldRestoreTabScroll() {
		if (persistentInventorySearch$isSearchTabSelected()) {
			return ConfigHandler.keepSearchTabScrollPosition && searchBox.getValue().equals(persistentInventorySearch$searchQuery);
		}

		return ConfigHandler.keepOtherTabsScrollPosition;
	}
}
