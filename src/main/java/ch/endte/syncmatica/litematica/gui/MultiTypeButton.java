package ch.endte.syncmatica.litematica.gui;

import java.util.List;

import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionHandler;

// Not sure how to add Icon support to this without a problematic implementation
// Icon assumes final in its field - we cannot change the fact that the rendering probably
// executes based on this assumption
// for now I will leave the icons alone and pretend they don't exist
// actually upon reading the code there might not be a problem with this.
public class MultiTypeButton extends ButtonGeneric
{
    private final List<IButtonType> types;
    private IButtonType activeType;

    public MultiTypeButton(final int x, final int y, final boolean rightAligned, final List<IButtonType> types)
    {
        super(x, y, 1, 20, "");
        this.types = types;
        this.activeType = types.get(0);
        this.update();
        this.width = this.calculateWidth();

        if (rightAligned)
        {
            this.x -= this.width;
        }

        this.actionListener = new MultiTypeListener(this);
    }

    public void update()
    {
        this.updateType();
        this.displayString = this.activeType.getTranslatedKey();

        if (this.activeType.getHoverStrings() != null)
        {
            final List<String> hoverStrings = this.activeType.getHoverStrings();
            this.setHoverStrings(hoverStrings.toArray(new String[0]));
        }

        this.setEnabled(this.activeType.getButtonListener() != null);
    }

    private void updateType()
    {
        for (final IButtonType type : this.types)
        {
            if (type.isActive())
            {
                this.activeType = type;
                return;
            }
        }

        // default type is 0
        this.activeType = this.types.get(0);
    }

    public IButtonType getActiveType()
    {
        return this.activeType;
    }

    private int calculateWidth()
    {
        int wMax = -1;

        for (final IButtonType type : this.types)
        {
            final int wType = this.calculateWidth(type);

            if (wType > wMax)
            {
                wMax = wType;
            }
        }

        return wMax + 2;
    }

    private int calculateWidth(final IButtonType type)
    {
        int w = 0;

        if (type.getTranslatedKey() != null)
        {
            // is it really 30px?? need to check
            w += this.getStringWidth(type.getTranslatedKey()) + 10;
        }
        if (type.getIcon() != null)
        {
            w += type.getIcon().getWidth() + 8;
        }

        return w;
    }

    // gracefully ignored
    @Override
    public MultiTypeButton setActionListener(final IButtonActionHandler listener)
    {
        return this;
    }

    public static class MultiTypeListener implements IButtonActionHandler
    {
        private final MultiTypeButton button;

	    public MultiTypeListener(MultiTypeButton button)
	    {
            this.button = button;
	    }

	    @Override
        public boolean handleAction(final ButtonBase button, final int mouseButton)
        {
            this.button.update();

            if (this.button.activeType.getButtonListener() != null)
            {
                return this.button.activeType.getButtonListener().handleAction(button, mouseButton);
            }

            return false;
        }
    }
}
