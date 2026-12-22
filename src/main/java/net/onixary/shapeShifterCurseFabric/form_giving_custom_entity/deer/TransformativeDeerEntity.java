package net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.deer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.data.StaticParams;
import net.onixary.shapeShifterCurseFabric.form_giving_custom_entity.ITMob;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import net.onixary.shapeShifterCurseFabric.status_effects.BaseTransformativeStatusEffect;
import net.onixary.shapeShifterCurseFabric.status_effects.RegTStatusEffect;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TransformativeDeerEntity extends AnimalEntity implements ITMob, GeoEntity {
    private static final double RESONANCE_RANGE = 4.0;
    private static final int DESPAWN_GRACE_TICKS = 120 * 20;
    private static final int DESPAWN_GRACE_RANGE = 256;
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public TransformativeDeerEntity(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public boolean isInvulnerable() {
        // Vanilla combat targeting (including the warden) checks this flag.
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        // LivingEntity uses damage for both /kill and void cleanup.
        return !source.isOf(DamageTypes.GENERIC_KILL) && !source.isOf(DamageTypes.OUT_OF_WORLD);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canHit() {
        // Skip both the crosshair attack ray and projectile collisions, not physical pushes.
        return false;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        // Forest chunks can start ticking beyond the vanilla 128-block despawn radius.
        // Give the player time to reach a newly loaded spirit before normal cleanup.
        return age >= DESPAWN_GRACE_TICKS || distanceSquared > DESPAWN_GRACE_RANGE * DESPAWN_GRACE_RANGE;
    }

    public static HitResult interactionTarget(Entity camera, Vec3d start, HitResult original, double reach) {
        // Only right-click can pick a spirit, and only before the first block or other entity.
        Vec3d end = original.getPos();
        double limit = Math.min(reach * reach, start.squaredDistanceTo(end));
        var hit = ProjectileUtil.raycast(camera, start, end, new Box(start, end).expand(1),
                entity -> entity instanceof TransformativeDeerEntity && entity.isAlive(), limit);
        return hit != null ? hit : original;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isAlive()) return;
        if (getWorld() instanceof ServerWorld world) {
            for (var player : world.getPlayers()) {
                if (!canResonate(player)) continue;
                var forms = PlayerFormComponent.COMPONENT.get(player);
                if (forms.seenDeerResonance) continue;
                forms.seenDeerResonance = true;
                player.sendMessage(Text.translatable("info.shape-shifter-curse.deer_resonance")
                        .formatted(Formatting.LIGHT_PURPLE), false);
            }
            return;
        }
        if (isInvisible()) return;

        // Drift just outside the coat so the opaque model doesn't hide the motes.
        int phase = age + getId();
        if (phase % 40 == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = getWidth() * (0.6 + random.nextDouble() * 0.3);
            getWorld().addParticle(ParticleTypes.END_ROD,
                    getX() + Math.cos(angle) * radius, getBodyY(0.4 + random.nextDouble() * 0.6),
                    getZ() + Math.sin(angle) * radius, 0, 0.012 + random.nextDouble() * 0.01, 0);
        }

        if (phase % 25 == 12 && isOnGround() && !isTouchingWater()) {
            double dx = getX() - prevX;
            double dz = getZ() - prevZ;
            if (dx * dx + dz * dz > 0.0004) {
                getWorld().addParticle(ParticleTypes.END_ROD,
                        getParticleX(0.5), getY() + 0.08, getParticleZ(0.5), 0, 0.006, 0);
            }
        }
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 2.0));
        this.goalSelector.add(2, new AnimalMateGoal(this, 1.0));
        this.goalSelector.add(3, new TemptGoal(this, 1.25, Ingredient.ofItems(Items.WHEAT), false));
        this.goalSelector.add(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, StaticParams.CUSTOM_MOB_DEFAULT_DAMAGE)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3);
    }

    @Override
    public @Nullable PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public float getStatusChance() { return 1.0f; }

    @Override
    public BaseTransformativeStatusEffect getStatusEffect() { return RegTStatusEffect.TO_SIKA_DEER_0_EFFECT; }

    private boolean canResonate(PlayerEntity player) {
        return squaredDistanceTo(player) <= RESONANCE_RANGE * RESONANCE_RANGE
                && player.isAlive() && !player.isSpectator()
                && RegPlayerForms.ORIGINAL_SHIFTER.isPlayerForm(player);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        // A failed item use in the main hand also tries the off hand.
        if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty()
                || !isAlive() || !canResonate(player) || !player.canSee(this)) {
            return super.interactMob(player, hand);
        }
        ITMob.applyStatusByChance(getStatusChance(), player, getStatusEffect());
        return ActionResult.success(getWorld().isClient);
    }

    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("sika_deer_3_walk");
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("sika_deer_3_idle");

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "locomotion", 3,
                state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
