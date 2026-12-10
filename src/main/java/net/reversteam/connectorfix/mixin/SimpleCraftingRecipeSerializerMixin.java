package net.reversteam.connectorfix.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.reversteam.connectorfix.util.RecipeFactories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SimpleCraftingRecipeSerializer.class)
public class SimpleCraftingRecipeSerializerMixin {

    @Redirect(method = {"fromJson", "fromNetwork"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/SimpleCraftingRecipeSerializer$Factory;create(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/crafting/CraftingBookCategory;)Lnet/minecraft/world/item/crafting/CraftingRecipe;"))
    private CraftingRecipe createRecipe(SimpleCraftingRecipeSerializer.Factory<?> factory, ResourceLocation id, CraftingBookCategory category) {
        return RecipeFactories.create(factory, id, category);
    }
}
