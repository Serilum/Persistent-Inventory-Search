package com.serilum.persistentinventorysearch.util;

import com.serilum.persistentinventorysearch.config.ConfigHandler;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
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

	public static RecipeBookTabButton getVisibleTabButton(List<RecipeBookTabButton> tabButtons, ExtendedRecipeBookCategory category) {
		for (RecipeBookTabButton tabButton : tabButtons) {
			if (tabButton.visible && tabButton.getCategory().equals(category)) {
				return tabButton;
			}
		}

		return null;
	}
}
