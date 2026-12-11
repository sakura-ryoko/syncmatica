package ch.endte.syncmatica.litematica.gui;


import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ch.endte.syncmatica.data.ServerPlacement;
import ch.endte.syncmatica.data.ServerPosition;
import ch.endte.syncmatica.litematica.LitematicManager;
import ch.endte.syncmatica.litematica.ScreenHelper;
import ch.endte.syncmatica.litematica.schematic.Schema;
import ch.endte.syncmatica.litematica.schematic.SchematicSchema;
import ch.endte.syncmatica.util.SyncmaticaUtil;
import com.google.common.collect.ImmutableList;

import net.minecraft.core.BlockPos;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import fi.dy.masa.litematica.gui.Icons;


public class WidgetListSyncmaticaServerPlacement extends WidgetListBase<ServerPlacement, WidgetSyncmaticaServerPlacementEntry>
{
    private final int infoWidth;
    private final int infoHeight;
    private final GuiSyncmaticaServerPlacementList parent;

    public WidgetListSyncmaticaServerPlacement(final int x, final int y, final int width, final int height,
                                               final GuiSyncmaticaServerPlacementList parent,
                                               final ISelectionListener<ServerPlacement> selectionListener)
    {
        super(x, y, width, height, selectionListener);

        this.browserEntryHeight = 22;
        this.infoWidth = 170;
        this.infoHeight = 290;
        this.widgetSearchBar = new WidgetSearchBar(x + 2, y + 4, width - 14, 14, 0, Icons.FILE_ICON_SEARCH, LeftRight.LEFT);
        this.browserEntriesOffsetY = this.widgetSearchBar.getHeight() + 3;
        this.parent = parent;
        this.setSize(width, height);
        ScreenHelper.ifPresent(s -> s.setCurrentGui(parent));
    }

    @Override
    public void setSize(final int width, final int height)
    {
        super.setSize(width, height);

        this.browserWidth = getBrowserWidthForTotalWidth(width);
        this.browserEntryWidth = this.browserWidth - 14;
    }


    protected int getBrowserWidthForTotalWidth(final int width)
    {
        return width - 6 - this.infoWidth;
    }

    // source: WidgetFileBrowserBase
    @Override
    public void drawContents(GuiContext ctx)
    {
        // Draw an outline around the entire widget
//        RenderUtils.drawOutlinedBox(ctx, this.posX, this.posY, this.browserWidth, this.browserHeight, 0xB0000000, GuiBase.COLOR_HORIZONTAL_BAR);
        ctx.drawOutlinedBox(this.posX, this.posY, this.browserWidth, this.browserHeight, 0xB0000000, GuiBase.COLOR_HORIZONTAL_BAR);

        super.drawContents(ctx);
        this.drawPlacementInfo(ctx, getLastSelectedEntry());
    }

    private void drawPlacementInfo(final GuiContext ctx, final ServerPlacement placement)
    {
        int x = this.posX + this.totalWidth - this.infoWidth;
        int y = this.posY;
        final int height = Math.min(this.infoHeight, this.parent.getMaxInfoHeight());

//        RenderUtils.drawOutlinedBox(ctx, x, y, this.infoWidth, height, 0xA0000000, GuiBase.COLOR_HORIZONTAL_BAR);
        ctx.drawOutlinedBox(x, y, this.infoWidth, height, 0xA0000000, GuiBase.COLOR_HORIZONTAL_BAR);

        if (placement == null) { return; }

        x += 3;
        y += 3;
        final int textColor = 0xC0C0C0C0;
        final int valueColor = 0xFFFFFFFF;

        String str = StringUtils.translate("syncmatica.gui.label.placement_info.display_name");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        ctx.drawString(placement.getName(), x + 4, y, valueColor);
        y += 12;

        str = StringUtils.translate("syncmatica.gui.label.placement_info.file_name");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        ctx.drawString(placement.getFile().getFileName().toString(), x + 4, y, valueColor);
        y += 12;

        str = StringUtils.translate("syncmatica.gui.label.placement_info.dimension_id");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        ctx.drawString(placement.getDimension(), x + 4, y, valueColor);
        y += 12;

        str = StringUtils.translate("syncmatica.gui.label.placement_info.position");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        final BlockPos origin = placement.getPosition();
        final String tmp = String.format("%d %d %d", origin.getX(), origin.getY(), origin.getZ());
        ctx.drawString(tmp, x + 4, y, valueColor);
        y += 12;

        str = StringUtils.translate("syncmatica.gui.label.placement_info.owner");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        ctx.drawString(placement.getOwner().getName(), x + 4, y, valueColor);
        y += 12;

        str = StringUtils.translate("syncmatica.gui.label.placement_info.last_modified");
        ctx.drawString(str, x, y, textColor);
        y += 12;
        ctx.drawString(placement.getLastModifiedBy().getName(), x + 4, y, valueColor);
        y += 12;

        // Feature.VERSION
        final int litematic = placement.getLitematicVersion();
        final int dataVersion = placement.getDataVersion();

        if (litematic > -1 && dataVersion > -1)
        {
            final SchematicSchema version = new SchematicSchema(litematic, dataVersion);
            final Schema schema = Schema.getSchemaByDataVersion(dataVersion);

            str = StringUtils.translate("syncmatica.gui.label.placement_info.version", version.litematicVersion());
            ctx.drawString(str, x, y, textColor);
            y += 12;

            if (schema != null)
            {
                str = StringUtils.translate("syncmatica.gui.label.placement_info.schema", schema.getString(), version.minecraftDataVersion());
                ctx.drawString(str, x, y, textColor);
                //y += 12;
            }
        }
    }

