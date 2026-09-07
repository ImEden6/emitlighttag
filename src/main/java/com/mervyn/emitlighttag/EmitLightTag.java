package com.mervyn.emitlighttag;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmitLightTag implements ModInitializer {
	public static final String MOD_ID = "emitlighttag";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Emit Light Tag initialized - c:emits_light will be populated once the block/item registries bind tags");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
