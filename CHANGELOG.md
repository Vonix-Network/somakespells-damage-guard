# Changelog

All notable changes to this project are documented here. Format follows Keep a Changelog; this project uses semantic versioning.

## [1.0.0] - 2026-12-16

### Added

- `ElementalAuxiliaryRecursionMixin`: cancels nested `ElementalAttributeDamageHandler.applyAuxiliaryDamages` calls while the same server thread is already inside the auxiliary damage pass.
- `BloodCutRecursionMixin`: cancels nested `BloodCutEffect.onLivingHurt` calls for the same attacker entity while the outer handler is still running.
- Per-server-thread re-entry state with a server-tick-end cleanup backstop for exceptional exits.
- Exact SomakeSpells 1.0.9 compatibility metadata (`[1.0.9,1.0.10)`) and SHA-256 pinning of the inspected host JAR during build.

### Fixed

- Server `StackOverflowError` in the server tick loop caused by the SomakeSpells 1.0.9 Blood Cut and elemental auxiliary damage paths re-entering each other without a depth limit.

### Compatibility

- Minecraft `1.20.1`, Forge `47.4.20`, Java 17 build lane.
- Tested on a minimal Forge 1.20.1-47.4.20 dedicated server boot with SomakeSpells 1.0.9 and required dependencies; both mixins applied with no injection errors.
- Deployed on Linggango and True Chaos Linggango on 2026-12-16.
