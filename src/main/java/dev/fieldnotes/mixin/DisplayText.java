package dev.fieldnotes.mixin;

import dev.fieldnotes.Lang;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Translates the data pack's literal titles and descriptions where the client shows them. */
@Mixin(DisplayInfo.class)
abstract class DisplayText {
  @Inject(method = {"title", "description"}, at = @At("RETURN"), cancellable = true)
  private void fn$translate(CallbackInfoReturnable<Component> ci) {
    // The server builds each advancement's chat name once, when the data loads. Leave that one in
    // English so the chat can be translated with the language selected when the message arrives.
    var mc = Minecraft.getInstance();
    if (mc == null || !mc.isSameThread()) return;
    String text = ci.getReturnValue().getString();
    String local = Lang.text(text);
    if (!local.equals(text)) ci.setReturnValue(Component.literal(local));
  }
}
