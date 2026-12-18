package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuiLayoutTest {
    /** Layouts of machines/03 §3 that stress the automatic layout. */
    private static final IoLayout[] LAYOUTS = {
        IoLayout.of(1, 2, 0, 0).withUpgrades(2),                                   // M11
        IoLayout.of(3, 2, 6, 3).withCatalyst(1).withUpgrades(2).withModules(3),    // M14 (six input, three output tanks, I31)
        IoLayout.of(9, 2, 3, 1).withUpgrades(2).withModules(1).withAdditives(8),   // M21 (three input tanks, I31; nine inputs, I47.5)
        IoLayout.of(4, 2, 3, 1).withCatalyst(1).withFuel(1),                       // M03 (I47.5)
        IoLayout.of(4, 4, 0, 1).withFuel(1),                                       // M10
        IoLayout.of(0, 0, 2, 2).withCatalyst(1).withUpgrades(4),                   // M31
        IoLayout.of(1, 1, 2, 3).withCatalyst(1).withUpgrades(3),                   // M24
    };

    /** Layouts of machines/03 §3 that stress the automatic layout. */
    private static final IoLayout[] MORE = {
        IoLayout.of(2, 1, 3, 3).withCatalyst(1).withUpgrades(3),                   // M27 (two inputs, I56)
        IoLayout.of(2, 1, 3, 2).withCatalyst(2).withUpgrades(4),                   // M29
        IoLayout.of(0, 1, 2, 6).withUpgrades(3),                                   // M22
        IoLayout.of(2, 2, 2, 1),                                                   // M04 (no power)
        IoLayout.of(2, 2, 5, 2).withCatalyst(1).withUpgrades(3),                   // M23 (five input tanks, I31)
        IoLayout.of(2, 2, 1, 0).withCatalyst(2).withFuel(1),                       // M06 (a second catalyst slot, I53)
    };

    /** The hand-cranked ones of I47.5: the ingredient-step devices with nine inputs, and M50 with its coolant beside the bar. */
    private static final IoLayout[] CRANKED = {
        IoLayout.of(9, 2, 3, 1).withCatalyst(1).withAdditives(8),                  // M38
        IoLayout.of(9, 2, 3, 1).withAdditives(8),                                  // M41
        IoLayout.of(3, 2, 2, 0).withCatalyst(1).withFuel(2),                       // M50 (coolant in the fuel slots)
        IoLayout.of(4, 2, 2, 0).withCatalyst(1),                                   // M52
    };

    private static PowerKind power(IoLayout io) {
        for (IoLayout cranked : CRANKED) {
            if (io == cranked) {
                return PowerKind.MANUAL;
            }
        }
        return io.fuel() > 0 ? PowerKind.FUEL : io == MORE[3] ? PowerKind.NONE : PowerKind.ENERGY;
    }

    private static List<IoLayout> all() {
        List<IoLayout> all = new ArrayList<>(List.of(LAYOUTS));
        all.addAll(List.of(MORE));
        all.addAll(List.of(CRANKED));
        return all;
    }

    @Test
    void sideSlotsLeaveRoomForBothPanelsAtMinimumWidth() {
        assertTrue(GuiLayout.UPGRADES_WIDTH + GuiLayout.WIDTH + 4 * 12 + 3 * 2 + 2 * 5 <= 320);
        for (IoLayout io : all()) {
            GuiLayout layout = GuiLayout.of(io, power(io));
            for (int i = 0; i < io.itemSlots(); i++) {
                SlotRole role = io.roleOf(i);
                if (role == SlotRole.UPGRADE || role == SlotRole.MODULE || role == SlotRole.ADDITIVE) {
                    GuiLayout.Box slot = layout.slot(i);
                    assertTrue(slot.x() >= -GuiLayout.UPGRADES_WIDTH + 4);
                    assertTrue(slot.x() + slot.w() <= -4);
                }
            }
        }
    }

    @Test
    void outletSwitchesAreCentredAndClearTheStatusStrip() {
        for (IoLayout io : all()) {
            GuiLayout layout = GuiLayout.of(io, power(io));
            for (int i = io.fluidIn(); i < io.tanks(); i++) {
                GuiLayout.Box tank = layout.tank(i);
                GuiLayout.Box vent = layout.vent(i);
                assertEquals(tank.centerX(0), vent.centerX(0));
                assertTrue(vent.w() >= 6 && vent.w() <= tank.w());
                assertTrue(vent.y() > tank.y() + tank.h());
                assertTrue(vent.y() + vent.h() < layout.statusY());
            }
            assertTrue(layout.statusY() + 12 < layout.height() - GuiLayout.DRAWER);
        }
    }

    @Test
    void elementsStayInsideTheirZonesAndDoNotOverlap() {
        for (IoLayout io : all()) {
            GuiLayout layout = GuiLayout.of(io, power(io));
            List<GuiLayout.Box> boxes = new ArrayList<>();
            List<GuiLayout.ZoneKind> owners = new ArrayList<>();
            for (int i = 0; i < io.itemSlots(); i++) {
                SlotRole role = io.roleOf(i);
                GuiLayout.Box box = layout.slot(i);
                if (role == SlotRole.UPGRADE || role == SlotRole.MODULE || role == SlotRole.ADDITIVE) {
                    assertTrue(box.x() < 0 && box.x() + box.w() <= 0, io + " panel slot " + i);
                    continue;
                }
                boxes.add(box);
                owners.add(switch (role) {
                    case INPUT -> GuiLayout.ZoneKind.INPUTS;
                    case OUTPUT -> GuiLayout.ZoneKind.PRODUCTS;
                    case CATALYST -> GuiLayout.ZoneKind.PROCESSING;
                    default -> GuiLayout.ZoneKind.ENERGY;
                });
            }
            for (int i = 0; i < io.tanks(); i++) {
                GuiLayout.ZoneKind owner = i < io.fluidIn() ? GuiLayout.ZoneKind.INPUTS : GuiLayout.ZoneKind.PRODUCTS;
                boxes.add(layout.tank(i));
                owners.add(owner);
                if (layout.vent(i) != null) {
                    boxes.add(layout.vent(i));
                    owners.add(owner);
                }
                assertEquals(i >= io.fluidIn(), layout.vent(i) != null, io + " vent " + i);
            }
            boxes.add(layout.arrow());
            owners.add(GuiLayout.ZoneKind.PROCESSING);
            boxes.add(layout.purity());
            owners.add(GuiLayout.ZoneKind.PROCESSING);
            if (layout.energy() != null) {
                boxes.add(layout.energy());
                owners.add(GuiLayout.ZoneKind.ENERGY);
            }
            for (int i = 0; i < boxes.size(); i++) {
                GuiLayout.Box box = boxes.get(i);
                GuiLayout.Box frame = zone(layout, owners.get(i)).frame();
                int pad = layout.pad();
                assertTrue(box.x() >= frame.x() + pad && box.x() + box.w() <= frame.x() + frame.w() - pad
                    && box.y() >= frame.y() + pad && box.y() + box.h() <= frame.y() + frame.h() - pad, io + " " + owners.get(i) + " " + box);
            }
            for (int a = 0; a < boxes.size(); a++) {
                for (int b = a + 1; b < boxes.size(); b++) {
                    assertFalse(overlap(boxes.get(a), boxes.get(b)), io + " " + boxes.get(a) + " " + boxes.get(b));
                }
            }
            assertTrue(layout.statusY() >= layout.zones().get(0).frame().y() + layout.zones().get(0).frame().h() + 1, io.toString());
            assertTrue(layout.statusY() + 9 <= layout.inventoryLabelY(), io.toString());
        }
    }

    /** Zones in the order energy, inputs, processing, products, spanning the window without touching. */
    @Test
    void zonesSpanTheWindowInOrder() {
        for (IoLayout io : all()) {
            GuiLayout layout = GuiLayout.of(io, power(io));
            List<GuiLayout.Zone> zones = layout.zones();
            assertEquals(GuiLayout.AREA_LEFT, zones.get(0).frame().x(), io.toString());
            GuiLayout.Box last = zones.get(zones.size() - 1).frame();
            assertEquals(GuiLayout.AREA_RIGHT, last.x() + last.w(), io.toString());
            for (int i = 1; i < zones.size(); i++) {
                GuiLayout.Box a = zones.get(i - 1).frame();
                GuiLayout.Box b = zones.get(i).frame();
                assertTrue(zones.get(i - 1).kind().ordinal() < zones.get(i).kind().ordinal(), io.toString());
                assertEquals(a.x() + a.w() + layout.gap(), b.x(), io.toString());
                assertEquals(a.y(), b.y(), io + " frames share the top");
                assertEquals(a.h(), b.h(), io + " frames share the bottom");
            }
            assertEquals(power(io) != PowerKind.NONE, zones.get(0).kind() == GuiLayout.ZoneKind.ENERGY, io.toString());
        }
    }

    private static GuiLayout.Zone zone(GuiLayout layout, GuiLayout.ZoneKind kind) {
        return layout.zones().stream().filter(zone -> zone.kind() == kind).findFirst().orElseThrow(() -> new AssertionError("no zone " + kind));
    }

    @Test
    void rolesInSlotOrder() {
        IoLayout io = IoLayout.of(2, 2, 0, 0).withCatalyst(1).withFuel(1).withUpgrades(2).withModules(1);
        SlotRole[] expected = {SlotRole.INPUT, SlotRole.INPUT, SlotRole.OUTPUT, SlotRole.OUTPUT, SlotRole.CATALYST, SlotRole.FUEL,
            SlotRole.UPGRADE, SlotRole.UPGRADE, SlotRole.MODULE};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], io.roleOf(i));
        }
        assertEquals(4, io.start(SlotRole.CATALYST));
        assertEquals(8, io.start(SlotRole.MODULE));
    }

    @Test
    void sideScopesCountAsSettings() {
        SideConfig sides = new SideConfig();
        sides.setItemScope(SideConfig.Face.BOTTOM, SideConfig.OutputScope.BYPRODUCT);
        assertFalse(sides.isDefault());
        sides.setItemScope(SideConfig.Face.BOTTOM, SideConfig.OutputScope.ALL);
        assertTrue(sides.isDefault());
        sides.setFluidOutputTank(SideConfig.Face.BACK, 1);
        sides.setFluidInputTank(SideConfig.Face.LEFT, 2);
        SideConfig copy = new SideConfig();
        copy.copyFrom(sides);
        assertEquals(1, copy.fluidOutputTank(SideConfig.Face.BACK));
        assertEquals(2, copy.fluidInputTank(SideConfig.Face.LEFT));
        copy.clampTanks(2, 1);
        assertEquals(SideConfig.ALL_TANKS, copy.fluidOutputTank(SideConfig.Face.BACK));
        assertEquals(SideConfig.ALL_TANKS, copy.fluidInputTank(SideConfig.Face.LEFT));
        assertTrue(copy.isDefault());
    }

    private static boolean overlap(GuiLayout.Box a, GuiLayout.Box b) {
        return a.x() < b.x() + b.w() && b.x() < a.x() + a.w() && a.y() < b.y() + b.h() && b.y() < a.y() + a.h();
    }

    @Test
    void manualMachinesShowTheCrankPowerAsABar() {
        // M01 (I14): the hand crank's stored running time uses the energy bar
        GuiLayout layout = GuiLayout.of(IoLayout.of(1, 2, 1, 1), PowerKind.MANUAL);
        assertTrue(layout.energy() != null);
        assertTrue(layout.flame() == null);
        assertEquals(GuiLayout.ZoneKind.ENERGY, layout.zones().get(0).kind());
        GuiLayout room = GuiLayout.of(IoLayout.of(2, 2, 1, 0).withCatalyst(2).withFuel(1), PowerKind.NONE);  // M06 (C 2 from I53)
        assertTrue(room.flame() != null, "optional fuel (M06) still shows the flame and fuel slot");
    }

    @Test
    void controllerWindowsShowNoSlotsOrTanks() {
        // multiblock controllers (2026-11-10): items and fluids go through the ports
        IoLayout kiln = IoLayout.of(2, 3, 0, 2).withFuel(1);
        GuiLayout controller = GuiLayout.of(kiln, PowerKind.FUEL, true);
        for (int i = 0; i < kiln.itemSlots(); i++) {
            assertTrue(controller.slot(i).x() < 0, "slot " + i + " hidden");
        }
        for (int i = 0; i < kiln.tanks(); i++) {
            assertTrue(controller.tank(i).x() < 0, "tank " + i + " hidden");
            assertTrue(controller.vent(i) == null);
        }
        assertTrue(controller.flame() != null);
        assertEquals(List.of(GuiLayout.ZoneKind.ENERGY, GuiLayout.ZoneKind.PROCESSING),
            controller.zones().stream().map(GuiLayout.Zone::kind).toList());
        GuiLayout port = GuiLayout.of(kiln, PowerKind.FUEL);
        assertTrue(port.slot(kiln.start(SlotRole.FUEL)).x() > 0, "port windows keep the positions");
    }

    /** I47.5: nine inputs and three input tanks fit by closing up the zones; the normal spacing stays where it fits. */
    @Test
    void ingredientStepDevicesCloseUpTheZones() {
        for (IoLayout io : new IoLayout[]{LAYOUTS[2], CRANKED[0], CRANKED[1]}) {
            GuiLayout layout = GuiLayout.of(io, power(io));
            assertTrue(GuiLayout.fits(layout), io.toString());
            assertEquals(GuiLayout.COMPACT_PAD, layout.pad(), io.toString());
            assertEquals(GuiLayout.COMPACT_GAP, layout.gap(), io.toString());
            assertTrue(layout.tank(0).w() >= 8, io + " tanks no narrower than 8");
        }
        GuiLayout stove = GuiLayout.of(LAYOUTS[3], PowerKind.FUEL);
        assertEquals(GuiLayout.ZONE_PAD, stove.pad());
        assertEquals(GuiLayout.ZONE_GAP, stove.gap());
    }

    /** I47.5: M50's ice and salt slots sit beside the crank bar, inside the energy zone, without a flame. */
    @Test
    void coolantSlotsSitBesideTheBar() {
        IoLayout io = CRANKED[2];
        GuiLayout layout = GuiLayout.of(io, PowerKind.MANUAL);
        assertTrue(layout.energy() != null && layout.flame() == null);
        GuiLayout.Box energy = layout.energy();
        for (int i = 0; i < io.fuel(); i++) {
            GuiLayout.Box slot = layout.slot(io.start(SlotRole.FUEL) + i);
            assertTrue(slot.x() >= energy.x() + energy.w(), "coolant slot " + i + " right of the bar");
        }
    }
}
