package network.vonix.somakespellsdamageguard.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.somakespells.effect.blood.BloodCutEffect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import network.vonix.somakespellsdamageguard.DamageRecursionState;

/**
 * Stops the same Blood Cut effect holder from re-entering its LivingHurt
 * handler before the first invocation has returned. The outer Blood Cut hit
 * and unrelated attackers are unchanged.
 */
@Mixin(value = BloodCutEffect.class, remap = false)
public abstract class BloodCutRecursionMixin {
    @Inject(
            method = "onLivingHurt(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void vonix$guardBloodCutReentry(final LivingHurtEvent event, final CallbackInfo callback) {
        Entity sourceEntity = event.getSource().getEntity();
        if (sourceEntity instanceof LivingEntity attacker
                && !DamageRecursionState.enterBloodCut(attacker)) {
            callback.cancel();
        }
    }

    @Inject(
            method = "onLivingHurt(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At("RETURN"),
            remap = false,
            require = 1
    )
    private static void vonix$clearBloodCutReentry(final LivingHurtEvent event, final CallbackInfo callback) {
        Entity sourceEntity = event.getSource().getEntity();
        if (sourceEntity instanceof LivingEntity attacker) {
            DamageRecursionState.exitBloodCut(attacker);
        }
    }
}
