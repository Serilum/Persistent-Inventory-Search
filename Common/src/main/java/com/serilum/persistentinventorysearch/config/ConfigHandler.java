package com.serilum.persistentinventorysearch.config;

import com.serilum.collective.config.DuskConfig;
import com.serilum.persistentinventorysearch.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry public static boolean keepSearchQuery = true;
	@Entry public static boolean selectKeptSearchQuery = true;
	@Entry public static boolean keepSearchTabScrollPosition = true;
	@Entry public static boolean keepOtherTabsScrollPosition = true;
	@Entry public static boolean keepRecipeBookSearchQuery = true;
	@Entry public static boolean keepRecipeBookTab = true;
	@Entry public static boolean focusRecipeBookSearchOnOpen = false;
	@Entry public static boolean rightClickClearsSearch = true;

	public static void initConfig() {
		configMetaData.put("keepSearchQuery", Arrays.asList(
			"Whether the creative search query is kept when switching tabs or closing the inventory."
		));
		configMetaData.put("selectKeptSearchQuery", Arrays.asList(
			"Whether the kept search query is selected, so typing a new search replaces it."
		));
		configMetaData.put("keepSearchTabScrollPosition", Arrays.asList(
			"Whether the search tab keeps its scroll position."
		));
		configMetaData.put("keepOtherTabsScrollPosition", Arrays.asList(
			"Whether the other creative tabs keep their scroll position."
		));
		configMetaData.put("keepRecipeBookSearchQuery", Arrays.asList(
			"Whether the recipe book search query is kept when closing the screen."
		));
		configMetaData.put("keepRecipeBookTab", Arrays.asList(
			"Whether the recipe book keeps its selected tab when closing the screen."
		));
		configMetaData.put("focusRecipeBookSearchOnOpen", Arrays.asList(
			"Whether the recipe book search box is focused when it opens. The inventory key then types into it instead of closing the screen."
		));
		configMetaData.put("rightClickClearsSearch", Arrays.asList(
			"Whether right-clicking the creative or recipe book search box clears it."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
