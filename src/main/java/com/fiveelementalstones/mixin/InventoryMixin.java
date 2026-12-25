package com.fiveelementalstones.mixin;

import com.fiveelementalstones.Stones;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class InventoryMixin {
    @Unique
    private final Map<Integer, ItemStack> fes$kept = new HashMap<>();

    @Inject(method = "dropAll", at = @At("HEAD"))
    private void fes$hide(CallbackInfo ci) {
        Inventory inv = (Inventory) (Object) this;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (Stones.isStone(inv.getItem(i))) fes$kept.put(i, inv.removeItemNoUpdate(i));
        }
    }

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void fes$restore(CallbackInfo ci) {
        Inventory inv = (Inventory) (Object) this;
        fes$kept.forEach(inv::setItem);
        fes$kept.clear();
    }
}
