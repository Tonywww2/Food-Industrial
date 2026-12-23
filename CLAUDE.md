# Food Industrial

Stonecutter multi-version mod: 1.20.1 Forge 47.4.0 (default/active), 1.21.1 NeoForge 21.1.235, 26.1.2 NeoForge 26.1.2.109, 26.4.1 NeoForge 26.4.1.5-beta.

Follow the project conventions in @CONVENTIONS.md. The non-negotiable rules:

- Every Stonecutter condition (`//?`, `/*?`) and every loader import (`net.minecraftforge.*`, `net.neoforged.*`) lives only in `com.tonywww.foodindustrial.platform` (and its subpackages).
- Code outside `platform` uses only the stable APIs / helpers exposed by `platform`. If one is missing, add a semantic method to `platform` for all four nodes first, then call it.
- A `platform` subpackage has the name of the package it serves (`platform.machine` for `core.machine`); the rest of `platform` is the foundation.
- Structure (CONVENTIONS.md §12, map in ARCHITECTURE.md): four layers, dependencies only downward — foundation (`platform` foundation, `core` basics), framework (`core`, `api`), content (`content`), outer (`compat`, `dev`, entry). Content modules do not use each other. A module has its root, `client/` (client only), `data/` (data generation only) and `package-info.java`; each content module has one entry class named after it. A class past about 600 lines or needing section comments is split into parts (a guideline, not a limit).
- After touching `platform`, compile all four nodes (`:1.20.1-forge`, `:1.21.1-neoforge`, `:26.1.2-neoforge`, `:26.4.1-neoforge`); before committing, run the architecture test (`:1.20.1-forge:test --tests com.tonywww.foodindustrial.ArchitectureTest`, CONVENTIONS.md §7) and reset the active project to `1.20.1-forge`.
- When something is uncertain (API behaviour, vanilla or mod mechanics, numbers, design intent), do not guess or decide alone: gather evidence first, or ask the user and wait for a clear answer (CONVENTIONS.md §8).
- Recipe content: the design documents are the evidence. Cite a route by its number instead of repeating steps, ratios or process conditions, and do not look up outside technical sources for it. Build, platform and release work has no reason to open `docs/additives/` (CONVENTIONS.md §8.1).
- Player-facing text stays concise; detailed descriptions belong only in detail areas such as Shift tooltips, the GUI info panel, JEI info pages and the Patchouli book (CONVENTIONS.md §9, docs/text-standard.md).
- Communicate with the user in Chinese: replies, questions, progress and completion reports (CONVENTIONS.md §10).
