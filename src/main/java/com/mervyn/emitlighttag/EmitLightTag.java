package com.mervyn.emitlighttag;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(EmitLightTag.MODID)
public class EmitLightTag {
	public static final String MODID = "emitlighttag";
	public static final Logger LOGGER = LogUtils.getLogger();

	public EmitLightTag(IEventBus modEventBus, ModContainer modContainer) {
		LOGGER.info("Emit Light Tag initialized - c:emits_light will be populated once the block/item registries bind tags");
	}
}
