package gr8pefish.ironbackpacks.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gr8pefish.ironbackpacks.IronBackpacks;
import gr8pefish.ironbackpacks.core.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What can't go in a backpack: the {@code ironbackpacks:blacklisted} item tag, and the items in config/ironbackpacks/blacklist.json
 * ({@code itemBlacklist}, as 1.12 wrote it). 1.12's metadata and NBT keys have no meaning on 26.3, so they are ignored.
 */
public final class InventoryBlacklist {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Set<Identifier> ITEMS = ConcurrentHashMap.newKeySet();

    private InventoryBlacklist() {
    }

    public static boolean isBlacklisted(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        return stack.is(ModTags.BLACKLISTED) || !ITEMS.isEmpty() && ITEMS.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve(IronBackpacks.MODID).resolve("blacklist.json");
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                JsonObject empty = new JsonObject();
                empty.add("itemBlacklist", new com.google.gson.JsonArray());
                try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                    GSON.toJson(empty, writer);
                }
                return;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null || !json.has("itemBlacklist"))
                    return;
                for (JsonElement entry : json.getAsJsonArray("itemBlacklist")) {
                    // 1.12 wrote {"item": "<id>", "meta": <n>}; a bare id is taken too
                    String id = entry.isJsonObject() ? entry.getAsJsonObject().get("item").getAsString() : entry.getAsString();
                    Identifier parsed = Identifier.tryParse(id);
                    if (parsed != null)
                        ITEMS.add(parsed);
                    else
                        IronBackpacks.LOGGER.warn("Ignoring {} in {}: not an item id", id, file);
                }
            }
        } catch (Exception e) {
            IronBackpacks.LOGGER.error("Couldn't read {}", file, e);
        }
    }
}
