package com.fiveelementalstones.mixin;

import com.fiveelementalstones.Stones;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public class ContainerMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void fes$blockStations(int slot, int button, ClickType type, Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        int topSize;
        if (menu instanceof EnchantmentMenu) topSize = 2;
        else if (menu instanceof LoomMenu) topSize = 4;
        else return;

        boolean top = slot >= 0 && slot < topSize;
        boolean block = (top && Stones.isStone(menu.getCarried()))
            || (type == ClickType.QUICK_MOVE && slot >= topSize && slot < menu.slots.size()
                && Stones.isStone(menu.getSlot(slot).getItem()))
            || (top && type == ClickType.SWAP && Stones.isStone(player.getInventory().getItem(button)));
        if (block) {
            menu.sendAllDataToRemote();
            ci.cancel();
        }
    }
}
