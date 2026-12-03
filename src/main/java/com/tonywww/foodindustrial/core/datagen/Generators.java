package com.tonywww.foodindustrial.core.datagen;

import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.function.Consumer;

/**
 * The registration point of the data generators: business code hands its generators to the data run
 * ({@link PlatformDatagen}) only here, and its checks of generated files too (except {@code core.text.TagNames}, which
 * lies below this package and records the tag files for the language files itself). The data run starts the
 * generators in the order they are added, then the ones added last.
 * <p>
 * The generators are listed in one table per layer, the {@code generators()} method of the layer's catalogue, which
 * the catalogue calls at the end of its {@code bootstrap()}; so they are added in this order:
 * <ol>
 * <li>{@code core.Core.generators()}: the framework's purity data and rules, and the language files, added last;</li>
 * <li>{@code content.Content.generators()}: the content modules' generators, from the modules' data packages, with the
 * framework's process recipes and machines and the platform's composter data map (NeoForge nodes) at their place;</li>
 * <li>{@code compat.Compat.generators()}: the Patchouli book.</li>
 * </ol>
 * The order is part of the output: it is the order of the data run's providers, and some generators read what an
 * earlier one wrote (the language files name every tag file). Change it only with a data run that leaves the
 * generated files and their {@code .cache} unchanged.
 */
public final class Generators {
    private Generators() {
    }

    /** Adds a generator; it runs once per data run, after the generators added before it. */
    public static void add(String name, Consumer<PlatformDatagen.Sink> generator) {
        PlatformDatagen.register(name, generator);
    }

    /** Adds a generator that runs after every generator of {@link #add}, so it sees what they wrote through their checks. */
    public static void addLast(String name, Consumer<PlatformDatagen.Sink> generator) {
        PlatformDatagen.registerLast(name, generator);
    }

    /** Adds a check that runs on every generated file of {@code kind}, from any generator; throwing fails the data run. */
    public static void check(PlatformDatagen.Kind kind, PlatformDatagen.Check check) {
        PlatformDatagen.addCheck(kind, check);
    }
}
