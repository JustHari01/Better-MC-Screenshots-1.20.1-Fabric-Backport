package dev.gdlev.better_screenshots.client;

import java.io.File;
import java.io.IOException;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

// Only use the PNG confirmed by vanilla after the asynchronous write completes.
public final class SavedCapture {
    public static File resolve(File game, Component message) {
        if (!(message.getContents() instanceof TranslatableContents text)
                || !"screenshot.success".equals(text.getKey()) || text.getArgs().length != 1
                || !(text.getArgs()[0] instanceof Component link)) return null;
        ClickEvent click = link.getStyle().getClickEvent();
        if (click == null || click.getAction() != ClickEvent.Action.OPEN_FILE) return null;
        try {
            File file = new File(click.getValue()).getCanonicalFile();
            File dir = new File(game, "screenshots").getCanonicalFile();
            return file.isFile() && file.getName().endsWith(".png") && dir.equals(file.getParentFile()) ? file : null;
        } catch (IOException ignored) {
            return null;
        }
    }
}
