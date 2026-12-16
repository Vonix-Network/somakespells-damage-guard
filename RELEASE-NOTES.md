# SomakeSpells Damage Guard 1.0.0

Server-side companion fix for SomakeSpells 1.0.9 on Minecraft 1.20.1 / Forge 47.4.20.

**Fixed:**
- Server `StackOverflowError` in the server tick loop caused by SomakeSpells 1.0.9's Blood Cut and elemental auxiliary damage paths re-entering each other without a depth limit. The server crash logs showed the repeating cycle `LivingEntity.hurt -> BloodCutEffect.onLivingHurt -> Iron's Spellbooks DamageSources.applyDamage -> LivingEntity.hurt -> ElementalAttributeDamageHandler.applyAuxiliaryDamages -> LivingEntity.hurt`.

**How it works:**
- Cancels a nested `ElementalAttributeDamageHandler.applyAuxiliaryDamages` call while the same server thread is already inside the auxiliary damage pass.
- Cancels a nested `BloodCutEffect.onLivingHurt` call for the same attacker entity while the outer handler is still running.
- The outer Blood Cut hit, outer auxiliary damage, and unrelated attackers are unchanged. Re-entry state is cleared on server tick end as an exceptional-exit backstop.

**Install (server owners):**
1. Download `somakespellsdamageguard-1.0.0.jar` below.
2. Drop it in the server's `mods` folder.
3. Restart the server.

Server-side only; clients do not need this mod.

**Requires:** Minecraft 1.20.1 · Forge 47.4.20 · SomakeSpells 1.0.9 exactly (dependency range `[1.0.9,1.0.10)`) · Java 17 build lane.

**Deployed:** running on Linggango and True Chaos Linggango as of 2026-12-16; fresh boots verified after restart.

**SHA-256:** `894f6b22f74e070386740118faae4cfde77125615d62cc6a0322017431a3d578`
