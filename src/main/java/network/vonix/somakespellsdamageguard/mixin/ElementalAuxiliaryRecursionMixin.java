package network.vonix.somakespellsdamageguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.somakespells.event.ElementalAttributeDamageHandler;

import net.minecraft.world.entity.LivingEntity;
import network.vonix.somakespellsdamageguard.DamageRecursionState;

/**
 * Blocks re-entry into the elemental auxiliary damage pass while the pass is
 * already applying damage. On SomakeSpells 1.0.9 this pass is invoked from a
 * hurt() RETURN injection and applies damage through hurt() again, so any
 * nested accepted hurt re-enters this method with no depth limit.
 */
@Mixin(value = ElementalAttributeDamageHandler.class, remap = false)
public abstract class ElementalAuxiliaryRecursionMixin {
    @Inject(
            method = "applyAuxiliaryDamages(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void vonix$guardAuxiliaryReentry(final LivingEntity target, final LivingEntity attacker,
                                                    final CallbackInfo callback) {
        if (!DamageRecursionState.enterAuxiliary()) {
            callback.cancel();
        }
    }

    @Inject(
            method = "applyAuxiliaryDamages(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private static void vonix$clearAuxiliaryReentry(final LivingEntity target, final LivingEntity attacker,
                                                    final CallbackInfo callback) {
        DamageRecursionState.exitAuxiliary();
    }
}
