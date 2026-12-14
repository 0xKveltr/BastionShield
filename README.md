# BastionShield

**Adaptive Minecraft Anti-DDoS Proxy** — a planned standalone proxy for modern Minecraft Java Edition servers (Paper / Purpur / Folia).

> **Status: Foundation only.** This repository contains a multi-module Java/Gradle scaffold, not a functional proxy or anti-DDoS service. Do not put it in front of a production server yet.

## Product decisions

- Target: **1,000 concurrent players per instance** (target only; unbenchmarked).
- Minecraft Java Edition **1.21+** initially.
- Both online-mode and offline-mode identities, with careful separation of accounts.
- Adaptive trust rating and attack-mode admission: previously verified players may reconnect, new players receive a localized refusal message.
- Embedded limbo planned: authentication, CAPTCHA, queue and fallback.
- SQLite, PostgreSQL and MySQL planned.
- Java/Netty L7 protection with an optional future Linux XDP/eBPF edge agent.
- Standalone with cluster-ready design, and a separate custom web control panel.
- No plugin API in the first phase.

See [the product specification](docs/BastionShield-SPEC.md) for user-approved decisions and proposed design details.

## Modules

| Module | Purpose | Status |
| --- | --- | --- |
| `bastion-bootstrap` | Application entry point | Placeholder main class |
| `bastion-core` | Runtime lifecycle and configuration | Scaffold |
| `bastion-network` | TCP/Netty transport | Scaffold |
| `bastion-protocol` | Minecraft protocol | Scaffold |
| `bastion-security` | Filtering, threat detection, trust | Scaffold |

## Build and run

Requires **JDK 25** and a compatible Gradle installation or Gradle Wrapper generated in IntelliJ IDEA.

```powershell
.\gradlew.bat build
.\gradlew.bat :bastion-bootstrap:run
```

The repository intentionally does not include unverified Gradle Wrapper binaries. If you have an IntelliJ-generated wrapper locally, retain its `gradlew`, `gradlew.bat` and `gradle/wrapper/` files when merging the scaffold. Alternatively, generate it using a compatible installed Gradle distribution.

## Security limitations

Application-level protections cannot prevent an attack that saturates the host's network link. Use upstream network DDoS mitigation for production deployments. No protection capability is claimed for this scaffold.

## Development

The primary branch is `main`. Work in feature branches and use pull requests. Documentation should distinguish approved product decisions from proposed implementations.
