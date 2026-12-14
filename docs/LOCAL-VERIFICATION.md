# Local verification prototype

**Localhost only, one tester, not a security boundary.** Temporary Paper limbo and Minecraft Transfer (reconnect), not seamless server switching or embedded Limbo. No Netty yet; Java virtual-thread TCP relay. No real identity verification. The one-use 15-second grant is shared by all local clients; never expose this setup to other users. Do not run on production. All three processes must run as the same OS user on the same machine.

## Setup

Use Minecraft Java 1.21.4 client and two Paper 1.21.4 servers, JDK 25 for proxy and plugin (Paper must run on a JVM capable of loading Java 25 bytecode). Build with local Gradle wrapper or installed compatible Gradle:

    gradle build

Copy bastion-test-limbo/build/libs/bastion-test-limbo-0.1.0-SNAPSHOT.jar into the verification Paper server's plugins folder only.

Verification Paper server.properties:
    server-ip=127.0.0.1
    server-port=25566
    online-mode=false

Main Paper server.properties:
    server-ip=127.0.0.1
    server-port=25567
    online-mode=false
    accepts-transfers=true

Keep Velocity forwarding disabled on both servers for this transparent local relay. Accept the EULA and start both Paper servers. Run:

    gradle :bastion-bootstrap:run

Connect to 127.0.0.1:25565, enter /verify. Client reconnects to the same proxy with transfer intention; the proxy consumes the temporary grant and relays to port 25567. Ordinary reconnects return to limbo. No grant means a transfer connection is closed.

## Acceptance checks (manual, not yet executed)

- Normal connection enters verification Paper.
- /verify transfers to main Paper.
- Normal reconnect returns to verification Paper.
- Transfer without a fresh grant is rejected.
- Proxy binds only to loopback.

Future work: native Netty transport, embedded protocol limbo, authenticated identity-bound admission, secure backend forwarding, seamless switching, attack protection. Do not deploy this prototype publicly.
