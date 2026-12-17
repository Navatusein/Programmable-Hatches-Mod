package reobf.proghatches.main.mixin.mixins;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import gregtech.api.interfaces.IConfigurationCircuitSupport;
import gregtech.api.interfaces.INonConsumedItemDisplay;
import gregtech.api.interfaces.IPhysicalCircuitDisplay;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.metatileentity.CommonBaseMetaTileEntity;
import gregtech.api.util.GTUtility;

/**
 * GT draws the circuit slot of a machine as {@code getIntegratedCircuit(damage)} in AE2's "Send to interface" panel.
 * A programming circuit or programming cover can put any item into that slot - an extruder shape, a lens - and its
 * damage turned into a circuit number crashes the client in ItemIntegratedCircuit.getIconFromDamage. Show such an
 * item as itself instead.
 */
@Mixin(value = CommonBaseMetaTileEntity.class, remap = false)
public abstract class MixinProgrammedConfigIcons {

    @Inject(method = "getMachineConfigIcons", at = @At("HEAD"), cancellable = true, require = 1)
    private void proghatches$programmedConfigIcons(CallbackInfoReturnable<List<ItemStack>> cir) {
        CommonBaseMetaTileEntity self = (CommonBaseMetaTileEntity) (Object) this;
        IConfigurationCircuitSupport ccs = self.getConfigurationCircuitSupport();
        if (ccs == null || !ccs.allowSelectCircuit()) return;
        ItemStack configured = self.getStackInSlot(ccs.getCircuitSlot());
        if (configured == null || GTUtility.isAnyIntegratedCircuit(configured)) return;

        List<ItemStack> icons = new ArrayList<>();
        icons.add(GTUtility.copyAmount(1, configured));
        IMetaTileEntity meta = self.getMetaTileEntity();
        if (meta instanceof IPhysicalCircuitDisplay provider) {
            for (int circuit : provider.getPhysicalCircuitNumbers()) {
                icons.add(GTUtility.getIntegratedCircuit(circuit));
            }
        }
        if (meta instanceof INonConsumedItemDisplay provider) {
            icons.addAll(provider.getNonConsumedInputDisplayItems());
        }
        cir.setReturnValue(icons);
    }
}
