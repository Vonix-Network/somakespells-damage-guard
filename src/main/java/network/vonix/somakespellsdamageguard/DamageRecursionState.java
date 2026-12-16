package network.vonix.somakespellsdamageguard;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.world.entity.LivingEntity;

/**
 * Per-server-thread re-entry state for the two SomakeSpells 1.0.9 damage paths.
 *
 * <p>The auxiliary elemental pass must never run while another auxiliary pass
 * is already applying damage on the same thread. Blood Cut is guarded per
 * attacker entity so unrelated attackers are still allowed to resolve nested
 * damage events normally.</p>
 */
public final class DamageRecursionState {
    private static final ThreadLocal<Boolean> AUXILIARY_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Set<LivingEntity>> BLOOD_CUT_ATTACKERS =
            ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    private DamageRecursionState() {
    }

    public static boolean enterAuxiliary() {
        if (Boolean.TRUE.equals(AUXILIARY_ACTIVE.get())) {
            return false;
        }
        AUXILIARY_ACTIVE.set(Boolean.TRUE);
        return true;
    }

    public static void exitAuxiliary() {
        AUXILIARY_ACTIVE.set(Boolean.FALSE);
    }

    public static boolean enterBloodCut(final LivingEntity attacker) {
        if (attacker == null) {
            return false;
        }
        Set<LivingEntity> active = BLOOD_CUT_ATTACKERS.get();
        if (active.contains(attacker)) {
            return false;
        }
        active.add(attacker);
        return true;
    }

    public static void exitBloodCut(final LivingEntity attacker) {
        if (attacker == null) {
            return;
        }
        Set<LivingEntity> active = BLOOD_CUT_ATTACKERS.get();
        active.remove(attacker);
        if (active.isEmpty()) {
            BLOOD_CUT_ATTACKERS.remove();
        }
    }

    /** Exceptional-path backstop run at server tick end. */
    public static void clearCurrentThread() {
        AUXILIARY_ACTIVE.remove();
        BLOOD_CUT_ATTACKERS.remove();
    }
}
