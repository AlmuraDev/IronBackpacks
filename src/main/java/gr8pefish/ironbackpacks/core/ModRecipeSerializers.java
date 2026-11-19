package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.core.recipe.BackpackTierRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(Registries.RECIPE_SERIALIZER, IronBackpacks.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BackpackTierRecipe>> BACKPACK_TIER = REGISTER.register("backpack_tier",
            () -> new RecipeSerializer<>(BackpackTierRecipe.MAP_CODEC, BackpackTierRecipe.STREAM_CODEC));
}
