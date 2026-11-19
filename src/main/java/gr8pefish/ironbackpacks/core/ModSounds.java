package gr8pefish.ironbackpacks.core;

import gr8pefish.ironbackpacks.IronBackpacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> REGISTER = DeferredRegister.create(Registries.SOUND_EVENT, IronBackpacks.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BACKPACK_OPEN = register("open_backpack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BACKPACK_CLOSE = register("close_backpack");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return REGISTER.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(IronBackpacks.MODID, name)));
    }
}
