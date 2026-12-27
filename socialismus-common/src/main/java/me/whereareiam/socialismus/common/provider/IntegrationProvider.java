package me.whereareiam.socialismus.common.provider;

import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.integration.Integration;
import me.whereareiam.socialismus.registry.base.Registry;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Singleton
public class IntegrationProvider implements Provider<Set<Integration>>, Registry<Integration> {
    private final Set<Integration> integrations = new CopyOnWriteArraySet<>();

    @Override
    public void register(Integration integration) {
        integrations.add(integration);
    }

    @Override
    public void unregister(Integration integration) {
        integrations.remove(integration);
    }

    @Override
    public Set<Integration> get() {
        return integrations;
    }
}
