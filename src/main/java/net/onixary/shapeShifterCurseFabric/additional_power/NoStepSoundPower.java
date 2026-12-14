package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import org.jetbrains.annotations.Nullable;

public class NoStepSoundPower extends Power {
    private static final float DEFAULT_VOLUME = 0.15f;
    public final @Nullable SoundEvent replacementSound;
    public final float replacementVolume;

    public NoStepSoundPower(PowerType<?> type, LivingEntity entity) {
        this(type, entity, null, DEFAULT_VOLUME);
    }

    private NoStepSoundPower(PowerType<?> type, LivingEntity entity, @Nullable SoundEvent replacementSound, float volume) {
        super(type, entity);
        this.replacementSound = replacementSound;
        this.replacementVolume = volume;
    }

    public static @Nullable NoStepSoundPower getActive(PlayerEntity player) {
        NoStepSoundPower replacement = null;
        for (var power : PowerHolderComponent.getPowers(player, NoStepSoundPower.class)) {
            // An explicit mute takes precedence over a replacement from another power.
            if (power.replacementSound == null) return power;
            replacement = power;
        }
        return replacement;
    }

    public boolean playReplacement() {
        if (replacementSound == null) return false;
        entity.playSound(replacementSound, replacementVolume, 1.0f);
        return true;
    }

    public static PowerFactory createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("no_step_sound"),
                new SerializableData()
                        .add("replacement_sound", SerializableDataTypes.SOUND_EVENT, null)
                        .add("volume", SerializableDataTypes.FLOAT, DEFAULT_VOLUME),
                data -> (type, entity) -> new NoStepSoundPower(type, entity,
                        data.get("replacement_sound"), data.getFloat("volume"))
        ).allowCondition();
    }
}
