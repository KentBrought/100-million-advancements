package dev.fieldnotes.mixin;

import dev.fieldnotes.Race;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class Home extends Screen {
  protected Home(Component title) {
    super(title);
  }

  @Inject(method = "init", at = @At("TAIL"))
  private void fn$home(CallbackInfo ci) {
    if (minecraft.isDemo()) return;
    int top = height / 4 + 48;
    // The Realms notification icons are drawn at the vanilla position of the third row, so the
    // rows above the new button stay where they are and only the ones below it move down.
    for (var child : children()) {
      if (child instanceof AbstractWidget w
          && w.getHeight() == 20
          && Math.abs(w.getX() + w.getWidth() / 2 - width / 2) <= 120
          && w.getY() >= top + 72) {
        w.setY(w.getY() + 24);
      }
    }
    addRenderableWidget(
        Button.builder(
                Component.literal(dev.fieldnotes.Lang.ui("Advancement Race")), b -> minecraft.gui.setScreen(new Race(this)))
            .bounds(width / 2 - 100, top + 72, 200, 20)
            .build());
  }
}
