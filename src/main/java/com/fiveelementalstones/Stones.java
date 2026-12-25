package com.fiveelementalstones;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public final class Stones {
    private static final String KEY = "fes_stone";

    public record Stone(Item item, ChatFormatting color, Holder<MobEffect> effect, int amplifier) {}

    public static final Map<String, Stone> ALL = new LinkedHashMap<>();
    static {
        ALL.put("red", new Stone(Items.RED_DYE, ChatFormatting.RED, MobEffects.REGENERATION, 1));
        ALL.put("yellow", new Stone(Items.YELLOW_DYE, ChatFormatting.YELLOW, MobEffects.STRENGTH, 2));
        ALL.put("green", new Stone(Items.LIME_DYE, ChatFormatting.GREEN, MobEffects.SATURATION, 0));
        ALL.put("blue", new Stone(Items.LAPIS_LAZULI, ChatFormatting.BLUE, MobEffects.SPEED, 1));
        ALL.put("black", new Stone(Items.BLACK_DYE, ChatFormatting.DARK_GRAY, MobEffects.RESISTANCE, 2));
    }

    public static String id(ItemStack stack) {
        if (stack.isEmpty()) return null;
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        String id = data.copyTag().getStringOr(KEY, "");
        return ALL.containsKey(id) ? id : null;
    }

    public static boolean isStone(ItemStack stack) {
        return id(stack) != null;
    }

    public static ItemStack make(String id) {
        Stone s = ALL.get(id);
        ItemStack stack = new ItemStack(s.item());
        CompoundTag tag = new CompoundTag();
        tag.putString(KEY, id);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        String name = Character.toUpperCase(id.charAt(0)) + id.substring(1) + " Stone";
        stack.set(DataComponents.CUSTOM_NAME, line(name, s.color()));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
            line("Keep this stone anywhere in your inventory", ChatFormatting.GRAY),
            line("to receive its elemental effect.", ChatFormatting.GRAY))));
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("fes", id));
        return stack;
    }

    private static Component line(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(style -> style.withColor(color).withItalic(false));
    }
}
