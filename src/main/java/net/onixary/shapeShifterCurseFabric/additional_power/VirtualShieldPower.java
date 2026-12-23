package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.enchantment.ThornsEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class VirtualShieldPower extends Power {
    private final ConditionFactory<Entity>.Instance activeShieldCondition;
    private final boolean lockInteractions;
    private final int thornsLevel;
    private final ConditionFactory<Entity>.Instance thornsCondition;
    private final ActionFactory<Entity>.Instance takenDamageAction;
    private final ActionFactory<Entity>.Instance normalDamageAction;
    private final ActionFactory<Entity>.Instance shieldBreakAction;
    private final int cooldown;

    private static final int MAX_TRACKED_ATTACKERS = 64;
    private static final UUID FALLBACK_ATTACKER = new UUID(0L, 0L);

    private final Map<UUID, Long> cooldownTracker = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Long> eldest) {
            return size() > MAX_TRACKED_ATTACKERS;
        }
    };

    private boolean canTrigger(Entity attacker) {
        if (this.cooldown <= 0) {
            return true;
        }
        UUID key = attacker != null ? attacker.getUuid() : FALLBACK_ATTACKER;
        long now = this.entity.getWorld().getTime();
        Long last = this.cooldownTracker.get(key);
        if (last != null && now - last < this.cooldown) {
            return false;
        }
        this.cooldownTracker.put(key, now);
        return true;
    }

    @Override
    public void onRemoved() {
        this.cooldownTracker.clear();
    }

    public VirtualShieldPower(PowerType<?> type, LivingEntity entity, SerializableData.Instance data) {
        super(type, entity);
        this.activeShieldCondition = data.get("active_shield_condition");
        this.lockInteractions = data.getBoolean("lock_interactions");
        this.thornsLevel = data.getInt("thorns_level");
        this.thornsCondition = data.get("thorns_condition");
        this.takenDamageAction = data.get("taken_damage_action");
        this.normalDamageAction = data.get("normal_damage_action");
        this.shieldBreakAction = data.get("shield_break_action");
        this.cooldown = data.getInt("action_cooldown_entity");
    }

    private boolean isRaised() {
        return activeShieldCondition == null || activeShieldCondition.test(entity);
    }

    public static boolean blocksInteractions(PlayerEntity player) {
        return PowerHolderComponent.hasPower(player, VirtualShieldPower.class,
                shield -> shield.lockInteractions && shield.isRaised());
    }

    private static ActionResult checkInteraction(PlayerEntity player) {
        return blocksInteractions(player) ? ActionResult.FAIL : ActionResult.PASS;
    }

    static void registerInteractionChecks() {
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> checkInteraction(player));
        AttackBlockCallback.EVENT.register((player, world, hand, pos, side) -> checkInteraction(player));
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> !blocksInteractions(player));
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> checkInteraction(player));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> checkInteraction(player));
        UseItemCallback.EVENT.register((player, world, hand) ->
                new TypedActionResult<>(checkInteraction(player), player.getStackInHand(hand)));
    }

    public boolean blockDamage(DamageSource source) {
        Vec3d vec3d;
        PersistentProjectileEntity persistentProjectileEntity;
        Entity attacker = source.getSource();
        boolean bl = false;
        if (attacker instanceof PersistentProjectileEntity && (persistentProjectileEntity = (PersistentProjectileEntity)attacker).getPierceLevel() > 0) {
            bl = true;
        }
        if (!source.isIn(DamageTypeTags.BYPASSES_SHIELD) && isRaised() && !bl && (vec3d = source.getPosition()) != null) {
            Vec3d vec3d2 = this.entity.getRotationVec(1.0f);
            Vec3d vec3d3 = vec3d.relativize(this.entity.getPos()).normalize();
            vec3d3 = new Vec3d(vec3d3.x, 0.0, vec3d3.z);
            if (vec3d3.dotProduct(vec3d2) < 0.0) {
                Entity cooldownKey = source.getAttacker() != null ? source.getAttacker() : source.getSource();
                if (canTrigger(cooldownKey)) {
                    if (this.takenDamageAction != null) {
                        this.takenDamageAction.accept(this.entity);
                    }
                    if (attacker instanceof LivingEntity livingEntity && livingEntity.disablesShield()) {
                        if (this.shieldBreakAction != null) {
                            this.shieldBreakAction.accept(this.entity);
                        }
                    } else {
                        if (this.normalDamageAction != null) {
                            this.normalDamageAction.accept(this.entity);
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    public int getThornsLevel() {
        return thornsLevel > 0 && (thornsCondition == null || thornsCondition.test(entity)) ? thornsLevel : 0;
    }

    public static void applyThorns(LivingEntity defender, DamageSource source, int level) {
        if (level <= 0 || defender.getWorld().isClient || source.isOf(DamageTypes.THORNS)) return;
        // 远程攻击反伤射手而非弹射物。只复用荆棘判定，不消耗玩家身上其他附魔装备的耐久。
        Entity attacker = source.getAttacker();
        if (attacker == null || attacker == defender) return;
        var random = defender.getRandom();
        if (ThornsEnchantment.shouldDamageAttacker(level, random)) {
            attacker.damage(defender.getDamageSources().thorns(defender), ThornsEnchantment.getDamageAmount(level, random));
        }
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("virtual_shield"),
                new SerializableData()
                        .add("active_shield_condition", ApoliDataTypes.ENTITY_CONDITION, null)
                        .add("lock_interactions", SerializableDataTypes.BOOLEAN, false)
                        .add("thorns_level", SerializableDataTypes.INT, 0)
                        .add("thorns_condition", ApoliDataTypes.ENTITY_CONDITION, null)
                        .add("action_cooldown_entity", SerializableDataTypes.INT, 0)
                        .add("taken_damage_action", ApoliDataTypes.ENTITY_ACTION, null)
                        .add("normal_damage_action", ApoliDataTypes.ENTITY_ACTION, null)
                        .add("shield_break_action", ApoliDataTypes.ENTITY_ACTION, null),
                data -> (powerType, entity) -> new VirtualShieldPower(powerType, entity, data)
        );
    }
}
