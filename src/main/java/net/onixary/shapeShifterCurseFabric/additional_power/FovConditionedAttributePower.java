package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.ConditionedAttributePower;
import io.github.apace100.apoli.power.ModifyAttributePower;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.util.AttributedEntityAttributeModifier;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** 与 apoli:conditioned_attribute 相同，affect_fov=false 时只从视野计算中排除本 Power 的移速修正。 */
public final class FovConditionedAttributePower extends ConditionedAttributePower {
    private final List<UUID> ignoredSpeedModifiers = new ArrayList<>();

    private FovConditionedAttributePower(PowerType<?> type, LivingEntity entity, SerializableData.Instance data) {
        super(type, entity, data.getInt("tick_rate"), data.getBoolean("update_health"));
        boolean affectFov = data.getBoolean("affect_fov");
        int index = 0;
        if (data.isPresent("modifier")) {
            addModifier(data.get("modifier"), index++, affectFov);
        }
        if (data.isPresent("modifiers")) {
            for (var modifier : data.<List<AttributedEntityAttributeModifier>>get("modifiers")) {
                addModifier(modifier, index++, affectFov);
            }
        }
    }

    private void addModifier(AttributedEntityAttributeModifier entry, int index, boolean affectFov) {
        // 属性同步包保留 UUID，不保留修正名称。两端按相同的 Power ID 和声明顺序生成 UUID。
        UUID id = UUID.nameUUIDFromBytes((type.getIdentifier() + "/" + index).getBytes(StandardCharsets.UTF_8));
        var modifier = entry.getModifier();
        super.addModifier(new AttributedEntityAttributeModifier(entry.getAttribute(),
                new EntityAttributeModifier(id, modifier.getName(), modifier.getValue(), modifier.getOperation())));
        if (!affectFov && entry.getAttribute() == EntityAttributes.GENERIC_MOVEMENT_SPEED) {
            ignoredSpeedModifiers.add(id);
        }
    }

    @Override
    public void onAdded() {
        // 无条件的常驻属性与 apoli:attribute 一样立即生效，不等第一次条件检查。
        if (conditions.isEmpty() && !entity.getWorld().isClient) addMods();
    }

    public static double movementSpeedForFov(LivingEntity entity, double original) {
        var speed = entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        EntityAttributeInstance visible = null;
        // 条件变化与服务端 tick_rate 不一定同步，只认移速上实际存在的修正。
        for (var power : PowerHolderComponent.KEY.get(entity).getPowers(FovConditionedAttributePower.class, true)) {
            for (UUID id : power.ignoredSpeedModifiers) {
                if (speed.getModifier(id) == null) continue;
                if (visible == null) {
                    visible = new EntityAttributeInstance(speed.getAttribute(), ignored -> {});
                    visible.setFrom(speed);
                }
                visible.removeModifier(id);
            }
        }
        if (visible == null) return original;
        // 由原版副本处理加法、乘法和上下限，再保留 Apoli 在 getAttributeValue 末尾施加的修正。
        return PowerHolderComponent.modify(entity, ModifyAttributePower.class, (float) visible.getValue(),
                power -> power.getAttribute() == EntityAttributes.GENERIC_MOVEMENT_SPEED);
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(ShapeShifterCurseFabric.identifier("conditioned_attribute"),
                new SerializableData()
                        .add("modifier", ApoliDataTypes.ATTRIBUTED_ATTRIBUTE_MODIFIER, null)
                        .add("modifiers", ApoliDataTypes.ATTRIBUTED_ATTRIBUTE_MODIFIERS, null)
                        .add("tick_rate", SerializableDataTypes.INT, 20)
                        .add("update_health", SerializableDataTypes.BOOLEAN, true)
                        .add("affect_fov", SerializableDataTypes.BOOLEAN, true),
                data -> (type, entity) -> new FovConditionedAttributePower(type, entity, data)).allowCondition();
    }
}
