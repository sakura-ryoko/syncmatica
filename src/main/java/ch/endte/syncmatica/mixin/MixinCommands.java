package ch.endte.syncmatica.mixin;

import ch.endte.syncmatica.command.SyncmaticaCommand;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class MixinCommands
{
    @Inject(method = "registerVanillaCommands", at = @At(value = "INVOKE",
                                                         target = "Lnet/minecraft/server/commands/WhitelistCommand;register(Lcom/mojang/brigadier/CommandDispatcher;)V",
                                                         shift = At.Shift.AFTER))
    private static void syncmatica_injectCommandsDedicated(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext context, CallbackInfo ci)
    {
        SyncmaticaCommand.INSTANCE.register(dispatcher, context, commandSelection);
    }

    @Inject(method = "registerVanillaCommands", at = @At(value = "INVOKE",
                                                         target = "Lnet/minecraft/server/commands/PublishCommand;register(Lcom/mojang/brigadier/CommandDispatcher;)V",
                                                         shift = At.Shift.AFTER))
    private static void syncmatica_injectCommandsIntegrated(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext context, CallbackInfo ci)
    {
        SyncmaticaCommand.INSTANCE.register(dispatcher, context, commandSelection);
    }
}
