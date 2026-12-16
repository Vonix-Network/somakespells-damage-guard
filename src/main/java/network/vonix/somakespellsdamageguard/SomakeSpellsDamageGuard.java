package network.vonix.somakespellsdamageguard;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-only companion for the SomakeSpells 1.0.9 Blood Cut / elemental
 * auxiliary damage recursion that crashes with StackOverflowError.
 */
@Mod(SomakeSpellsDamageGuard.MOD_ID)
@Mod.EventBusSubscriber(
        modid = SomakeSpellsDamageGuard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.DEDICATED_SERVER
)
public final class SomakeSpellsDamageGuard {
    public static final String MOD_ID = "somakespellsdamageguard";

    public SomakeSpellsDamageGuard() {
        // Mixins are registered by Forge metadata; no client code is loaded.
    }

    @SubscribeEvent
    public static void onServerTick(final TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            DamageRecursionState.clearCurrentThread();
        }
    }
}
