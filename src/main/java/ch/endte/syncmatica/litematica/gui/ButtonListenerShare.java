package ch.endte.syncmatica.litematica.gui;

import ch.endte.syncmatica.Context;
import ch.endte.syncmatica.Feature;
import ch.endte.syncmatica.communication.ClientCommunicationManager;
import ch.endte.syncmatica.communication.ExchangeTarget;
import ch.endte.syncmatica.communication.exchange.ShareLitematicExchange;
import ch.endte.syncmatica.litematica.LitematicManager;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.util.input.InputUtils;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;

public class ButtonListenerShare implements IButtonActionHandler
{
    private final SchematicPlacement schematicPlacement;
    private final GuiBase messageDisplay;

    public ButtonListenerShare(final SchematicPlacement placement, final GuiBase messageDisplay)
    {
        this.schematicPlacement = placement;
        this.messageDisplay = messageDisplay;
    }

    @Override
    public boolean handleAction(final ButtonBase button, final int mouseButton)
    {
        if (LitematicManager.getInstance().isSyncmatic(schematicPlacement))
        {
            return false;
        }
        if (!InputUtils.isShiftDown())
        {
            this.messageDisplay.addMessage(Message.MessageType.ERROR, "syncmatica.error.share_without_shift");
            return false;
        }

        button.setEnabled(false);
        final Context con = LitematicManager.getInstance().getActiveContext();
        final ExchangeTarget server = ((ClientCommunicationManager) con.getCommunicationManager()).getServer();

        if (!server.getFeatureSet().hasFeature(Feature.CORE_EX) && schematicPlacement.isRegionPlacementModified())
        {
            this.messageDisplay.addMessage(Message.MessageType.ERROR, "syncmatica.error.share_modified_subregions");
            return false;
        }

        final ShareLitematicExchange ex = new ShareLitematicExchange(schematicPlacement, server, con);
        con.getCommunicationManager().startExchange(ex);

        return false;
    }
}
