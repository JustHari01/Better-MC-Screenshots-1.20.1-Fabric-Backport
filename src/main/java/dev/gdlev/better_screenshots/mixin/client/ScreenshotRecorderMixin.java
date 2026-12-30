package dev.gdlev.better_screenshots.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import dev.gdlev.better_screenshots.client.Better_screenshotsClient;
import dev.gdlev.better_screenshots.client.ScreenshotConfig;
import dev.gdlev.better_screenshots.client.ScreenshotPreviewRenderer;
import dev.gdlev.better_screenshots.client.ScreenshotUploader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

@Mixin(Screenshot.class)
public class ScreenshotRecorderMixin {
    @Inject(method = "grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private static void onSaveScreenshot(
            File gameDirectory,
            RenderTarget framebuffer,
            Consumer<Component> messageReceiver,
            CallbackInfo ci
    ) {
        if (framebuffer == null) return;

        Minecraft client = Minecraft.getInstance();
        ScreenshotConfig cfg   = ScreenshotConfig.get();

        final boolean fullscreenOpen = client.screen instanceof dev.gdlev.better_screenshots.client.ScreenshotFullscreenScreen;
        final String screenshotId = String.valueOf(System.nanoTime());

        NativeImage image = Screenshot.takeScreenshot(framebuffer);
        {
            boolean uploaderEnabled = cfg.uploadProvider != ScreenshotConfig.UploadProvider.DISABLED;
            boolean autoUploadEnabled = uploaderEnabled && cfg.uploadAutoUpload;

            if (!fullscreenOpen) {
                ScreenshotPreviewRenderer.setPreview(image);
                ScreenshotPreviewRenderer.prepareUploadIndicator(uploaderEnabled);
            } else {
                image.close();
            }

            Screenshot.grab(gameDirectory, null, framebuffer, message -> client.execute(() -> {
                File screenshotFile = dev.gdlev.better_screenshots.client.SavedCapture.resolve(gameDirectory, message);
                if (screenshotFile == null || cfg.chatNotification == ScreenshotConfig.ChatNotification.DEFAULT)
                    messageReceiver.accept(message);
                if (screenshotFile == null) return;
                String fileName = screenshotFile.getName();
                ScreenshotPreviewRenderer.registerFile(screenshotId, screenshotFile);

                if (autoUploadEnabled) {
                    ScreenshotUploader.uploadWithClientFeedback(screenshotFile, screenshotId, !fullscreenOpen);
                }

                if (cfg.chatNotification == ScreenshotConfig.ChatNotification.MODERN) {
                    final String finalFileName = fileName;

                    MutableComponent prefix = Component.literal("").withStyle(ChatFormatting.GRAY);

                    MutableComponent fileLink = Component.literal(finalFileName)
                            .withStyle(s -> s
                                    .withUnderlined(true)
                                    .withColor(ChatFormatting.GRAY)
                                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                                            Component.translatable("better_screenshots.chat.open_folder_hint")
                                                    .withStyle(ChatFormatting.DARK_GRAY)))
                                    .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, 
                                            new File(client.gameDirectory, "screenshots")
                                                    .getAbsolutePath())));

                    MutableComponent sep = Component.literal("  ").withStyle(ChatFormatting.DARK_GRAY);

                    MutableComponent previewBtn = Component.literal("[")
                            .withStyle(ChatFormatting.DARK_GRAY)
                            .append(Component.translatable("better_screenshots.chat.preview")
                                    .withStyle(s -> s
                                            .withColor(ChatFormatting.YELLOW)
                                            .withBold(false)
                                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                                                    Component.translatable("better_screenshots.chat.preview_hint")
                                                            .withStyle(ChatFormatting.DARK_GRAY)))
                                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, 
                                                    "/better_screenshots preview " + screenshotId))))
                            .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));

                    MutableComponent sep2 = Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY);

                    MutableComponent copyBtn = Component.literal("[")
                            .withStyle(ChatFormatting.DARK_GRAY)
                            .append(Component.translatable("better_screenshots.chat.copy")
                                    .withStyle(s -> s
                                            .withColor(ChatFormatting.GREEN)
                                            .withBold(false)
                                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                                                    Component.translatable("better_screenshots.chat.copy_hint")
                                                            .withStyle(ChatFormatting.DARK_GRAY)))
                                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, 
                                                    "/better_screenshots copy " + screenshotId))))
                            .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));

                    if (client.player != null) {
                        client.player.displayClientMessage(
                                prefix.append(fileLink).append(sep)
                                        .append(previewBtn).append(sep2).append(copyBtn), false);
                    }
                }
            }));

            client.execute(() -> {
                if (cfg.shutterSound == ScreenshotConfig.ShutterSound.NONE) return;
                net.minecraft.sounds.SoundEvent sound = switch (cfg.shutterSound) {
                    case SOFT    -> Better_screenshotsClient.SHUTTER_SOFT;
                    case CLASSIC -> Better_screenshotsClient.SHUTTER_CLASSIC;
                    default      -> null;
                };
                if (sound != null)
                    client.getSoundManager().play(
                            SimpleSoundInstance.forUI(sound, 1.0f));
            });
        }

        ci.cancel(); // cancel the original call (which would have displayed the default message)
    }
}
