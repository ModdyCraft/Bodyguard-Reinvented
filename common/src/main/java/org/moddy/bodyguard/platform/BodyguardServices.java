package org.moddy.bodyguard.platform;

import java.util.ServiceLoader;

public final class BodyguardServices {

    public static final BodyguardPlatform PLATFORM = load(BodyguardPlatform.class);

    private BodyguardServices() {
    }

    private static <T> T load(Class<T> serviceClass) {
        return ServiceLoader.load(serviceClass, serviceClass.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Failed to load Bodyguard platform service for " + serviceClass.getName()
                ));
    }
}
