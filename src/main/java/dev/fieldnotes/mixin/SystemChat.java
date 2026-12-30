package dev.fieldnotes.mixin;

import dev.fieldnotes.ChatText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Translates the data pack's tellraw messages as the client reads them. */
@Mixin(ClientboundSystemChatPacket.class)
abstract class SystemChat {
  @Inject(method = "content", at = @At("RETURN"), cancellable = true)
  private void fn$translate(CallbackInfoReturnable<Component> ci) {
    Component message = ci.getReturnValue();
    Component local = ChatText.translate(message);
    if (local != message) ci.setReturnValue(local);
  }
}
