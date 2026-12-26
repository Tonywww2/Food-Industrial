package fi.trailer.mixin;

import com.tonywww.foodindustrial.core.machine.display.MachineDisplay;
import com.tonywww.foodindustrial.core.machine.display.client.ImmersiveDisplay;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.platform.client.PlatformPanels.Panel;
import fi.trailer.Held;
import java.util.Map;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The panels of the immersive display in a replay: no answer of the server gets lost. */
@Mixin(value = ImmersiveDisplay.class, remap = false)
public abstract class PanelMixin {
    @Shadow(remap = false)
    @Final
    private static Map<BlockPos, ?> SHOWN;

    @Shadow(remap = false)
    private static Panel panel(MachineBlockEntity machine, float partialTick, double cameraX, double cameraY, double cameraZ) {
        throw new AssertionError();
    }

    @Inject(method = "receive", at = @At("HEAD"), remap = false)
    private static void fitrailer$know(MachineDisplay.Reply reply, CallbackInfo info) {
        Held.know(reply, SHOWN, machine -> panel(machine, 0, 0, 0, 0));
    }
}
