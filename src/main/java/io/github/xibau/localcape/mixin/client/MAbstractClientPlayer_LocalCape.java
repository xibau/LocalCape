package io.github.xibau.localcape.mixin.client;

import io.github.xibau.localcape.client.LocalCapeClient;
import net.minecraft.client.Options;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(AbstractClientPlayer.class)
public abstract class MAbstractClientPlayer_LocalCape {
    @Unique
    private PlayerSkin localcape$originalSkin;
    @Unique
    private PlayerSkin localcape$localCapeSkin;
    @Unique
    private PlayerSkin.Patch localcape$appliedPatch;

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void localcape$useLocalCape(CallbackInfoReturnable<PlayerSkin> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.hasSingleplayerServer() || minecraft.player != (Object) this) {
            return;
        }

        PlayerSkin.Patch patch = LocalCapeClient.getLocalCapePatch(minecraft);
        if (patch == null) {
            return;
        }

        PlayerSkin original = cir.getReturnValue();
        if (original != this.localcape$originalSkin || patch != this.localcape$appliedPatch) {
            this.localcape$originalSkin = original;
            this.localcape$appliedPatch = patch;
            this.localcape$localCapeSkin = original.with(patch);
        }

        cir.setReturnValue(this.localcape$localCapeSkin);
    }
}

@Mixin(Minecraft.class)
abstract class MMinecraft_LocalCapeReload {
    @Inject(
            method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;",
            at = @At("RETURN")
    )
    private void localcape$reloadLocalCape(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        Minecraft minecraft = (Minecraft) (Object) this;
        cir.getReturnValue().thenRun(() -> minecraft.execute(() -> LocalCapeClient.reloadLocalCape(minecraft)));
    }
}

@Mixin(SkinCustomizationScreen.class)
abstract class MSkinCustomizationScreen_LocalCape extends OptionsSubScreen {
    protected MSkinCustomizationScreen_LocalCape(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void localcape$addCapeSelector(CallbackInfo ci) {
        List<String> capes = LocalCapeClient.getCapeNames();
        if (capes.isEmpty()) {
            Button selector = Button.builder(Component.translatable("options.localcape.empty"), button -> {}).build();
            selector.active = false;
            this.list.addBig(selector);
            return;
        }

        String selected = LocalCapeClient.getSelectedCape();
        if (!capes.contains(selected)) {
            selected = capes.getFirst();
            LocalCapeClient.selectCape(this.minecraft, selected);
        }

        this.list.addBig(CycleButton.builder(Component::literal, selected)
                .withValues(capes)
                .create(Component.translatable("options.localcape.cape"),
                        (button, cape) -> LocalCapeClient.selectCape(this.minecraft, cape)));
    }
}