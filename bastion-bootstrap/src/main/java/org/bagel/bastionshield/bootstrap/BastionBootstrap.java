package org.bagel.bastionshield.bootstrap;

import org.bagel.bastionshield.network.LocalProxy;

public final class BastionBootstrap {
    private BastionBootstrap() {}
    public static void main(String[] args) throws java.io.IOException {
        new LocalProxy().run();
    }
}
