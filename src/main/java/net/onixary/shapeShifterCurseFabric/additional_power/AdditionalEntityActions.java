package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.power.factory.action.ActionFactory;
import io.github.apace100.apoli.registry.ApoliRegistries;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registry;
import net.minecraft.util.Pair;

public class AdditionalEntityActions {
    public static void register() {
        registerAction(EntityMarkerAction.createFactory());
        registerBIAction(EntityMarkerAction.createBIFactory());
        WorldDepthPulseAction.register();
        FamiliarFoxActions.register();
        PerkActions.registerActions();
        registerBIAction(DirectedParticlesAction.getFactory());
        registerAction(AddInstinctAction.getFactory());
        registerAction(SetFallingDistanceAction.createFactory());
        TransformAction.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        registerAction(ExplosionDamageEntityAction.createFactory());
        registerAction(SummonMinionWolfNearbyAction.createFactory());
        registerAction(SpawnHostileMobNearbyAction.createFactory());
        registerBIAction(SummonMinionWolfNearbyAction.createBIFactory());
        PlayPowerAnimationAction.register(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        TrinketsConditionAction.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        ManaUtilsApoli.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        FireArrowAction.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        registerAction(SpawnParticlesInCircleAction.getFactory());
        WebBridgeAction.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        ItemStorePower.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        ItemCooldownCA.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        registerAction(TANAddThirstAction.createFactory());
        SomeRandomACS.registerAction(AdditionalEntityActions::registerAction, AdditionalEntityActions::registerBIAction);
        TimerPower.registerActions(AdditionalEntityActions::registerAction);
    }

    public static ActionFactory<Entity> registerAction(ActionFactory<Entity> actionFactory) {
        return Registry.register(ApoliRegistries.ENTITY_ACTION, actionFactory.getSerializerId(), actionFactory);
    }

    public static ActionFactory<Pair<Entity, Entity>> registerBIAction(ActionFactory<Pair<Entity, Entity>> actionFactory) {
        return Registry.register(ApoliRegistries.BIENTITY_ACTION, actionFactory.getSerializerId(), actionFactory);
    }
}
