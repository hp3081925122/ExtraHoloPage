package net.yiran.extraholopage.gui;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yiran.extraholopage.api.ExtraHoloBuilder;
import net.yiran.extraholopage.api.ExtraHoloRegister;
import net.yiran.extraholopage.core.IHoloItemGui;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.mutil.gui.animation.Applier;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereEntryData;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HolosphereEntryStore;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.item.HoloItemGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.item.HoloSeparatorsGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialsButtonGui;
import se.mickelus.tetra.module.data.GlyphData;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ExtraHoloItemsGui extends GuiElement {

    private final HoloSeparatorsGui separators;
    private final HoloMaterialsButtonGui materialsButton;
    private final KeyframeAnimation openAnimation;
    private final KeyframeAnimation backAnimation;

    public ExtraHoloItemsGui(int x, int y, int width, int height, BiConsumer<IModularItem, ItemStack> onItemSelect, Consumer<String> onSlotSelect, Runnable onMaterialsClick) {
        super(x, y, width, height);
        this.separators = new HoloSeparatorsGui(1, -71, width, height);
        this.addChild(this.separators);

        int index = 0;
        for (ExtraHoloBuilder value : ExtraHoloRegister.MAP.values()) {
            HolosphereEntryData data = new HolosphereEntryData();
            data.key = getItemKey(value.item);
            data.item = value.item;
            data.icon = new GlyphData(value.texture, value.textureX, value.textureY);
            HoloItemGui holoItemGui = (HoloItemGui) new HoloItemGui(
                    ExtraHoloBuilder.getX(index) * 40 + 1, ExtraHoloBuilder.getY(index) * 40,
                    data,
                    () -> onItemSelect.accept((IModularItem) value.item, value.getItemSupplier()), onSlotSelect)
                    .setAttachment(GuiAttachment.topCenter);
            IHoloItemGui iHoloItemGui = IHoloItemGui.cast(holoItemGui);

            if (value.alwaysShowName) {
                iHoloItemGui.getBlurAnimations().clear();
                iHoloItemGui.getHoverAnimations().clear();
                iHoloItemGui.getLabelGroup().setOpacity(1);
            }

            iHoloItemGui.setIcon(
                    new GuiTexture(0, 0, value.width, value.height, value.textureX, value.textureY, value.texture)
            );

            this.addChild(holoItemGui);
            index++;
        }
        this.materialsButton = new HoloMaterialsButtonGui(0, 60, onMaterialsClick);
        this.materialsButton.setAttachment(GuiAttachment.topCenter);
        this.addChild(this.materialsButton);
        this.openAnimation = new KeyframeAnimation(200, this).applyTo(new Applier.TranslateY((float) (y - 4), (float) y), new Applier.Opacity(0.0F, 1.0F)).withDelay(800);
        this.backAnimation = new KeyframeAnimation(100, this).applyTo(new Applier.TranslateY((float) (y - 4), (float) y), new Applier.Opacity(0.0F, 1.0F));
    }

    public void animateOpen() {
        this.openAnimation.start();
    }

    public void animateOpenAll() {
        this.openAnimation.start();
        this.separators.animateOpen();
    }

    public void animateBack() {
        this.backAnimation.start();
    }

    static String getItemKey(Item item) {
        for (HolosphereEntryData entry : HolosphereEntryStore.instance.getEntries().values()) {
            if (entry.item == item) return entry.key;
        }
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    public void changeItem(IModularItem item) {
        String key = item == null ? null : getItemKey(item.getItem());
        this.getChildren(HoloItemGui.class).forEach((child) -> child.onItemSelected(key));
        this.materialsButton.setVisible(item == null);
        if (item == null) {
            this.separators.animateReopen();
        } else {
            this.separators.setVisible(false);
        }

    }
}
