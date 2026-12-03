/**
 * Recipes of the food additives, one class per GB 2760 function class (appendix D: acidity regulators to other
 * additives), the nutrients split into vitamins, minerals and other nutrients as GB 14880 groups them. A class holds
 * the routes of its additives as the additive lists describe them (additives/03, 13, 14, 15, 17), with the
 * intermediates written along a route; {@code Refining} holds the optional food-grade refining of the fifth batch's
 * products. Quantities follow the balanced equations of additives/04 with 1 portion = 1 item = 1,000 mB; amounts of
 * natural raw materials, times, purities and collapsed steps are game settings (additives/04 §实现约定). Entry:
 * {@code Additives}.
 */
package com.tonywww.foodindustrial.content.recipes.additive;
