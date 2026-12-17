package net.onixary.shapeShifterCurseFabric.additional_power;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Saddleable;
import net.minecraft.entity.passive.AbstractDonkeyEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.Hand;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class NoSaddleRidingPower extends Power {
    public NoSaddleRidingPower(PowerType<?> type, LivingEntity entity) {
        super(type, entity);
    }

    public static boolean preventsRiding(PlayerEntity player, Entity vehicle) {
        // 按坐骑种类判定，未驯服的马也受限。羊驼继承了 Saddleable，但不能装鞍。
        return vehicle instanceof LivingEntity && vehicle instanceof Saddleable && !(vehicle instanceof LlamaEntity)
                && PowerHolderComponent.hasPower(player, NoSaddleRidingPower.class);
    }

    // 在交互改变手中物品或拴绳状态前判断，避免把喂食、装备和打开背包也当成骑乘。
    public static boolean shouldSuppressMountSwing(PlayerEntity player, Entity target, Hand hand) {
        if (!(target instanceof AnimalEntity animal) || !preventsRiding(player, target)
                || animal.isBaby() || animal.getHoldingEntity() == player) {
            return false;
        }
        ItemStack stack = player.getStackInHand(hand);
        if (animal.isBreedingItem(stack) || stack.isOf(Items.LEAD) && animal.canBeLeashedBy(player)
                || stack.isOf(Items.NAME_TAG) && stack.hasCustomName() || stack.getItem() instanceof SpawnEggItem) {
            return false;
        }
        if (animal instanceof AbstractHorseEntity horse) {
            if (horse.isTame() && player.shouldCancelInteraction()) return false;
            if (!horse.isTame() && !stack.isEmpty()) return false;
            if (stack.isOf(Items.SADDLE) && !horse.isSaddled() && horse.canBeSaddled()) return false;
            if (horse.hasArmorSlot() && horse.isHorseArmor(stack) && !horse.hasArmorInSlot()) return false;
            if (horse instanceof AbstractDonkeyEntity donkey && !donkey.hasChest() && stack.isOf(Items.CHEST)) return false;
            return horse instanceof CamelEntity ? horse.getPassengerList().size() < 2 : !horse.hasPassengers();
        }
        // 猪和炽足兽只有装鞍后才会尝试上骑。
        return ((Saddleable) animal).isSaddled() && !animal.hasPassengers() && !player.shouldCancelInteraction();
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                ShapeShifterCurseFabric.identifier("no_saddle_riding"),
                new SerializableData(),
                data -> NoSaddleRidingPower::new
        ).allowCondition();
    }
}
