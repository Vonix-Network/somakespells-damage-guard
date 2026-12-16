# SomakeSpells Damage Guard

A server-side-only Forge 1.20.1 companion for **SomakeSpells 1.0.9** (`somakespells-1.0.9-1.20.1-fixaltar.jar`, CurseForge file `8977061`).

## Diagnosis

Two SomakeSpells 1.0.9 paths feed each other with no re-entry guard:

1. `ElementalAttributeDamageHandler.applyAuxiliaryDamages` is called from SomakeSpells' `LivingEntityDamageMixin` at the `RETURN` of `LivingEntity.hurt`. It applies elemental auxiliary damage by calling `LivingEntity.hurt` again.
2. `BloodCutEffect.onLivingHurt` is a `LivingHurtEvent` listener. For a non-spell hit by an entity with Blood Cut, it calls `irons_spellbooks` `DamageSources.applyDamage`, producing a new spell-damage `hurt`. That accepted hurt runs the auxiliary pass again.

With an attacker that has a Fire or Ice Damage attribute, the chain repeats
`hurt -> BloodCut spell damage -> hurt -> auxiliary damage -> hurt -> BloodCut ...`
until `StackOverflowError`. The three 2026-12-15 server crashes (`19:31:44`, `19:56:38`, and the Somake portion of `14:54:24`) are this same loop.

## Fix seam

- `ElementalAuxiliaryRecursionMixin` cancels a nested `applyAuxiliaryDamages` call while the same server thread is already inside that method.
- `BloodCutRecursionMixin` cancels a nested `BloodCutEffect.onLivingHurt` call for the same attacker entity while the outer call is still running.

Both guards are per-server-thread and cleared on server tick end as an exceptional-exit backstop. Outer Blood Cut hits, outer auxiliary damage, and unrelated attackers are unchanged.

## Compatibility

- Minecraft `1.20.1`, Forge `47.4.20`, Java build lane `17`
- SomakeSpells `1.0.9` — dependency range `[1.0.9,1.0.10)`; exact pinned host SHA-256 `3269f2855ca9a55ae9d13ff30f39bae44551e9e87fb6d0650000ec7959f93690`
- Server-side only; clients do not install this JAR
- Upstream note: SomakeSpells `1.1.0` (Nov 17, 2026) replaces the hurt-return element handler with a `LivingDamageEvent` handler carrying a `ThreadLocal` guard and per-tick dedupe, so its element path already fixes this; `BloodCutEffect` is byte-identical between `1.0.9` and `1.1.0`

## Download

- Release: https://github.com/Vonix-Network/somakespells-damage-guard/releases/tag/v1.0.0
- Artifact: `somakespellsdamageguard-1.0.0.jar`
- SHA-256: `894f6b22f74e070386740118faae4cfde77125615d62cc6a0322017431a3d578`
- Deployed and running on Linggango and True Chaos Linggango as of 2026-12-16.

## Build

```bash
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean build --no-daemon
```

Place the pinned host JARs in `libs/` first (see Compatibility); the build verifies their SHA-256 before compiling.

Primary artifact: `build/libs/somakespellsdamageguard-1.0.0.jar`.

## Verification status

- Host JAR SHA-256 and method descriptors verified against the pinned SomakeSpells jar.
- Minimal Forge 1.20.1-47.4.20 server boot with SomakeSpells 1.0.9, Iron's Spellbooks 3.16.3, and required dependencies reached `Done (12.1s)!`.
- Mixin debug log records `Mixing BloodCutRecursionMixin ... into com.somakespells.effect.blood.BloodCutEffect` and `Mixing ElementalAuxiliaryRecursionMixin ... into com.somakespells.event.ElementalAttributeDamageHandler` with no injection errors.
- No full-pack or player-driven gameplay reproduction has been run; deployment/live-server changes are separate owner-authorized steps.
