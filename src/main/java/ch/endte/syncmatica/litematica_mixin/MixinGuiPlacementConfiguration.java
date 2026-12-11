package ch.endte.syncmatica.litematica_mixin;

import ch.endte.syncmatica.Context;
import ch.endte.syncmatica.Feature;
import ch.endte.syncmatica.communication.ClientCommunicationManager;
import ch.endte.syncmatica.communication.ExchangeTarget;
import ch.endte.syncmatica.communication.exchange.ModifyExchangeClient;
import ch.endte.syncmatica.data.ServerPlacement;
import ch.endte.syncmatica.litematica.LitematicManager;
import ch.endte.syncmatica.litematica.ScreenHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.litematica.gui.GuiPlacementConfiguration;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;

@Mixin(GuiPlacementConfiguration.class)
public abstract class MixinGuiPlacementConfiguration extends GuiBase
{
	@Final @Shadow(remap = false) public SchematicPlacement placement;

	@Inject(method = "initGui", at = @At("TAIL"))
	private void syncmatica_onInitGui(final CallbackInfo info)
	{
		ScreenHelper.ifPresent(s -> s.setCurrentGui(this));
	}

	@WrapOperation(method = "createButtonOnOff",
	               at = @At(value = "INVOKE",
	                 target = "Lfi/dy/masa/litematica/gui/GuiPlacementConfiguration;addButton(Lfi/dy/masa/malilib/gui/button/ButtonBase;Lfi/dy/masa/malilib/gui/button/IButtonActionHandler;)Lfi/dy/masa/malilib/gui/button/ButtonBase;"
	        ),
	               remap = false
	)
	public ButtonBase initGui_lockButton(GuiPlacementConfiguration instance,
	                                     ButtonBase buttonBase,
	                                     IButtonActionHandler iButtonActionHandler,
	                                     Operation<ButtonBase> original)
	{
		if (((GuiPlacementConfiguration.ButtonListener) iButtonActionHandler).type() == GuiPlacementConfiguration.ButtonListener.Type.TOGGLE_LOCKED)
		{
			if (!LitematicManager.getInstance().isSyncmatic(this.placement))
			{
				return original.call(instance, buttonBase, iButtonActionHandler);
			}

//		final List<WidgetBase> buttons = ((IGuiBase) this).syncmatica$getWidgets();
//		final ButtonBase button = buttons.get(6); // unlock button

//		buttonBase.setActionListener((b, k) ->
//		                         {
//			                         if (this.placement.isLocked())
//			                         {
//                                         this.requestModification();
//			                         }
//			                         else
//			                         {
//                                         this.finishModification();
//			                         }
//
//                                     return false;
//		                         });

			IButtonActionHandler handler = (b, k) ->
			{
				if (this.placement.isLocked())
				{
					this.requestModification();
				}
				else
				{
					this.finishModification();
				}

				return true;
			};

			return original.call(instance, buttonBase, handler);
		}

		return original.call(instance, buttonBase, iButtonActionHandler);
	}

	@Unique
	private void requestModification()
	{
		final Context context = LitematicManager.getInstance().getActiveContext();
		final ExchangeTarget server = ((ClientCommunicationManager) context.getCommunicationManager()).getServer();
		final ServerPlacement serverPlacement = LitematicManager.getInstance().syncmaticFromSchematic(this.placement);

		if (!server.getFeatureSet().hasFeature(Feature.CORE_EX) && this.placement.isRegionPlacementModified())
		{
            this.addMessage(Message.MessageType.ERROR, "syncmatica.error.share_modified_subregions");
			return;
		}

		final ModifyExchangeClient modifyExchange = new ModifyExchangeClient(serverPlacement, server, context);
		context.getCommunicationManager().startExchange(modifyExchange);
	}

	@Unique
	private void finishModification()
	{
		final Context context = LitematicManager.getInstance().getActiveContext();
		final ExchangeTarget server = ((ClientCommunicationManager) context.getCommunicationManager()).getServer();

		if (!server.getFeatureSet().hasFeature(Feature.CORE_EX) && this.placement.isRegionPlacementModified())
		{
			this.addMessage(Message.MessageType.ERROR, "syncmatica.error.share_modified_subregions");
			return;
		}

		final ServerPlacement serverPlacement = LitematicManager.getInstance().syncmaticFromSchematic(this.placement);
		final ModifyExchangeClient modifyExchange = (ModifyExchangeClient) context.getCommunicationManager().getModifier(serverPlacement);

		if (modifyExchange != null)
		{
			modifyExchange.conclude();
		}
	}
}
