/**
 * Foundation of the platform: client-only code. Client hooks, the HUD, panels beside blocks, block renderers, tooltip
 * rows and the drawing of screens ({@code gui}). Common code reaches it only behind {@code Platform.isPhysicalClient()}
 * (rule R3); the loader entrypoint starts it.
 */
package com.tonywww.foodindustrial.platform.client;
