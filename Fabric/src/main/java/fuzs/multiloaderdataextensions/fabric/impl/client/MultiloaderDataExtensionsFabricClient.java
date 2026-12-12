package fuzs.multiloaderdataextensions.fabric.impl.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import fuzs.multiloaderdataextensions.fabric.impl.registries.datamaps.DataMapSyncHelper;
import fuzs.multiloaderdataextensions.fabric.neoforge.client.registries.ClientRegistryManager;
import fuzs.multiloaderdataextensions.fabric.neoforge.network.payload.KnownRegistryDataMapsPayload;
import fuzs.multiloaderdataextensions.fabric.neoforge.network.payload.RegistryDataMapSyncPayload;

public class MultiloaderDataExtensionsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        registerNetworkMessages();
        registerEventHandlers();
    }

    private static void registerNetworkMessages() {
        ClientConfigurationNetworking.registerGlobalReceiver(KnownRegistryDataMapsPayload.TYPE,
                ClientRegistryManager::handleKnownDataMaps);
        ClientPlayNetworking.registerGlobalReceiver(RegistryDataMapSyncPayload.TYPE,
                ClientRegistryManager::handleDataMapSync);
    }

    private static void registerEventHandlers() {
        ClientConfigurationConnectionEvents.INIT.register((handler, client) -> DataMapSyncHelper.clearServerDataMapSupport());
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (!DataMapSyncHelper.consumeServerDataMapSupport()) {
                ClientRegistryManager.applyDataMapClientDefaults(handler.registryAccess());
            }
        });
    }
}
