package com.blue.bluesclient.modmixins.spartanweaponry;

import com.oblivioussp.spartanweaponry.item.crafting.TagBlastingRecipe;
import com.oblivioussp.spartanweaponry.item.crafting.TagSmeltingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.AbstractCookingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.book.CookingRecipeCategory;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Yarn 下两个接口方法与原版 getter 同名，必须显式调用父类以避开递归。
@Mixin(value = {TagSmeltingRecipe.class, TagBlastingRecipe.class}, remap = false)
public abstract class TagCookingRecipeDevMixin extends AbstractCookingRecipe {
    protected TagCookingRecipeDevMixin(RecipeType<?> type, Identifier id, String group, CookingRecipeCategory category,
                                       Ingredient input, ItemStack output, float experience, int cookTime) {
        super(type, id, group, category, input, output, experience, cookTime);
    }

    @Inject(method = "getCategory", at = @At("HEAD"), cancellable = true)
    private void bluesclient$getCategory(CallbackInfoReturnable<CookingRecipeCategory> cir) {
        cir.setReturnValue(super.getCategory());
    }

    @Inject(method = "getCookTime", at = @At("HEAD"), cancellable = true)
    private void bluesclient$getCookTime(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(super.getCookTime());
    }
}
