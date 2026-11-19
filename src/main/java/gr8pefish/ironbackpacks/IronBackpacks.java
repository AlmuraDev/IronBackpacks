package gr8pefish.ironbackpacks;

import gr8pefish.ironbackpacks.core.EventHandler;
import gr8pefish.ironbackpacks.core.ModCreativeTabs;
import gr8pefish.ironbackpacks.core.ModDataComponents;
import gr8pefish.ironbackpacks.core.ModItems;
import gr8pefish.ironbackpacks.core.ModMenus;
import gr8pefish.ironbackpacks.core.ModRecipeSerializers;
import gr8pefish.ironbackpacks.core.ModSounds;
import gr8pefish.ironbackpacks.network.OpenBackpackPayload;
import gr8pefish.ironbackpacks.util.InventoryBlacklist;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Iron Backpacks on both sides. Client-only setup lives in {@link gr8pefish.ironbackpacks.client.IronBackpacksClient}, which only the
 * client loads.
 */
@Mod(IronBackpacks.MODID)
public class IronBackpacks {

    public static final String MODID = "ironbackpacks";
    public static final String NAME = "Iron Backpacks";
    public static final Logger LOGGER = LogManager.getLogger(NAME);
    public static final String PROTOCOL_VERSION = "1";

    public IronBackpacks(IEventBus modBus, ModContainer container) {
        // Read before the items register: it says which upgrades exist
        container.registerConfig(ModConfig.Type.STARTUP, ConfigHandler.SPEC);

        ModDataComponents.REGISTER.register(modBus);
        ModItems.REGISTER.register(modBus);
        ModSounds.REGISTER.register(modBus);
        ModMenus.REGISTER.register(modBus);
        ModRecipeSerializers.REGISTER.register(modBus);
        ModCreativeTabs.REGISTER.register(modBus);
        modBus.addListener(IronBackpacks::onRegisterPayloads);
        modBus.addListener(IronBackpacks::onCommonSetup);
        NeoForge.EVENT_BUS.register(new EventHandler());
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(PROTOCOL_VERSION).playToServer(OpenBackpackPayload.TYPE, OpenBackpackPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player)
                OpenBackpackPayload.handle(player);
        });
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        InventoryBlacklist.load();
    }
}
