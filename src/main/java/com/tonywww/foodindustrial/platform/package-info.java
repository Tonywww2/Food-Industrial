/**
 * Version / loader compatibility layer.
 * <p>
 * This package tree is the only place allowed to contain Stonecutter conditions ({@code //?}),
 * loader imports ({@code net.minecraftforge.*}, {@code net.neoforged.*}) and Minecraft APIs whose
 * shape differs between the supported nodes (1.20.1 Forge; 1.21.1, 26.1.2 and 26.4.1 NeoForge).
 * Everything else in the mod calls the stable methods exposed here. See CONVENTIONS.md.
 * <p>
 * The root package (module {@code platform} of the foundation) holds registration, events, configuration, identifiers,
 * commands and random ticks; its loader entrypoint {@code ModEntrypoint} is the outer layer's wiring (module
 * {@code entry}). The subpackages named like a business package are that package's other half.
 */
package com.tonywww.foodindustrial.platform;
