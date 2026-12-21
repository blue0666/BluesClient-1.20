package com.blue.bluesclient.modmixins.kubejs;

import com.blue.bluesclient.config.BCConfig;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "dev.latvian.mods.kubejs.integration.forge.jei.HideJEIEventJS", remap = false)
public abstract class HideJEIEventJSMixin {
    @ModifyVariable(method = "hide(Ljava/lang/Object;)V", at = @At("HEAD"), argsOnly = true, index = 1)
    private Object bluesclient$matchDoubleJumpBook(Object ingredient) {
        if (!BCConfig.JeiSearchFix.getBooleanValue()
                || !(ingredient instanceof ItemStack stack) || !stack.isOf(Items.ENCHANTED_BOOK)) {
            return ingredient;
        }

        NbtCompound nbt = stack.getNbt();
        if (nbt == null || nbt.getSize() != 1) return ingredient;
        NbtList enchantments = EnchantedBookItem.getEnchantmentNbt(stack);
        if (enchantments.size() != 1) return ingredient;
        NbtCompound entry = enchantments.getCompound(0);
        if (entry.getSize() != 1 || !"grapplemod:doublejumpenchantment".equals(entry.getString("id"))) {
            return ingredient;
        }
        return PartialNBTIngredient.of(stack.getItem(), nbt.copy());
    }
}
