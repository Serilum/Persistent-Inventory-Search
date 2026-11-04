package com.serilum.persistentinventorysearch.config;

import com.natamus.collective.config.DuskConfig;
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

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
