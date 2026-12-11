package ch.endte.syncmatica.litematica.gui;

import ch.endte.syncmatica.Reference;

import net.minecraft.resources.Identifier;

import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.render.GuiContext;

public enum Icons implements IGuiIcon
{
	SYNCMATICA             (1,  1, 14, 14),
	;

	// Textures are offset by 14 (right) for some reason; and then offset another 14 while button is hovered
	public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "textures/gui/gui_widgets.png");

	private final int u;
	private final int v;
	private final int w;
	private final int h;

	Icons(int u, int v, int w, int h)
	{
		this.u = u;
		this.v = v;
		this.w = w;
		this.h = h;
	}

	@Override
	public int getWidth()
	{
		return this.w;
	}

	@Override
	public int getHeight()
	{
		return this.h;
	}

	@Override
	public int getU()
	{
		return this.u;
	}

	@Override
	public int getV()
	{
		return this.v;
	}

	@Override
	public void renderAt(GuiContext ctx, int x, int y, boolean enabled, boolean selected)
	{
		int u = this.u;

		if (enabled)
		{
			u += this.w;
		}

		if (selected)
		{
			u += this.w;
		}

//        RenderUtils.drawTexturedRect(ctx, this.getTexture(), x, y, u, this.v, this.w, this.h);
		ctx.drawTexturedRect(this.getTexture(), x, y, u, this.v, this.w, this.h);
	}

	@Override
	public Identifier getTexture()
	{
		return TEXTURE;
	}
}
