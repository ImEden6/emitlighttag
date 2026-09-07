# Emit Light Tag

A NeoForge mod for Minecraft 1.21.1 that generates a real `c:emits_light` block and item tag at runtime, covering every light-emitting block across whatever mods happen to be loaded.

This is the NeoForge port of the [Fabric version](https://github.com/ImEden6/emitlighttag). Type `#emits_light` into JEI's or EMI's search bar and you get every block that can light up your base. Neither mod needs any plugin code for this. The tag is a real vanilla tag, regenerated fresh every launch to match whatever's actually installed.

## How it works

Every registered block's possible states get checked for `getLightEmission() > 0` on first tag bind, plus `hasDynamicLightEmission()` for NeoForge blocks that compute light from position or block-entity context rather than a static per-state value. A block is tagged if any reachable state can emit light, so an unpowered redstone lamp still counts since it can light up.

That result gets injected into `c:emits_light` through a Mixin on `MappedRegistry#bindTags`, merging with (not replacing) whatever a datapack already defines for the same tag. No dependency on JEI or EMI is needed. Both already support generic tag search.

NeoForge has no first-class runtime tag-mutation API of its own, so this port reuses the Fabric side's Mixin approach almost unchanged. One real platform difference: NeoForge's `IBlockStateExtension` lets a block compute light from position or block-entity context instead of a fixed per-state value, so the scan also tags a block if any state's `hasDynamicLightEmission()` is true.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. Requires NeoForge 21.1.249+ on Minecraft 1.21.1.

## License

MIT. See [LICENSE](LICENSE) for this mod's code, [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt) for the NeoForge MDK template files this project was scaffolded from.
