
package id.digidaw.menu.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class DigidawMenuClient implements ClientModInitializer {

    private static KeyMapping openMenu;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("digidawmenu", "main")
            );

    @Override
    public void onInitializeClient() {

        // Register the server-to-client profile statistics payload.
        PayloadTypeRegistry.clientboundPlay().register(
                ProfileStatsPayload.TYPE, ProfileStatsPayload.CODEC
        );
        ClientPlayNetworking.registerGlobalReceiver(
                ProfileStatsPayload.TYPE,
                (payload, context) -> ProfileStatsData.update(payload)
        );
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                ProfileStatsData.clear()
        );

        // Automatically enable DigidawMenu resource pack
        ResourceLoader.registerBuiltinPack(
                Identifier.fromNamespaceAndPath("digidawmenu", "digidaw"),
                FabricLoader.getInstance()
                        .getModContainer("digidawmenu")
                        .orElseThrow(),
                PackActivationType.ALWAYS_ENABLED
        );

        // Register customizable keybind
        openMenu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key.digidawmenu.open",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_M,
                        CATEGORY
                )
        );

        // Open menu when assigned key is pressed
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new DigidawMenuScreen());
                }
            }
        });
    }
}
