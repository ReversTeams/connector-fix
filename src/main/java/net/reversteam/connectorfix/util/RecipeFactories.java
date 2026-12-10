package net.reversteam.connectorfix.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RecipeFactories {
    private static final Map<Class<?>, MethodHandle> HANDLES = new ConcurrentHashMap<>();

    public static CraftingRecipe create(SimpleCraftingRecipeSerializer.Factory<?> factory, ResourceLocation id, CraftingBookCategory category) {
        try {
            return factory.create(id, category);
        } catch (AbstractMethodError e) {
            return createDirectly(factory, id, category);
        }
    }

    private static CraftingRecipe createDirectly(Object factory, ResourceLocation id, CraftingBookCategory category) {
        try {
            MethodHandle handle = HANDLES.computeIfAbsent(factory.getClass(), RecipeFactories::find);
            return (CraftingRecipe) handle.invoke(factory, id, category);
        } catch (Throwable t) {
            throw new IllegalStateException("Could not create recipe " + id, t);
        }
    }

    private static MethodHandle find(Class<?> type) {
        try {
            Method method = type.getDeclaredMethod("create", ResourceLocation.class, CraftingBookCategory.class);
            method.setAccessible(true);
            return MethodHandles.lookup().unreflect(method);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No create method on " + type.getName(), e);
        }
    }
}
