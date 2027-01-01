package net.yiran.extraholopage.core.mixins;

import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.items.modular.impl.holo.HoloPage;

@Mixin(value = HoloPage.class, remap = false)
public class HoloPageMixin {
    @Mutable
    @Shadow @Final private static HoloPage[] $VALUES;

    @Invoker("<init>")
    private static HoloPage create(String name, int ordinal, String label) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addPage(CallbackInfo ci) {
        $VALUES = ArrayUtils.add($VALUES, create("ADDON", $VALUES.length, "ADDON"));
    }
}
