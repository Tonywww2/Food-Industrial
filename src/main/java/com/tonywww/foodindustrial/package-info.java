/**
 * The mod's wiring, in the outer layer (module {@code entry} of the layer table): {@code FoodIndustrial.init()} starts
 * the catalogues of the layers, {@code core.Core}, {@code content.Content} and {@code compat.Compat}, and in
 * development the test content; the loader calls it from {@code platform.ModEntrypoint}. The packages below make the
 * four layers: {@code platform} (adaptation), {@code core} (framework), {@code content}, and the outer {@code compat}
 * and {@code dev}. ARCHITECTURE.md is the map.
 */
package com.tonywww.foodindustrial;
