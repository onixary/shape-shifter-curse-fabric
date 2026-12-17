package net.onixary.shapeShifterCurseFabric.sound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class RegCustomSound {
    public static final Identifier AVALI_CHATTER_ID = ShapeShifterCurseFabric.identifier("avali_chatter");
    public static final SoundEvent AVALI_CHATTER = Registry.register(
            Registries.SOUND_EVENT, AVALI_CHATTER_ID, SoundEvent.of(AVALI_CHATTER_ID));
    public static final Identifier SIKA_DEER_SOUND_ID = ShapeShifterCurseFabric.identifier("sika_deer_sound");
    public static final SoundEvent SIKA_DEER_SOUND = Registry.register(
            Registries.SOUND_EVENT, SIKA_DEER_SOUND_ID, SoundEvent.of(SIKA_DEER_SOUND_ID));
    public static final Identifier SIKA_DEER_HURT_ID = ShapeShifterCurseFabric.identifier("sika_deer_hurt");
    public static final SoundEvent SIKA_DEER_HURT = Registry.register(
            Registries.SOUND_EVENT, SIKA_DEER_HURT_ID, SoundEvent.of(SIKA_DEER_HURT_ID));

    public static void init() {
    }
}
