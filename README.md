# Iris Leather Fix (NeoForge 1.21.1)

A minimal client-side NeoForge `1.21.1` Mixin mod that fixes vertical UV stripe corruption on leather armor when using **Iris Shaders** alongside mods/packs that bundle FancyPants-style core-shader armor atlases (such as **Stellarity**).

## Root Cause
Mods like `Stellarity` replace `assets/minecraft/textures/models/armor/leather_layer_1.png` and `leather_layer_2.png` with wide horizontal sprite sheets (`width > height * 2`) paired with a modified vanilla core shader (`rendertype_armor_cutout_no_cull`). When Iris shaders are enabled, Iris bypasses vanilla core shaders, causing `HumanoidModel` to map `0..1` UVs across the entire wide atlas and render vertical UV stripes on all leather armor.

## How It Works
`HumanoidArmorLayerMixin` intercepts `RenderType.armorCutoutNoCull` inside `HumanoidArmorLayer.renderModel(...)` for `leather_layer_*` textures, slices the first `2:1` frame (`height * 2` × `height`) into a `DynamicTexture`, and registers it with `TextureManager`.

## Requirements
- Minecraft `1.21.1`
- NeoForge `21.1+`
- Client-side only (no server installation needed)

## License
MIT
