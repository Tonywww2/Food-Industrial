package com.tonywww.foodindustrial.platform.dev;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
//? if forge {
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import java.util.Collection;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
*///?}
//? if neoforge && <26.1 {
/*import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;
import java.util.Collection;
*///?}
//? if >=26.1 {
/*import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}
//? if >=26.4 {
/*import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
*///?}
//? if <26.1 {
import com.tonywww.foodindustrial.platform.compat.create.CreateTransmission;
//?}

/**
 * GameTests (D9, 2026-12-15, user: written for the T2 lines of I42 and the automation of I41, run on every node in the
 * cloud). Business code declares each test during mod construction ({@link #register}); this class hands them to the
 * node's test framework: up to 1.21.1 a test generator registered through the loader's event (vanilla's {@code TestFunction}),
 * from 26.1 a test function in the built-in registry and a test instance (vanilla's data-driven tests, 1.21.5).
 * <p>
 * Every test runs in the same empty area of {@link #AREA_X} × {@link #AREA_Y} × {@link #AREA_Z} blocks, which the test
 * server places underground in its world: there is rock above the area and no sky light (measured on 1.20.1 in I56: more
 * than 30 blocks of rock, sky light 0), so a test that needs the open sky has to stand in for the sky check. The area's
 * structure template is made in code when a server is about to start (no structure file in
 * the jar); a {@code /reload} drops it until the next start. The run tasks are {@code runGameTestServer} of each node
 * (CONVENTIONS §7); the server exits with the number of failed tests.
 */
public final class PlatformGameTests {
    /** Width of the test area (x). */
    public static final int AREA_X = 9;
    /** Height of the test area (y). */
    public static final int AREA_Y = 8;
    /** Depth of the test area (z). */
    public static final int AREA_Z = 9;
    /** Path of the area's structure template. */
    private static final String AREA = "gametest_area";

    private record Test(String name, int maxTicks, Consumer<GameTestContext> body) {
    }

    private static final List<Test> TESTS = new ArrayList<>();

    private PlatformGameTests() {
    }

    /**
     * Declares a test (during mod construction): {@code name} is a path such as {@code i42/forming_line}, {@code maxTicks}
     * the time it may take; {@code body} runs once when the test starts and schedules the rest.
     */
    public static void register(String name, int maxTicks, Consumer<GameTestContext> body) {
        TESTS.add(new Test(name, maxTicks, body));
    }

    /**
     * Places a Create creative motor at {@code pos} that turns the block below it at {@code rpm}; {@code false} where Create
     * is not installed (and on 26.1, which has no Create).
     */
    public static boolean placeCreativeMotor(ServerLevel level, BlockPos pos, int rpm) {
        //? if <26.1 {
        if (Platform.isModLoaded("create")) {
            CreateTransmission.placeTestMotor(level, pos, rpm);
            return true;
        }
        //?}
        return false;
    }

    /** Called by the loader entrypoint. */
    public static void bind(IEventBus modBus) {
        modBus.addListener(PlatformGameTests::registerTests);
        //? if >=26.1 {
        /*modBus.addListener(PlatformGameTests::registerFunctions);
        *///?}
        //? if forge {
        MinecraftForge.EVENT_BUS.addListener(PlatformGameTests::aboutToStart);
        //?} else {
        /*NeoForge.EVENT_BUS.addListener(PlatformGameTests::aboutToStart);
        *///?}
    }

    private static void run(Test test, GameTestHelper helper) {
        test.body().accept(new GameTestContext(helper));
    }

    /** The empty structure template of the test area, made when a server starts (only when tests are declared). */
    private static void aboutToStart(ServerAboutToStartEvent event) {
        if (TESTS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        CompoundTag tag = new CompoundTag();
        ListTag size = new ListTag();
        size.add(IntTag.valueOf(AREA_X));
        size.add(IntTag.valueOf(AREA_Y));
        size.add(IntTag.valueOf(AREA_Z));
        tag.put("size", size);
        tag.put("palette", new ListTag());
        tag.put("blocks", new ListTag());
        tag.put("entities", new ListTag());
        //? if >=26.4 {
        /*server.getStructureTemplateManager().store(PlatformIdentifier.id(AREA),
            StructureTemplate.load(server.registryAccess().lookupOrThrow(Registries.BLOCK), tag));
        *///?} else {
        server.getStructureManager().getOrCreate(PlatformIdentifier.id(AREA)).load(server.registryAccess().lookupOrThrow(Registries.BLOCK), tag);
        //?}
        ModInfo.LOGGER.info("GameTest area {}x{}x{} ready for {} tests", AREA_X, AREA_Y, AREA_Z, TESTS.size());
    }

    //? if <26.1 {
    /** Test names up to 1.21.1: {@code foodindustrial.i42.forming_line} (the {@code /test} command reads no slashes). */
    private static String testName(Test test) {
        return ModInfo.MOD_ID + "." + test.name().replace('/', '.');
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        try {
            event.register(Generator.class.getMethod("tests"));
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The test generator vanilla calls when it collects the tests. */
    public static final class Generator {
        @GameTestGenerator
        public static Collection<TestFunction> tests() {
            List<TestFunction> functions = new ArrayList<>(TESTS.size());
            String structure = PlatformIdentifier.id(AREA).toString();
            for (Test test : TESTS) {
                functions.add(new TestFunction(ModInfo.MOD_ID, testName(test), structure, Rotation.NONE, test.maxTicks(), 0L, true,
                    helper -> run(test, helper)));
            }
            return functions;
        }
    }
    //?} else {
    /*/^* The test functions, in the built-in registry (26.1). ^/
    private static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (Test test : TESTS) {
                helper.register(PlatformIdentifier.id(test.name()), gameTest -> run(test, gameTest));
            }
        });
    }

    /^* The test instances and their (empty) environment (26.1). ^/
    private static void registerTests(RegisterGameTestsEvent event) {
        if (TESTS.isEmpty()) {
            return;
        }
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(PlatformIdentifier.id("gametest"));
        for (Test test : TESTS) {
            var id = PlatformIdentifier.id(test.name());
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(environment, PlatformIdentifier.id(AREA), test.maxTicks(), 0, true)));
        }
    }
    *///?}
}
