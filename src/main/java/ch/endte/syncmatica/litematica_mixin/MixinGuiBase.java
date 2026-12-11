package ch.endte.syncmatica.litematica_mixin;

import java.util.List;
import ch.endte.syncmatica.litematica.gui.IGuiBase;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;

@Mixin(GuiBase.class)
public abstract class MixinGuiBase implements IGuiBase
{
	@Final @Shadow(remap = false) protected List<WidgetBase> widgets;

	@Override
	public List<WidgetBase> syncmatica$getWidgets()
	{
		return this.widgets;
	}
}
