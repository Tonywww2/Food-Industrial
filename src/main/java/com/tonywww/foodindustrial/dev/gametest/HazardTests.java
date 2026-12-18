package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.machine.mechanical.MechanicalMachines;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import com.tonywww.foodindustrial.platform.item.PlatformItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;

/**
 * GameTests of I56: venting toxic gases (machines/03 §4.1) and the drinking animation (foods/08 §1 rule 8). A stirred
 * reactor stands in the middle of the area with a gas in its first output tank; pigs without AI stand next to it (0.55
 * blocks from the block's centre) and 4 blocks away (3.55 blocks): chlorine (highly toxic, 5 blocks under a roof, 3 under
 * the open sky) reaches the far pig only under a roof.
 */
final class HazardTests {
    private static final int MACHINE_X = 4;
    private static final int MACHINE_Z = 4;
    /** Ticks the tests let the vent run where it must not harm (three settlements). */
    private static final int WATCH = 60;

    private HazardTests() {
    }

    static void register() {
        PlatformGameTests.register("i56/vent_chlorine", 200, context -> venting(context, "chlorine", true));
        PlatformGameTests.register("i56/vent_carbon_dioxide", 200, context -> venting(context, "carbon_dioxide", false));
        PlatformGameTests.register("i56/vent_range_under_roof", 100, context -> range(context, false));
        PlatformGameTests.register("i56/vent_range_open_sky", 100, context -> range(context, true));
        PlatformGameTests.register("i56/vent_config_off", 100, HazardTests::configOff);
        PlatformGameTests.register("i56/drink_animation", 20, HazardTests::drinks);
    }

    /** The reactor with {@code gas} filling its first output tank. */
    private static MachineBlockEntity reactor(GameTestContext context, String gas) {
        MachineBlockEntity machine = Rig.place(context, MechanicalMachines.STIRRED_REACTOR, context.pos(MACHINE_X, 0, MACHINE_Z), Direction.NORTH);
        var fluid = PlatformTags.fluid(Rig.NS + ":" + gas).orElseThrow(() -> context.fail("no fluid " + gas));
        machine.tanks().set(machine.tanks().inputs(), FluidAmount.of(fluid, machine.tanks().capacity()));
        return machine;
    }

    private static int vented(MachineBlockEntity machine) {
        return machine.tanks().get(machine.tanks().inputs()).amount();
    }

    private static boolean hurt(LivingEntity entity) {
        return entity.getHealth() < entity.getMaxHealth();
    }

    private static String health(LivingEntity near, LivingEntity far) {
        return "near pig " + near.getHealth() + ", far pig " + far.getHealth();
    }

    /**
     * Vents {@code gas} with the switch on "vent all" as in play (the machine's own ticks): with {@code harms} the pig next
     * to the reactor loses health; otherwise neither pig does in {@link #WATCH} ticks while the gas goes out.
     */
    private static void venting(GameTestContext context, String gas, boolean harms) {
        MachineBlockEntity machine = reactor(context, gas);
        LivingEntity near = context.spawnStill(EntityType.PIG, MACHINE_X + 1, 0, MACHINE_Z);
        LivingEntity far = context.spawnStill(EntityType.PIG, MACHINE_X + 4, 0, MACHINE_Z);
        int start = vented(machine);
        Steps steps = new Steps(context).idle(5).run(() -> {
            machine.setVent(machine.tanks().inputs(), VentMode.ALL);
            machine.wake();
        });
        if (harms) {
            steps.waitUntil("the pig next to the reactor is hurt", 60, () -> hurt(near), () -> health(near, far));
        } else {
            steps.idle(WATCH).run(() -> {
                context.check(vented(machine) < start, gas + " was not vented");
                context.check(!hurt(near) && !hurt(far), "venting " + gas + " hurt a pig: " + health(near, far));
            });
        }
        steps.start();
    }

    /**
     * Runs one batch that vents with the switch {@code [hazards] toxic_gas_venting} and the sky check swapped for
     * {@code enabled} and {@code openSky}, then puts both back and closes the switch, all in one action: the two are global,
     * and no other test runs a batch in between. The first toxic vent settles at once.
     */
    private static void ventOnce(MachineBlockEntity machine, boolean enabled, boolean openSky) {
        int tank = machine.tanks().inputs();
        machine.setVent(tank, VentMode.ALL);
        BooleanSupplier config = ToxicGas.swapSwitch(() -> enabled);
        BiPredicate<Level, BlockPos> sky = ToxicGas.swapSkyCheck((level, pos) -> openSky);
        try {
            machine.runBatches(1);
        } finally {
            ToxicGas.swapSwitch(config);
            ToxicGas.swapSkyCheck(sky);
            machine.setVent(tank, VentMode.OFF);
        }
    }

    /**
     * Chlorine reaches 5 blocks under a roof and 3 under the open sky (machines/03 §4.1): the pig 4 blocks away (3.55 from
     * the block's centre) is hurt only under the roof, the one next to the reactor in both. The test server puts the areas
     * underground, so the sky check is swapped for the batch.
     */
    private static void range(GameTestContext context, boolean openSky) {
        MachineBlockEntity machine = reactor(context, "chlorine");
        LivingEntity near = context.spawnStill(EntityType.PIG, MACHINE_X + 1, 0, MACHINE_Z);
        LivingEntity far = context.spawnStill(EntityType.PIG, MACHINE_X + 4, 0, MACHINE_Z);
        int start = vented(machine);
        new Steps(context).idle(5).run(() -> {
            ventOnce(machine, true, openSky);
            context.check(vented(machine) < start, "chlorine was not vented");
            context.check(hurt(near), "the pig next to the reactor was not hurt: " + health(near, far));
            context.check(hurt(far) != openSky, (openSky ? "under the open sky the pig 4 blocks away was hurt: "
                : "under a roof the pig 4 blocks away was not hurt: ") + health(near, far));
        }).start();
    }

    /** With {@code [hazards] toxic_gas_venting} off, chlorine goes out without harm, then and after. */
    private static void configOff(GameTestContext context) {
        MachineBlockEntity machine = reactor(context, "chlorine");
        LivingEntity near = context.spawnStill(EntityType.PIG, MACHINE_X + 1, 0, MACHINE_Z);
        int start = vented(machine);
        new Steps(context).idle(5).run(() -> {
            ventOnce(machine, false, false);
            context.check(vented(machine) < start, "chlorine was not vented");
        }).idle(30).run(() -> context.check(!hurt(near), "venting with the config off hurt the pig: " + near.getHealth())).start();
    }

    /** Beer in its glass bottle is drunk; instant coffee in its paper bag is still eaten (foods/08 §1 rule 8). */
    private static void drinks(GameTestContext context) {
        context.check(kind(context, "beer") == PlatformItems.ConsumeKind.DRINK, "beer is not drunk");
        context.check(kind(context, "instant_coffee") == PlatformItems.ConsumeKind.EAT, "instant coffee is not eaten");
        context.succeed();
    }

    private static PlatformItems.ConsumeKind kind(GameTestContext context, String id) {
        var item = FinishedFoods.item(id);
        if (item == null) {
            throw context.fail("no product " + id);
        }
        return PlatformItems.consumeKind(new ItemStack(item.get()));
    }
}
