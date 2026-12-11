package ch.endte.syncmatica.litematica.gui;

import net.minecraft.client.gui.screens.Screen;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;

public class ButtonListenerChangeMenu implements IButtonActionHandler
{
    private final MainMenuButtonType type;
    private final Screen parent;

    public ButtonListenerChangeMenu(final MainMenuButtonType type, final Screen parent)
    {
        this.type = type;
        this.parent = parent;
    }

    @Override
    public boolean handleAction(final ButtonBase button, final int mouseButton)
    {
        GuiBase gui = null;

        switch (type)
        {
//            case MATERIAL_GATHERINGS:
//                LogManager.getLogger().info("Opened Material Gatherings GUI - currently unsupported operation");
//                break;
            case VIEW_SYNCMATICS:
                gui = new GuiSyncmaticaServerPlacementList();
                break;
            default:
                break;
        }

        if (gui != null)
        {
            gui.setParent(this.parent);
            GuiBase.openGui(gui);
        }

        return true;
    }
}