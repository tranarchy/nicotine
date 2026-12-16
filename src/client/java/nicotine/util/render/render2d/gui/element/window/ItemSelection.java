package nicotine.util.render.render2d.gui.element.window;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import nicotine.mod.option.ItemSelectionOption;
import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static nicotine.util.render.render2d.Render2D.*;

import static nicotine.util.Common.mc;

public class ItemSelection extends SubWindow {
    private ItemSelectionOption selectionOption;

    private static boolean builtContents = false;

    private final List<ItemStack> items = new ArrayList<>();

    private String searchStr = "";

    public ItemSelection(Context ctx, ItemSelectionOption selectionOption) {
        super(ctx, String.format(selectionOption.name), new Rect(50, 50, 224, 180));

        this.selectionOption = selectionOption;

        if (!builtContents) {
            buildItemGroups();
            builtContents = true;
        }

        getAllItems();
    }

    private void buildItemGroups() {
        FeatureFlagSet featureFlagSet = Optional.ofNullable(mc.player).map(x -> x.connection).map(ClientPacketListener::enabledFeatures).orElse(FeatureFlagSet.of());
        CreativeModeTab.ItemDisplayParameters itemDisplayParameters = new CreativeModeTab.ItemDisplayParameters(featureFlagSet, true, mc.level.registryAccess());

        for (CreativeModeTab itemGroup : CreativeModeTabs.allTabs()) {
            if (itemGroup.getSearchTabDisplayItems().isEmpty())
                itemGroup.buildContents(itemDisplayParameters);
        }
    }

    public void getAllItems() {
        for (CreativeModeTab itemGroup : CreativeModeTabs.allTabs()) {
            for (ItemStack itemStack : itemGroup.getSearchTabDisplayItems()) {
                if (items.stream().noneMatch(x -> x.getItem().equals(itemStack.getItem())) &&
                        selectionOption.filter(itemStack.getItem()))
                    items.add(itemStack);
            }
        }
    }

    @Override
    public void addElements() {
        searchStr = input(ctx, searchStr, "Search", "", getButtonStyle().id("search" + selectionOption.name));

        List<ItemStack> filteredItems = items.stream().filter(
                x -> x.getHoverName().getString().toLowerCase().contains(searchStr.toLowerCase())
        ).toList();

        if (maxWidth(ctx) / 17 * this.scrollOffset > filteredItems.size() - 1 && !filteredItems.isEmpty()) scrollOffset--;

        int skipAmount = maxWidth(ctx) / 17 * this.scrollOffset;

        List<Integer> widths = new ArrayList<>();
        for (int i = 0; i < maxWidth(ctx) / 17; i++) {
            widths.add(16);
        }

        Style lrStyle = style().height(20).attributes(Attributes.ALIGN_CENTER_X.get());
        rowLayout(ctx, widths, lrStyle);

        for (ItemStack itemStack : filteredItems.stream().skip(skipAmount).toList()) {
            Item item = itemStack.getItem();
            boolean containsItem = selectionOption.items.contains(item);

            Status ret = item(ctx, itemStack, style().hoverBorderColor(ColorUtil.ACTIVE_FOREGROUND_COLOR).bgColor(containsItem ? ColorUtil.changeAlpha(ColorUtil.ACTIVE_FOREGROUND_COLOR, 128) : -1));

            if (ret == null) break;

            if (ctx.rowLayout.widths.isEmpty()) rowLayout(ctx, widths, lrStyle);

            if (ret.clicked) {
                if(containsItem)
                    selectionOption.items.remove(item);
                else
                    selectionOption.items.add(item);
            }
        }

        endSubWindow(ctx);
    }
}
