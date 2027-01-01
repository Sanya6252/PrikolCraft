package ru.alexander.prikolcraft;

import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

/** Sends a prank sound to every online player, regardless of distance or dimension. */
public final class PrikolSounds {
    private PrikolSounds() {
    }

    public static void broadcast(ServerPlayerEntity source, SoundEvent sound,
                                 SoundCategory category, float volume, float pitch) {
        broadcast(source, Registries.SOUND_EVENT.getEntry(sound), category, volume, pitch);
    }

    public static void broadcast(ServerPlayerEntity source, RegistryEntry<SoundEvent> sound,
                                 SoundCategory category, float volume, float pitch) {
        long seed = source.getRandom().nextLong();

        for (ServerPlayerEntity listener : source.getEntityWorld().getServer().getPlayerManager().getPlayerList()) {
            // Place the sound at each listener so vanilla distance attenuation cannot hide it.
            listener.networkHandler.sendPacket(new PlaySoundS2CPacket(
                    sound, category,
                    listener.getX(), listener.getY(), listener.getZ(),
                    volume, pitch, seed
            ));
        }
    }
}
