package com.serilum.persistentinventorysearch.util;

import com.serilum.persistentinventorysearch.config.ConfigHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;

import java.util.List;

public class Util {
	public static void setKeptSearchQuery(EditBox searchBox, String searchQuery) {
		searchBox.setValue(searchQuery);

		if (ConfigHandler.selectKeptSearchQuery) {
			selectAllText(searchBox);
		}
	}

	public static void selectAllText(EditBox editBox) {
		editBox.moveCursorToEnd(false);
		editBox.setHighlightPos(0);
	}

	public static void selectTabWithCategory(TabNavigationBar tabBar, ExtendedRecipeBookCategory category) {
		List<Tab> tabs = tabBar.getTabs();

		for (int tabIndex = 0; tabIndex < tabs.size(); tabIndex++) {
			if (tabs.get(tabIndex) instanceof RecipeBookComponent.TabInfo tabInfo && tabInfo.category().equals(category)) {
				tabBar.selectTab(tabIndex, false);
				return;
			}
		}
	}

	public static void focusSearchBox(Minecraft minecraft, RecipeBookComponent<?> recipeBookComponent) {
		if (!recipeBookComponent.focusSearchBox()) {
			return;
		}

		Screen screen = minecraft.gui.screen();
		if (screen != null) {
			screen.setFocused(recipeBookComponent);
		}
	}
}
