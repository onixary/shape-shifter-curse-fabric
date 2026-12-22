package net.onixary.shapeShifterCurseFabric.player_form.ability;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.PowerType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// 能力集合 由于部分Power重新添加会炸 所以用集合来计算是否移除这个Power
public class PowerSet {
    public List<Identifier> powers;

    public PowerSet(List<Identifier> powers) {
        this.powers = powers;
    }

    public PowerSet() {
        this.powers = new ArrayList<>();
    }

    public void loadFormPlayer(PlayerEntity player) {
        this.powers.clear();
        for (PowerType<?> power : PowerHolderComponent.KEY.get(player).getPowersFromSource(PlayerAbilityUtils.PowerSource)) {
            this.powers.add(power.getIdentifier());
        }
    }

    // 返回值 -> 应加, 应减
    public Pair<PowerSet, PowerSet> getDiff(PowerSet powerSet) {
        Set<Identifier> thisSet = new HashSet<>(this.powers);
        Set<Identifier> otherSet = new HashSet<>(powerSet.powers);
        List<Identifier> onlyInThis = new ArrayList<>();
        List<Identifier> onlyInOther = new ArrayList<>();
        for (Identifier id : thisSet) {
            if (!otherSet.contains(id)) {
                onlyInThis.add(id);
            }
        }
        for (Identifier id : otherSet) {
            if (!thisSet.contains(id)) {
                onlyInOther.add(id);
            }
        }
        return new Pair<>(new PowerSet(onlyInOther), new PowerSet(onlyInThis));
    }
}
