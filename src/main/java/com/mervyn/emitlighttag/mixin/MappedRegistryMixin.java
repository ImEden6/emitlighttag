package com.mervyn.emitlighttag.mixin;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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

	@Inject(method = "bindTags", at = @At("HEAD"))
	@SuppressWarnings("unchecked")
	private void emitlighttag$mergeEmitsLight(Map<TagKey<T>, List<Holder<T>>> tags, CallbackInfo ci) {
		MappedRegistry<T> self = (MappedRegistry<T>) (Object) this;
		Object key = self.key();

		if (key == Registries.BLOCK) {
			EmitsLightScan.ensureScanned();
			emitlighttag$merge(tags, (TagKey<T>) (Object) EmitsLightScan.BLOCK_TAG,
				(List<Holder<T>>) (Object) EmitsLightScan.blockHolders());
		} else if (key == Registries.ITEM) {
			EmitsLightScan.ensureScanned();
			emitlighttag$merge(tags, (TagKey<T>) (Object) EmitsLightScan.ITEM_TAG,
				(List<Holder<T>>) (Object) EmitsLightScan.itemHolders());
		}
	}

	@Unique
	private void emitlighttag$merge(Map<TagKey<T>, List<Holder<T>>> tags, TagKey<T> tagKey, List<Holder<T>> ours) {
		List<Holder<T>> existing = tags.get(tagKey);
		LinkedHashSet<Holder<T>> merged = new LinkedHashSet<>();
		if (existing != null) {
			merged.addAll(existing);
		}
		merged.addAll(ours);
		tags.put(tagKey, List.copyOf(merged));
	}
}
