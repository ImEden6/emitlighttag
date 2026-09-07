package com.mervyn.emitlighttag.tag;

import java.util.ArrayList;
import java.util.List;

import com.mervyn.emitlighttag.EmitLightTag;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class EmitsLightScan {
	public static final TagKey<Block> BLOCK_TAG = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "emits_light"));
	public static final TagKey<Item> ITEM_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "emits_light"));

	private static volatile List<Holder<Block>> blockHolders;
	private static volatile List<Holder<Item>> itemHolders;

	private EmitsLightScan() {
	}

	// Registries.BLOCK/ITEM are static, Java-only registries in vanilla 1.21.1, so a
	// one-time scan cached forever is safe - no block can appear after the first bindTags call.
	@SuppressWarnings("deprecation") // Item.byBlock is Mojang-deprecated but has no replacement
	public static synchronized void ensureScanned() {
		if (blockHolders != null) {
			return;
		}

		List<Holder<Block>> blocks = new ArrayList<>();
		List<Holder<Item>> items = new ArrayList<>();

		for (Block block : BuiltInRegistries.BLOCK) {
			try {
				boolean emitsLight = false;
				for (BlockState state : block.getStateDefinition().getPossibleStates()) {
					// hasDynamicLightEmission() is a NeoForge-only extension: some blocks compute
					// light from position/block-entity context via getLightEmission(BlockGetter, BlockPos)
					// instead of a static per-state value, which a state-only scan can't evaluate -
					// tag them unconditionally, same "any reachable light-emitting condition" policy.
					if (state.getLightEmission() > 0 || state.hasDynamicLightEmission()) {
						emitsLight = true;
						break;
					}
				}
				if (!emitsLight) {
					continue;
				}

				blocks.add(BuiltInRegistries.BLOCK.wrapAsHolder(block));

				Item item = Item.byBlock(block);
				if (item != Items.AIR) {
					items.add(BuiltInRegistries.ITEM.wrapAsHolder(item));
				}
			} catch (Exception e) {
				// A single mod's buggy Block/lightLevel lambda must not take down tag binding
				// for every registry in the game - skip it and keep scanning the rest.
				EmitLightTag.LOGGER.warn(
					"Skipping {} during emits_light scan - threw while checking light emission",
					BuiltInRegistries.BLOCK.getKey(block), e);
			}
		}

		blockHolders = List.copyOf(blocks);
		itemHolders = List.copyOf(items);

		EmitLightTag.LOGGER.info(
			"Scanned {} registered blocks: {} emit light ({} have an item form)",
			BuiltInRegistries.BLOCK.size(), blockHolders.size(), itemHolders.size());
	}

	public static List<Holder<Block>> blockHolders() {
		return blockHolders;
	}

	public static List<Holder<Item>> itemHolders() {
		return itemHolders;
	}
}
