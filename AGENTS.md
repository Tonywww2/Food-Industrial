# Food Industrial — agent instructions

Read and follow [CONVENTIONS.md](CONVENTIONS.md) before changing code.

- Stonecutter tree: `1.20.1-forge` (default/active, committed form), `1.21.1-neoforge`, `26.1.2-neoforge`, `26.4.1-neoforge`.
- Stonecutter conditions (`//?`, `/*?`) and loader imports (`net.minecraftforge.*`, `net.neoforged.*`) are allowed **only** in `com.tonywww.foodindustrial.platform` and its subpackages.
- Everything else calls the `platform` API / helpers. Missing API → add a semantic method to `platform` for all four nodes, then use it. A `platform` subpackage has the name of the package it serves.
- Structure (CONVENTIONS.md §12, ARCHITECTURE.md): four layers, dependencies only downward (`platform` foundation and `core` basics → `core`/`api` framework → `content` → `compat`, `dev`, entry); content modules do not use each other; module layout root / `client/` / `data/` / `package-info.java`, one entry class per content module; split a class past about 600 lines into parts (a guideline).
- Validate with `gradlew :1.20.1-forge:compileJava :1.21.1-neoforge:compileJava :26.1.2-neoforge:compileJava :26.4.1-neoforge:compileJava`, and before committing run the architecture test `gradlew :1.20.1-forge:test --tests com.tonywww.foodindustrial.ArchitectureTest` (layer rules R1–R5, CONVENTIONS.md §7).
- When something is uncertain (API behaviour, vanilla or mod mechanics, numbers, design intent), do not guess or decide alone: gather evidence first, or ask the user and wait for a clear answer (CONVENTIONS.md §8).
- Recipe content: the design documents are the evidence. Cite a route by its number instead of repeating steps, ratios or process conditions, and do not look up outside technical sources for it. Build, platform and release work has no reason to open `docs/additives/` (CONVENTIONS.md §8.1).
- Player-facing text stays concise; detailed descriptions belong only in detail areas such as Shift tooltips, the GUI info panel, JEI info pages and the Patchouli book (CONVENTIONS.md §9, docs/text-standard.md).
