package com.nouridin;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UsefulSpear implements ModInitializer {
	public static final String MOD_ID = "usefulspear";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[USEFUL SPEAR] Initialized - Spears are now ready for flight!");
	}
}