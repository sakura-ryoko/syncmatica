package ch.endte.syncmatica.litematica.gui;

import java.util.List;
import java.util.function.Supplier;

import fi.dy.masa.malilib.gui.button.IButtonActionHandler;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.util.StringUtils;

public class BaseButtonType implements IButtonType
{
    private final String translatedKey;
    private final IButtonActionHandler listener;
    private final Supplier<Boolean> activeFunction;
    private final List<String> hoverString;

    public BaseButtonType(final String untranslatedKey, final Supplier<Boolean> activeFunction, final IButtonActionHandler listener, final List<String> hoverString)
    {
        translatedKey = StringUtils.translate(untranslatedKey);
        this.listener = listener;
        this.activeFunction = activeFunction;
        this.hoverString = hoverString;
    }

    public BaseButtonType(final String untranslatedKey, final Supplier<Boolean> activeFunction, final IButtonActionHandler listener)
    {
        this(untranslatedKey, activeFunction, listener, null);
    }

    @Override
    public String getTranslatedKey()
    {
        return this.translatedKey;
    }

    @Override
    public IButtonActionHandler getButtonListener()
    {
        return this.listener;
    }

    @Override
    public boolean isActive()
    {
        return this.activeFunction.get();
    }

    @Override
    public IGuiIcon getIcon()
    {
        return null;
    }

    @Override
    public List<String> getHoverStrings()
    {
        return this.hoverString;
    }
}
