package ch.endte.syncmatica.litematica.gui;

import java.util.Collections;
import java.util.List;

import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.util.StringUtils;

public enum MainMenuButtonType implements IButtonType
{
    VIEW_SYNCMATICS("syncmatica.gui.button.view_syncmatics", Icons.SYNCMATICA),
//    MATERIAL_GATHERINGS("syncmatica.gui.button.material_gatherings"),
    ;

    private final String labelKey;
    private final Icons icon;

    MainMenuButtonType(final String labelKey, Icons icon)
    {
        this.labelKey = labelKey;
        this.icon = icon;
    }

    @Override
    public Icons getIcon()
    {
        return this.icon;
    }

    @Override
    public String getTranslatedKey()
    {
        return StringUtils.translate(this.labelKey);
    }

    @Override
    public List<String> getHoverStrings()
    {
        return Collections.emptyList();
    }

    @Override
    public IButtonActionHandler getButtonListener()
    {
        return null;
    }

    @Override
    public boolean isActive()
    {
        return false;
    }
}