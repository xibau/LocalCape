package io.github.xibau.localcape.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class LocalCapeClient {
    private static final String MOD_ID = "localcape";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Path CAPE_PATH = FabricLoader.getInstance().getGameDir()
            .resolve("capes")
            .resolve("cape.png");
    private static final Identifier CAPE_TEXTURE_ID = Identifier.fromNamespaceAndPath(MOD_ID, "local_cape");

    private static PlayerSkin.Patch localCapePatch;
    private static boolean loadAttempted;

    private LocalCapeClient() {
    }

    public static PlayerSkin.Patch getLocalCapePatch(Minecraft client) {
        if (!loadAttempted) {
            loadAttempted = true;
            loadLocalCape(client);
        }

        return localCapePatch;
    }

    public static void reloadLocalCape(Minecraft client) {
        client.getTextureManager().release(CAPE_TEXTURE_ID);
        localCapePatch = null;
        loadAttempted = true;
        loadLocalCape(client);
    }

    private static void loadLocalCape(Minecraft client) {
        if (!Files.isRegularFile(CAPE_PATH)) {
            LOGGER.warn("No local cape found at {}; using the vanilla cape", CAPE_PATH);
            return;
        }

        try (InputStream input = Files.newInputStream(CAPE_PATH)) {
            NativeImage image = NativeImage.read(input);
            DynamicTexture texture;

            try {
                texture = new DynamicTexture(() -> "Local cape", image);
            } catch (RuntimeException exception) {
                image.close();
                throw exception;
            }

            client.getTextureManager().register(CAPE_TEXTURE_ID, texture);

            ClientAsset.ResourceTexture cape = new ClientAsset.ResourceTexture(
                    CAPE_TEXTURE_ID,
                    CAPE_TEXTURE_ID
            );
            localCapePatch = new PlayerSkin.Patch(
                    Optional.empty(),
                    Optional.of(cape),
                    Optional.empty(),
                    Optional.empty()
            );

            LOGGER.info("Loaded local cape from {} ({}x{})", CAPE_PATH, image.getWidth(), image.getHeight());
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Unable to load local cape from {}", CAPE_PATH, exception);
        }
    }
}