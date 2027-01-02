package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.CooldownPower;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.PowerTypeReference;
import io.github.apace100.apoli.power.ValueModifyingPower;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.registry.ApoliRegistries;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registry;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.integration.origins.Origins;

public class AdditionalPowers {

    public static final PowerType<?> LIKE_WATER = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("like_water"));
    public static final PowerType<?> SCARE_CREEPERS = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("scare_creepers"));
    public static final PowerType<?> SCARE_SKELETON = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("scare_skeleton"));  // 这种应该会比较节省计算资源
    public static final PowerType<?> CAN_LOOT_SPIDER_FLUID_COCOON = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("can_loot_spider_fluid_cocoon"));
    public static final PowerType<?> SPIDER_FRIENDLY = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("spider_friendly"));
    public static final PowerType<?> HOSTILE_IRON_GOLEM = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("hostile_iron_golem"));
    public static final PowerType<?> CAT_FRIENDLY = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("cat_friendly"));
    public static final PowerType<?> TOGGLE_CLIP_AT_LEDGE = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("toggle_clip_at_ledge"));
    public static final PowerType<?> NO_CLIMB = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("no_climb"));
    public static final PowerType<?> ANTLER_BLOCK_HELD = new PowerTypeReference<>(ShapeShifterCurseFabric.identifier("form_sika_deer_3_antler_block_held"));

    public static void releaseAntlerBlock(PlayerEntity player) {
        if (!(ANTLER_BLOCK_HELD.get(player) instanceof CooldownPower held)) return;
        int remaining = held.getRemainingTicks();
        if (remaining <= 0) return;
        // Apoli 的 setCooldown(0) 会重新开始冷却，扣掉剩余时间才是立即结束。
        held.modify(-remaining);
        if (!player.getWorld().isClient) PowerHolderComponent.syncPower(player, held.getType());
    }

    public static void register() {
        register(ImmuneFreezePower.createFactory());
        register(NoSaddleRidingPower.createFactory());
        register(FrostDivePower.createFactory());
        register(AirJumpPower.createFactory());
        register(ActionOnShieldBlockPower.createFactory());
        register(ActionOnCombatHitPower.createFactory());
        register(TargetPouncePower.createFactory());
        register(AddSustainedInstinctPower.getFactory());
        register(AddImmediateInstinctPower.getFactory());
        register(CrawlingPower.getFactory());
        register(ScalePower.getFactory());
        register(LevitatePower.getFactory());
        register(AttractByEntityPower.getFactory());
        register(LootingPower.createFactory());
        register(ProjectileDodgePower.createFactory());
        register(WaterFlexibilityPower.createFactory());
        register(AlwaysSweepingPower.createFactory());
        register(FallingProtectionPower.createFactory());
        register(EnhancedFallingAttackPower.createFactory());
        register(TripleJumpPower.createFactory());
        register(PowderSnowWalkerPower.createFactory());
        register(FoxFriendlyPower.createFactory());
        register(BurnDamageModifierPower.createFactory());
        register(CriticalDamageModifierPower.createFactory());
        register(SnowballBlockTransformPower.createFactory());
        register(BatBlockAttachPower.createFactory());
        register(ActionOnJumpPower.createFactory());
        register(NoRenderArmPower.createFactory());
        register(CustomEdiblePower.createFactory());
        register(NoStepSoundPower.createFactory());
        register(PillagerFriendlyPower.createFactory());
        register(PreventBerryEffectPower.createFactory());
        register(WitchFriendlyPower.createFactory());
        register(ScareVillagerPower.createFactory());
        register(ModifyPotionStackPower.createFactory());
        register(BreathingUnderWaterPower.createFactory());
        register(HoldBreathPower.createFactory());
        register(CustomWaterBreathingPower.createFactory());
        register(ConditionedModifySlipperinessPower.createFactory());
        register(ActionOnSprintingToSneakingPower.createFactory());
        register(ModifyStepHeightPower.createFactory());
        register(KeepSneakingPower.createFactory());
        register(FovConditionedAttributePower.createFactory());
        register(DelayAttributePower.createFactory());
        register(DelayedNightVisionPower.createFactory());
        register(AlwaysSprintSwimmingPower.createFactory());
        register(ActionOnSplashPotionTakeEffect.createFactory());
        register(ConditionScalePower.createFactory());
        register(SneakingJumpClashPower.createFactory());
        register(InWaterSpeedModifierPower.createFactory());
        register(VirtualTotemPower.createFactory());
        register(ModifyInstantHealthPower.createFactory());
        register(ModifyInstantDamagePower.createFactory());
        register(SoulSpeedPower.createFactory());
        register(TWolfFriendlyPower.createFactory());
        register(ModifyFoodHealPower.createFactory());
        register(ModifyEntityLootPower.createFactory());
        register(ModifyBlockDropPower.createFactory());
        register(ActionOnEntityInRangePower.createFactory());
        register(ApplyEffectPower.createFactory());
        register(OptionalEffectImmunityPower.createFactory());
        register(ManaTypePower.createFactory());
        register(ManaAttributePower.createFactory());
        register(ConditionedManaAttributePower.createFactory());
        register(HissPhantomPower.createFactory());
        register(BypassesLandingEffectsPower.createFactory());
        register(BypassesSteppingEffectsPower.createFactory());
        register(FormCameraBobbingPower.createFactory());
        register(DisableHurtCameraPower.createFactory());
        register(DisableWitherHeartsPower.createFactory());
        register(SlowdownPercentPower.createFactory());
        register(ChargePower.createFactory());
        register(ItemStorePower.createFactory());
        register(ModifyFallDamagePower.createFactory());
        register(VirtualShieldPower.createFactory());
        VirtualShieldPower.registerInteractionChecks();
        register(RenderTrinketsSlotPower.createFactory());
        register(DisablePlayerRotationPower.createFactory());
        register(HideTPHeldItemPower.createFactory());
        register(ModifyFootstepSoundSpeedPower.createFactory());
        register(TANFormTemperatureModifierPower.createFactory());
        register(TANPreventDirtyWaterThirstEffectPower.createFactory());
        register(TANModifyThirstExhaustionPower.createFactory());
        register(ClimbingEXPower.createFactory());
        register(EatEntityPower.createFactory());
        register(WolfMinionPower.createFactory());
        register(WitherIntervalPower.createFactory());
        register(CocoonLootChancePower.createFactory());
        register(SurfaceGrapplePower.createFactory());
        register(WaterExplosionSkillPower.createFactory());
        register(SelfTargetScanPower.createFactory());
        register(HostilePolarBearPower.createFactory());
        register(HostileWolfPower.createFactory());
        register(ProjectileDivergenceModifyPower.createFactory());
        register(TimerPower.createFactory());
    }

    public static PowerFactory<?> register(PowerFactory<?> powerFactory) {
        return Registry.register(ApoliRegistries.POWER_FACTORY, powerFactory.getSerializerId(), powerFactory);
    }
}
