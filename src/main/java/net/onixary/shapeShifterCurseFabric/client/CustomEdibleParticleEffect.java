package net.onixary.shapeShifterCurseFabric.client;

import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** 仅在客户端将这一口食物的物品颜色传给原版 ITEM 粒子工厂。 */
public final class CustomEdibleParticleEffect extends ItemStackParticleEffect {
    public final int tint;

    public CustomEdibleParticleEffect(ItemStack stack, int tint) {
        super(ParticleTypes.ITEM, stack);
        this.tint = tint;
    }
}