    @Override
    protected List<String> getEntryStringsForFilter(final ServerPlacement entry)
    {
        final String metaName = entry.getName().toLowerCase();
        return ImmutableList.of(metaName);
    }

    @Override
    protected WidgetSyncmaticaServerPlacementEntry createListEntryWidget(final int x, final int y, final int listIndex, final boolean isOdd, final ServerPlacement entry)
    {
        return new WidgetSyncmaticaServerPlacementEntry(x, y, this.browserEntryWidth, getBrowserEntryHeightFor(entry), entry, listIndex);
    }

    @Override
    protected Collection<ServerPlacement> getAllEntries()
    {
        final ServerPosition playerPosition = LitematicManager.getInstance().getPlayerPosition();
        final Collection<ServerPlacement> serverPlacements = LitematicManager.getInstance().getActiveContext().getSyncmaticManager().getAll();
        return serverPlacements.stream().sorted(new PlayerDistanceComparator(playerPosition)).collect(Collectors.toList());
    }

    public static class PlayerDistanceComparator implements Comparator<ServerPlacement>
    {
        // Define coordinate scales relative to the Overworld (1.0).
        // Any new/custom dimension defaults to 1.0 (unlinked) unless added here.
        private static final Map<String, Double> LINKED_DIMENSION_SCALES = Map.of(
                ServerPosition.OVERWORLD_DIMENSION_ID, 1.0,
                ServerPosition.NETHER_DIMENSION_ID, 8.0
        );

        private final String playerDimension;
        private final BlockPos playerPosition;

        public PlayerDistanceComparator(final ServerPosition playerPosition)
        {
            this.playerPosition = playerPosition.getBlockPosition();
            this.playerDimension = playerPosition.getDimensionId();
        }

        @Override
        public int compare(final ServerPlacement placement1, final ServerPlacement placement2)
        {
            final String dim1 = placement1.getDimension();
            final String dim2 = placement2.getDimension();

            // 1. Prioritize placements in the exact same dimension as the player
            final boolean sameDim1 = dim1.equals(this.playerDimension);
            final boolean sameDim2 = dim2.equals(this.playerDimension);

            if (sameDim1 != sameDim2)
            {
                return sameDim1 ? -1 : 1;
            }

            // 2. Prioritize placements in dimensions spatially linked to the player's dimension
            final boolean linked1 = areDimensionsLinked(dim1, this.playerDimension);
            final boolean linked2 = areDimensionsLinked(dim2, this.playerDimension);
            if (linked1 != linked2)
            {
                return linked1 ? -1 : 1;
            }

            // 3. Compare scaled distance (falls back to raw 1:1 coordinates for unlinked dimensions)
            return Double.compare(
                    getScaledDistanceSquared(placement1.getOrigin()),
                    getScaledDistanceSquared(placement2.getOrigin())
            );
        }

        private double getScaledDistanceSquared(final ServerPosition targetPos)
        {
            final String targetDim = targetPos.getDimensionId();
            final BlockPos targetBlock = targetPos.getBlockPosition();

            // Only scale coordinates if the player and target are in different, linked dimensions
            if (!targetDim.equals(this.playerDimension) && areDimensionsLinked(targetDim, this.playerDimension))
            {
                double playerScale = LINKED_DIMENSION_SCALES.get(this.playerDimension);
                double targetScale = LINKED_DIMENSION_SCALES.get(targetDim);
                double conversionRatio = playerScale / targetScale;

                return SyncmaticaUtil.getBlockDistanceSquared(
                        targetBlock,
                        (int) (this.playerPosition.getX() * conversionRatio),
                        (int) (this.playerPosition.getY() * conversionRatio),
                        (int) (this.playerPosition.getZ() * conversionRatio)
                );
            }

            // Default 1:1 comparison (covers same-dimension AND all unlinked dimensions like The End or new dimensions)
            return SyncmaticaUtil.getBlockDistanceSquared(
                    targetBlock,
                    this.playerPosition.getX(),
                    this.playerPosition.getY(),
                    this.playerPosition.getZ()
            );
        }

        private boolean areDimensionsLinked(final String dim1, final String dim2)
        {
            return !dim1.equals(dim2)
                    && LINKED_DIMENSION_SCALES.containsKey(dim1)
                    && LINKED_DIMENSION_SCALES.containsKey(dim2);
        }
    }
}
