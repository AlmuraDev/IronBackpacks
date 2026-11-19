package gr8pefish.ironbackpacks.integration.jei;

import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.core.ModItems;
import gr8pefish.ironbackpacks.core.recipe.BackpackTierRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;

/**
 * Shows the tier recipes in JEI's crafting category, and says on each backpack that a tier up keeps everything. Only JEI loads this
 * class (it is client side and optional).
 */
@JeiPlugin
public class IronBackpacksJEIPlugin implements IModPlugin {

    private static final Identifier UID = Identifier.fromNamespaceAndPath(IronBackpacks.MODID, "jei");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(BackpackTierRecipe.class, new ICraftingCategoryExtension<>() {
            @Override
            public List<SlotDisplay> getIngredients(RecipeHolder<BackpackTierRecipe> recipe) {
                return recipe.value().getIngredients().stream().map(e -> e.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList();
            }

            @Override
            public int getWidth(RecipeHolder<BackpackTierRecipe> recipe) {
                return recipe.value().getPattern().width();
            }

            @Override
            public int getHeight(RecipeHolder<BackpackTierRecipe> recipe) {
                return recipe.value().getPattern().height();
            }

            @Override
            public void setRecipe(RecipeHolder<BackpackTierRecipe> recipe, IRecipeLayoutBuilder builder, ICraftingGridHelper grid, IFocusGroup focuses) {
                grid.createAndSetIngredientsFromDisplays(builder, this.getIngredients(recipe), this.getWidth(recipe), this.getHeight(recipe));
                grid.createAndSetOutputs(builder, List.of(recipe.value().getResult().create()));
            }
        });
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ItemStack> backpacks = ModItems.BACKPACKS.values().stream().map(item -> new ItemStack(item.get())).toList();
        registration.addItemStackInfo(backpacks, Component.translatable("jei.ironbackpacks.increaseTier.desc"),
                Component.translatable("jei.ironbackpacks.increaseTier.desc2"));
    }
}
