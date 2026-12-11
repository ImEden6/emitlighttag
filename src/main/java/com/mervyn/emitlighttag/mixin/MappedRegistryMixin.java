package com.mervyn.emitlighttag.mixin;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.mervyn.emitlighttag.tag.EmitsLightScan;

import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

// Fabric API 0.92.12+1.20.1 has no public API for runtime tag injection, so this mixes
// directly into the vanilla tag-binding method instead. Both the server-side datapack-reload
// path (ReloadableServerResources) and the client-side tag-sync path (ClientPacketListener)
// funnel through this one method, so one mixin covers both.
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {

	@ModifyVariable(method = "bindTags", at = @At("HEAD"), argsOnly = true)
	@SuppressWarnings("unchecked")
	private Map<TagKey<T>, List<Holder<T>>> emitlighttag$mergeEmitsLight(Map<TagKey<T>, List<Holder<T>>> tags) {
		MappedRegistry<T> self = (MappedRegistry<T>) (Object) this;
		Object key = self.key();

		if (key == Registries.BLOCK) {
			EmitsLightScan.ensureScanned();
			return emitlighttag$merge(tags, (TagKey<T>) (Object) EmitsLightScan.BLOCK_TAG,
				(List<Holder<T>>) (Object) EmitsLightScan.blockHolders());
		} else if (key == Registries.ITEM) {
			EmitsLightScan.ensureScanned();
			return emitlighttag$merge(tags, (TagKey<T>) (Object) EmitsLightScan.ITEM_TAG,
				(List<Holder<T>>) (Object) EmitsLightScan.itemHolders());
		}
		return tags;
	}

	@Unique
	private Map<TagKey<T>, List<Holder<T>>> emitlighttag$merge(Map<TagKey<T>, List<Holder<T>>> tags, TagKey<T> tagKey, List<Holder<T>> ours) {
		List<Holder<T>> existing = tags.get(tagKey);
		LinkedHashSet<Holder<T>> merged = new LinkedHashSet<>();
		if (existing != null) {
			merged.addAll(existing);
		}
		merged.addAll(ours);
		Map<TagKey<T>, List<Holder<T>>> copy = new HashMap<>(tags);
		copy.put(tagKey, List.copyOf(merged));
		return copy;
	}
}
