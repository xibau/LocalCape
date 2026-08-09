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
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

public final class LocalCapeClient {
    private static final String MOD_ID = "localcape";
    private static final String DEFAULT_CAPE = "cape.png";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Path CAPE_DIR = FabricLoader.getInstance().getGameDir().resolve("capes");
    private static final Path SELECTION_PATH = FabricLoader.getInstance().getConfigDir().resolve("localcape.txt");
    private static final Identifier CAPE_TEXTURE_ID = Identifier.fromNamespaceAndPath(MOD_ID, "local_cape");

    private static PlayerSkin.Patch localCapePatch;
    private static boolean loadAttempted;
    private static String selectedCape = loadSelectedCape();

    private LocalCapeClient() {
    }

    public static List<String> getCapeNames() {
        if (!Files.isDirectory(CAPE_DIR)) {
            return List.of();
        }

        try (Stream<Path> paths = Files.list(CAPE_DIR)) {
            return paths.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } catch (IOException exception) {
            LOGGER.error("Unable to list local capes in {}", CAPE_DIR, exception);
            return List.of();
        }
    }

    public static String getSelectedCape() {
        return selectedCape;
    }

    public static void selectCape(Minecraft client, String cape) {
        selectedCape = cape;

        try {
            Files.createDirectories(SELECTION_PATH.getParent());
            Files.writeString(SELECTION_PATH, cape);
        } catch (IOException exception) {
            LOGGER.error("Unable to save local cape selection to {}", SELECTION_PATH, exception);
        }

        reloadLocalCape(client);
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
        Path capePath = CAPE_DIR.resolve(selectedCape);
        if (!Files.isRegularFile(capePath)) {
            LOGGER.warn("No local cape found at {}; using the vanilla cape", capePath);
            return;
        }

        try (InputStream input = Files.newInputStream(capePath)) {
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

            LOGGER.info("Loaded local cape from {} ({}x{})", capePath, image.getWidth(), image.getHeight());
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Unable to load local cape from {}", capePath, exception);
        }
    }

    private static String loadSelectedCape() {
        if (!Files.isRegularFile(SELECTION_PATH)) {
            return DEFAULT_CAPE;
        }

        try {
            String cape = Files.readString(SELECTION_PATH).trim();
            return cape.isEmpty() ? DEFAULT_CAPE : Path.of(cape).getFileName().toString();
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Unable to read local cape selection from {}", SELECTION_PATH, exception);
            return DEFAULT_CAPE;
        }
    }
}