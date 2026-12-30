package dev.fieldnotes;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class RaceShare extends Screen {
  private final RaceResults results;
  private final String text;
  private final String filename;
  private boolean copied;

  RaceShare(RaceResults results, String text, String filename, boolean copied) {
    super(Component.literal(Lang.ui("Share Race Results")));
    this.results = results;
    this.text = text;
    this.copied = copied;
    this.filename = filename;
  }

  private void button(String label, int y, Button.OnPress action) {
    addRenderableWidget(
        Button.builder(Component.literal(label), action)
            .bounds(width / 2 - 100, y, 200, 20)
            .build());
  }

  private void compose(String endpoint) {
    String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
    URI link = URI.create(endpoint + encoded);
    minecraft.gui.setScreen(
        new ConfirmLinkScreen(
            approved -> {
              if (approved) com.mojang.blaze3d.Blaze3D.openUri(link);
              minecraft.gui.setScreen(this);
            },
            Component.literal(Lang.ui("Open {0}?", link.getHost())),
            Component.literal(Lang.ui("Review your draft and paste the screenshot.")),
            link,
            Component.translatable("gui.cancel"),
            true));
  }

  @Override
  protected void init() {
    int y = height / 2 - 26;
    button(Lang.ui("Share on X"), y, b -> compose("https://twitter.com/intent/tweet?text="));
    button(Lang.ui("Share on Bluesky"), y + 22, b -> compose("https://bsky.app/intent/compose?text="));
    button(Lang.ui("Share on Reddit"), y + 44, b -> compose("https://www.reddit.com/submit?title="));
    button(
        Lang.ui("Copy Screenshot"),
        y + 66,
        b -> {
          copied = results.copyCard();
          b.setMessage(Component.literal(copied ? Lang.ui("Copied!") : Lang.ui("Retry Copy")));
        });
    if (filename != null)
      button(
          Lang.ui("Open Screenshots Folder"),
          y + 88,
          b ->
              com.mojang.blaze3d.Blaze3D.openUri(
                  new java.io.File(minecraft.gameDirectory, "screenshots").toURI()));
    button(Lang.ui("Back"), y + (filename == null ? 92 : 112), b -> onClose());
  }

  @Override
  public void onClose() {
    minecraft.gui.setScreen(results);
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor g) {
    super.extractRenderState(g);
    int x = width / 2, y = height / 2;
    g.centeredText(font, title, x, y - 110, 0xffffdd55);
    var lines = font.split(Component.literal(text), Math.min(width - 32, 270));
    int top = y - 77 - lines.size() * 6;
    for (var line : lines) {
      g.centeredText(font, line, x, top, -1);
      top += 12;
    }
    String paste =
        net.minecraft.util.Util.getPlatform() == net.minecraft.util.Util.OS.OSX
            ? "Cmd+V"
            : "Ctrl+V";
    g.centeredText(
        font,
        copied
            ? Lang.ui("Screenshot copied! Paste with {0}.", paste)
            : Lang.ui("Copy failed. Go back and save the screenshot."),
        x,
        y - 43,
        copied ? 0xff80ff80 : 0xffff8888);
  }
}
