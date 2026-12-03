package com.tonywww.foodindustrial;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the checker: table parsing, name translation, layer lookup, reference finding and one synthetic
 * violation of each rule. The sources here are built from {@link ArchitectureCheck#BASE} at run time, so the
 * package move script, which rewrites full class names in every file, leaves them alone.
 */
class ArchitectureCheckTest {
    private static final String BASE = ArchitectureCheck.BASE;

    private static final ArchitectureCheck.Layers LAYERS = ArchitectureCheck.Layers.parse(List.of(
        "# a comment",
        "layer 0 open foundation",
        "  platform        platform",
        "  platform.client platform.client..",
        "  core            core",
        "layer 1 open framework",
        "  machine         core.machine.. platform.machine",
        "layer 5a open content base",
        "  content.material content.material..",
        "layer 5b closed content modules",
        "  content.food    content.food.. platform.food",
        "  content.world   content.world..",
        "layer 5c open content recipes",
        "  content.recipes content.recipes..",
        "layer 6 open outer",
        "  compat          compat.. platform.compat..",
        "  entry           <root> platform.Entrypoint",
        "client-only platform.compat.viewer.."));

    /** Full package name of a relative one. */
    private static String pkg(String relative) {
        return relative.isEmpty() ? BASE : BASE + "." + relative;
    }

    /** A source file of class {@code name} (relative) with the given text after the package line. */
    private static Map.Entry<String, String> source(String name, String text) {
        String pkg = ArchitectureCheck.packageOf(name);
        String path = pkg(pkg).replace('.', '/') + "/" + ArchitectureCheck.simpleName(name) + ".java";
        return Map.entry(path, "package " + pkg(pkg) + ";\n\n" + text);
    }

    @SafeVarargs
    private static ArchitectureCheck.Result check(Map.Entry<String, String>... sources) {
        Map<String, String> files = new LinkedHashMap<>();
        for (Map.Entry<String, String> source : sources) {
            files.put(source.getKey(), source.getValue());
        }
        return ArchitectureCheck.check(ArchitectureCheck.scan(files, ArchitectureCheck.Moves.NONE), LAYERS);
    }

    private static List<String> lines(ArchitectureCheck.Result result) {
        return result.lines().stream().map(line -> line.replace('\t', ' ')).toList();
    }

    // ---- tables ------------------------------------------------------------------------------------

    @Test
    void moveTableTranslatesByClassThenByPackage() {
        ArchitectureCheck.Moves moves = ArchitectureCheck.Moves.parse(List.of(
            "# comment",
            "",
            "alpha\tcore.alpha",
            "alpha.Special\tcore.beta.Special",
            "alpha.inner\tcontent.inner"));
        assertEquals("core.alpha.Plain", moves.translate("alpha.Plain"));
        assertEquals("core.beta.Special", moves.translate("alpha.Special"));
        assertEquals("content.inner.Deep", moves.translate("alpha.inner.Deep"));
        assertEquals("gamma.Other", moves.translate("gamma.Other"));
        assertEquals("FoodIndustrial", moves.translate("FoodIndustrial"));
        assertEquals("alpha.Plain", ArchitectureCheck.Moves.NONE.translate("alpha.Plain"));
    }

    @Test
    void moveTableRejectsBrokenLines() {
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Moves.parse(List.of("alpha core.alpha")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Moves.parse(List.of("alpha.Old\tcore.New")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Moves.parse(List.of("alpha\tbeta", "alpha\tgamma")));
    }

    @Test
    void layerLookupTakesTheLongestPattern() {
        assertEquals("platform", LAYERS.moduleOf("platform").name());
        assertEquals("platform.client", LAYERS.moduleOf("platform.client.gui").name());
        assertEquals("machine", LAYERS.moduleOf("platform.machine").name());
        assertEquals("machine", LAYERS.moduleOf("core.machine.entity").name());
        assertEquals("core", LAYERS.moduleOf("core").name());
        assertEquals("compat", LAYERS.moduleOf("platform.compat.viewer").name());
        assertEquals("entry", LAYERS.moduleOf("").name());
        assertNull(LAYERS.moduleOf("core.unknown"), "a single-package pattern does not cover subpackages");
        assertNull(LAYERS.moduleOf("platform.food.deep"));
        assertEquals("entry", LAYERS.moduleOfClass("platform.Entrypoint").name(), "a class named in the table");
        assertEquals("platform", LAYERS.moduleOfClass("platform.Registry").name(), "the other classes of its package");
        assertEquals("entry", LAYERS.moduleOfClass("FoodIndustrial").name());
        assertTrue(LAYERS.isClient("content.food.client"));
        assertTrue(LAYERS.isClient("platform.compat.viewer.pages"));
        assertFalse(LAYERS.isClient("content.food"));
    }

    @Test
    void layerTableRejectsBrokenLines() {
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("core core")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("layer 0 half foundation")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("layer 0 open a", "x core", "y core")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("layer 0 open a", "x core.A", "y core core.A")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("layer 0 open a", "entry <root>", "layer 1 open b",
            "x core")), "the entry wiring belongs to the top layer");
    }

    @Test
    void repositoryLayerTableParses() {
        Path root = ArchitectureCheck.findRoot(Path.of(""));
        ArchitectureCheck.Layers layers = ArchitectureCheck.Layers.parse(ArchitectureCheck.readLines(root.resolve(ArchitectureCheck.LAYERS_FILE)));
        assertEquals("purity", layers.moduleOf("api.purity").name());
        assertEquals("machine", layers.moduleOf("platform.machine").name());
        assertEquals("content.world", layers.moduleOf("platform.world").name());
        assertEquals("content.world", layers.moduleOf("platform.world.client").name());
        assertEquals("compat", layers.moduleOf("platform.compat.jei").name());
        assertEquals("entry", layers.moduleOf("").name());
        assertEquals("entry", layers.moduleOfClass("platform.ModEntrypoint").name());
        assertEquals("platform", layers.moduleOfClass("platform.PlatformRegistry").name());
        assertEquals("core.catalogue", layers.moduleOfClass("core.Core").name());
        assertEquals("core", layers.moduleOfClass("core.ModInfo").name());
        assertEquals("content.catalogue", layers.moduleOfClass("content.Content").name());
        assertEquals("datagen", layers.moduleOf("core.datagen").name());
        assertTrue(layers.isDataGeneration("content.machine.workshop.data"));
        assertTrue(layers.isDataGeneration("core.machine.data"));
        assertFalse(layers.isDataGeneration("core.data"));
        assertFalse(layers.isDataGeneration("platform.data"));
        assertFalse(layers.isDataGeneration("core.datagen"));
        assertEquals(List.of("content.Content"), layers.dataWiring);
    }

    // ---- reading code ------------------------------------------------------------------------------

    @Test
    void codeDropsCommentsAndStringsButKeepsStonecutterCode() {
        String text = String.join("\n",
            "// line Foo",
            "/** doc Foo */",
            "/* block Foo */",
            "String s = \"Foo\";",
            "//? if forge {",
            "int a = 1;",
            "//?} else {",
            "/*import x.Bar; /^ escaped Foo ^/",
            "*///?}");
        String code = ArchitectureCheck.code(text);
        assertEquals(text.length(), code.length());
        assertFalse(code.contains("Foo"));
        assertTrue(code.contains("import x.Bar;"));
        assertTrue(code.contains("String s = \""));
    }

    @Test
    void referencesComeFromImportsFullNamesAndTheSamePackage() {
        ArchitectureCheck.Model model = ArchitectureCheck.scan(Map.ofEntries(
            source("core.A", "import " + pkg("core.machine") + ".B;\nimport static " + pkg("core.machine") + ".C.run;\n"
                + "class A { B b; void f() { run(); " + pkg("content.food") + ".D.go(); E.x(); }\n"
                + "/** {@link F} */ void g() { \"F\".length(); } }"),
            source("core.machine.B", "class B {}"),
            source("core.machine.C", "class C { static void run() {} }"),
            source("content.food.D", "class D { static void go() {} }"),
            source("core.E", "class E {}"),
            source("core.F", "class F {}"),
            source("core.G", "import " + pkg("core.machine") + ".B;\nclass G {}")), ArchitectureCheck.Moves.NONE);
        List<String> found = model.references.stream().map(r -> r.from() + " -> " + r.to()).sorted().toList();
        assertEquals(List.of("core.A -> content.food.D", "core.A -> core.E", "core.A -> core.machine.B", "core.A -> core.machine.C"), found);
        assertEquals(1, model.unusedImports.size(), "an import that the code never uses is no reference");
    }

    @Test
    void clientGuardIsRecognised() {
        String guarded = ArchitectureCheck.code("void f() {\n  if (Platform.isPhysicalClient()) {\n    X.bootstrap();\n  }\n}");
        assertTrue(ArchitectureCheck.guarded(guarded, guarded.indexOf("X.")));
        String expression = ArchitectureCheck.code("boolean f() { return Platform.isPhysicalClient() && X.down(); }");
        assertTrue(ArchitectureCheck.guarded(expression, expression.indexOf("X.")));
        String elseBranch = ArchitectureCheck.code("void f() { if (Platform.isPhysicalClient()) { a(); } else { X.run(); } }");
        assertFalse(ArchitectureCheck.guarded(elseBranch, elseBranch.indexOf("X.")));
        String either = ArchitectureCheck.code("void f() { if (Platform.isPhysicalClient() && a || b) { X.run(); } }");
        assertFalse(ArchitectureCheck.guarded(either, either.indexOf("X.")));
        String negated = ArchitectureCheck.code("void f() { if (!Platform.isPhysicalClient()) { X.run(); } }");
        assertFalse(ArchitectureCheck.guarded(negated, negated.indexOf("X.")));
    }

    // ---- one synthetic violation per rule ---------------------------------------------------------

    @Test
    void r1UpwardDependency() {
        ArchitectureCheck.Result result = check(
            source("core.machine.Machine", "import " + pkg("content.food") + ".Soup;\nclass Machine { Soup soup; }"),
            source("content.food.Soup", "class Soup {}"));
        assertEquals(List.of("R1 core.machine.Machine -> content.food.Soup"), lines(result));
        assertTrue(result.violations.get(0).why().startsWith("upward"));
    }

    @Test
    void r1ContentModulesStayApart() {
        ArchitectureCheck.Result result = check(
            source("content.food.Soup", "import " + pkg("content.world") + ".Well;\nimport " + pkg("content.material") + ".Salt;\n"
                + "class Soup { Well well; Salt salt; }"),
            source("content.world.Well", "class Well {}"),
            source("content.material.Salt", "import " + pkg("content.food") + ".Soup;\nclass Salt { Soup soup; }"),
            source("content.recipes.SoupRecipes", "import " + pkg("content.food") + ".Soup;\nimport " + pkg("content.world") + ".Well;\n"
                + "class SoupRecipes { Soup soup; Well well; }"));
        assertEquals(List.of("R1 content.food.Soup -> content.world.Well", "R1 content.material.Salt -> content.food.Soup"), lines(result));
        assertTrue(result.violations.get(0).why().startsWith("across"));
    }

    @Test
    void r1AllowedReferencesAcrossTheContentLayer() {
        List<String> lines = new ArrayList<>(List.of(
            "layer 0 open foundation",
            "  core            core",
            "layer 5b closed content modules",
            "  content.food    content.food..",
            "  content.world   content.world..",
            "layer 6 open outer",
            "  compat          compat..",
            "allow content.food.Soup -> content.world.Well    soup takes well water",
            "allow content.food.Stew -> content.world.Well    no such reference",
            "allow core.Base -> content.food.Soup             upward, never allowed"));
        ArchitectureCheck.Layers layers = ArchitectureCheck.Layers.parse(lines);
        assertEquals("soup takes well water", layers.allowances.get(0).reason());
        Map<String, String> files = new LinkedHashMap<>();
        for (Map.Entry<String, String> source : List.of(
            source("content.food.Soup", "import " + pkg("content.world") + ".Well;\nclass Soup { Well well; }"),
            source("content.food.Stew", "class Stew {}"),
            source("content.world.Well", "import " + pkg("content.food") + ".Soup;\nclass Well { Soup soup; }"),
            source("core.Base", "import " + pkg("content.food") + ".Soup;\nclass Base { Soup soup; }"))) {
            files.put(source.getKey(), source.getValue());
        }
        ArchitectureCheck.Result result = ArchitectureCheck.check(ArchitectureCheck.scan(files, ArchitectureCheck.Moves.NONE), layers);
        assertEquals(List.of("R1 content.world.Well -> content.food.Soup", "R1 core.Base -> content.food.Soup"), lines(result),
            "only the allowed direction of the one pair is lifted, and never an upward reference");
        List<String> stale = result.errors.stream().filter(error -> error.contains("allowance")).toList();
        assertEquals(2, stale.size(), String.join("\n", stale));
        assertTrue(stale.stream().anyMatch(error -> error.contains("content.food.Stew -> content.world.Well")));
        assertTrue(stale.stream().anyMatch(error -> error.contains("core.Base -> content.food.Soup")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("allow content.food.Soup content.world.Well reason")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("allow content.food.Soup -> content.world.Well")));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("allow content.food -> content.world.Well reason")));
    }

    @Test
    void r2EntryWiringUsesEverythingAndOnlyTheOuterLayerUsesIt() {
        ArchitectureCheck.Result result = check(
            source("FoodIndustrial", "import " + pkg("content.food") + ".Soup;\nclass FoodIndustrial { static void init() {} Soup soup; }"),
            source("platform.Entrypoint", "import " + pkg("content.food") + ".Soup;\nimport " + pkg("") + ".FoodIndustrial;\n"
                + "class Entrypoint { Soup soup; void f() { FoodIndustrial.init(); } }"),
            source("content.food.Soup", "class Soup {}"),
            source("compat.Bridge", "import " + pkg("") + ".FoodIndustrial;\nclass Bridge { void f() { FoodIndustrial.init(); } }"),
            source("platform.Registry", "import " + pkg("") + ".FoodIndustrial;\nclass Registry { void f() { FoodIndustrial.init(); } }"));
        assertEquals(List.of(), lines(result), "the wiring may use every layer");
        List<String> r2 = result.errors.stream().filter(error -> error.startsWith("R2")).toList();
        assertEquals(1, r2.size(), String.join("\n", r2));
        assertTrue(r2.get(0).contains("used by platform.Registry"), r2.get(0));
        assertEquals(List.of("compat.Bridge", "platform.Registry"), List.copyOf(result.entryUsers));
    }

    @Test
    void r3ClientCodeOnlyBehindTheGuard() {
        ArchitectureCheck.Result result = check(
            source("content.food.Soup", "class Soup { void f() {\n  if (Platform.isPhysicalClient()) {\n    "
                + pkg("content.food.client") + ".SoupClient.bootstrap();\n  }\n} }"),
            source("content.food.Stew", "import " + pkg("content.food.client") + ".SoupClient;\nclass Stew { void f() { SoupClient.bootstrap(); } }"),
            source("content.food.client.SoupClient", "class SoupClient { static void bootstrap() {} }"),
            source("platform.compat.viewer.Plugin", "import " + pkg("content.food.client") + ".SoupClient;\nclass Plugin { SoupClient c; }"));
        assertEquals(List.of("R3 content.food.Stew -> content.food.client.SoupClient"), lines(result));
    }

    @Test
    void r4VersionCodeOutsidePlatform() {
        ArchitectureCheck.Result result = check(
            source("core.Ids", "class Ids {\n//? if forge {\n  int a;\n//?}\n  Object id = ResourceLocation.parse(\"x\");\n}"),
            source("platform.Ids", "class Ids {\n//? if forge {\n  int a;\n//?}\n}"));
        List<String> r4 = result.errors.stream().filter(error -> error.startsWith("R4")).toList();
        assertEquals(3, r4.size(), String.join("\n", r4));
        assertTrue(r4.get(0).contains("core/Ids.java:4: //? if forge {"), r4.get(0));
    }

    @Test
    void r5DataGenerationOnlyFromItselfAndTheCatalogue() {
        ArchitectureCheck.Layers layers = ArchitectureCheck.Layers.parse(List.of(
            "layer 0 open foundation",
            "  core.data       core.data",
            "layer 5b closed content modules",
            "  content.food    content.food..",
            "layer 5c open content catalogue",
            "  content.catalogue content",
            "layer 6 open outer",
            "  compat          compat..",
            "data-wiring content.Catalogue compat.Unused",
            "not-data core.data"));
        assertTrue(layers.isDataGeneration("content.food.data"));
        assertTrue(layers.isDataGeneration("content.food.tool.data"));
        assertFalse(layers.isDataGeneration("core.data"), "declared not-data");
        assertFalse(layers.isDataGeneration("content.food.database"));
        Map<String, String> files = new LinkedHashMap<>();
        for (Map.Entry<String, String> source : List.of(
            source("content.food.data.SoupData", "import " + pkg("content.food") + ".Soup;\nclass SoupData { Soup soup; }"),
            source("content.food.data.StewData", "class StewData { SoupData data; }"),
            source("content.food.Soup", "import " + pkg("content.food.data") + ".SoupData;\nimport " + pkg("core.data") + ".Reader;\n"
                + "class Soup { SoupData data; Reader reader; }"),
            source("content.Catalogue", "import " + pkg("content.food.data") + ".SoupData;\nclass Catalogue { SoupData data; }"),
            source("core.data.Reader", "class Reader {}"))) {
            files.put(source.getKey(), source.getValue());
        }
        ArchitectureCheck.Result result = ArchitectureCheck.check(ArchitectureCheck.scan(files, ArchitectureCheck.Moves.NONE), layers);
        assertEquals(List.of(), lines(result));
        List<String> r5 = result.errors.stream().filter(error -> error.startsWith("R5")).toList();
        assertEquals(1, r5.size(), String.join("\n", r5));
        assertTrue(r5.get(0).contains("content.food.data.SoupData is used by content.food.Soup"), r5.get(0));
        assertEquals(List.of("content.Catalogue"), List.copyOf(result.dataWiringUsed));
        List<String> stale = result.errors.stream().filter(error -> error.contains("data-wiring class")).toList();
        assertEquals(1, stale.size(), String.join("\n", stale));
        assertTrue(stale.get(0).contains("compat.Unused"), stale.get(0));
        assertThrows(IllegalArgumentException.class, () -> ArchitectureCheck.Layers.parse(List.of("data-wiring content")));
    }

    @Test
    void layoutChecks() {
        Map<String, String> main = new LinkedHashMap<>();
        main.put("a/b/One.java", "package a.c;\nclass One {}");
        main.put("a/b/Two.java", "package a.b;\nclass Two {}\nclass One {}");
        Map<String, String> test = Map.of("a/b/Three.java", "package a.b;\nclass Three {}\nclass Two {}");
        List<String> problems = ArchitectureCheck.layout(Map.of("main", main, "test", test));
        assertEquals(2, problems.size(), String.join("\n", problems));
        assertTrue(problems.stream().anyMatch(p -> p.contains("declares package 'a.c'")));
        assertTrue(problems.stream().anyMatch(p -> p.contains("class a.b.Two is declared twice")));
    }

    @Test
    void unknownPackageFails() {
        ArchitectureCheck.Result result = check(source("nowhere.Lost", "class Lost {}"));
        assertEquals(1, result.errors.size());
        assertTrue(result.errors.get(0).contains("package nowhere"));
    }

    @Test
    void baselineOnlyShrinks() {
        ArchitectureCheck.Result result = check(
            source("core.machine.Machine", "import " + pkg("content.food") + ".Soup;\nclass Machine { Soup soup; }"),
            source("content.food.Soup", "class Soup {}"));
        assertEquals(List.of(), ArchitectureCheck.compare(result, List.of("R1\tcore.machine.Machine -> content.food.Soup")));
        List<String> fresh = ArchitectureCheck.compare(result, List.of());
        assertEquals(1, fresh.size());
        assertTrue(fresh.get(0).contains("ARCHITECTURE.md"));
        List<String> stale = ArchitectureCheck.compare(result, List.of("R1\tcore.machine.Machine -> content.food.Soup", "R1\tcore.Gone -> content.food.Soup"));
        assertEquals(1, stale.size());
        assertTrue(stale.get(0).startsWith("Baseline line no longer occurs"));
    }
}
