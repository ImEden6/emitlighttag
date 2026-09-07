# Emit Light Tag

A Fabric mod for Minecraft 1.20.1 that generates a real `c:emits_light` block and item tag at runtime, covering every light-emitting block across whatever mods happen to be loaded.

Type `#emits_light` into JEI's or EMI's search bar and you get every block that can light up your base. Neither mod needs any plugin code for this. The tag is a real vanilla tag, regenerated fresh every launch to match whatever's actually installed.

## How it works

Every registered block's possible states get checked for `getLightEmission() > 0` on first tag bind. A block is tagged if any reachable state can emit light, so an unpowered redstone lamp still counts since it can light up.

That result gets injected into `c:emits_light` through a Mixin on `MappedRegistry#bindTags`, merging with (not replacing) whatever a datapack already defines for the same tag. No dependency on JEI or EMI is needed. Both already support generic tag search.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. Requires Fabric Loader 0.15.0+ and Fabric API.

## License

MIT. See [LICENSE](LICENSE).
