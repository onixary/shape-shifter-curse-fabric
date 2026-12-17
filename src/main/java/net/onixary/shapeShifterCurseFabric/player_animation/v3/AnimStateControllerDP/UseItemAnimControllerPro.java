package net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP;

import com.google.gson.JsonObject;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.*;
// import net.onixary.shapeShifterCurseFabric.util.util.DataDumper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// 为什么是Pro版本呢 由于四足形态没有四足站立的动画 而且我(XuHaoNan)不太会K动画 只能用IDLE和WALK动画来代替 添加动画后使用WithSneakAnimController就行
public class UseItemAnimControllerPro extends AbstractAnimStateControllerDP {
    private AnimUtils.AnimationHolderData animationHolderData1;
    private AnimationHolder animationHolder1 = null;
    private AnimUtils.AnimationHolderData animationHolderData2;
    private AnimationHolder animationHolder2 = null;
    private AnimUtils.AnimationHolderData animationHolderData3;
    private AnimationHolder animationHolder3 = null;
    private AnimUtils.AnimationHolderData animationHolderData4;
    private AnimationHolder animationHolder4 = null;

    public UseItemAnimControllerPro(@Nullable JsonObject jsonData) {
        super(jsonData);
    }

    public UseItemAnimControllerPro(@Nullable AnimUtils.AnimationHolderData animationHolderDataIDLE, @Nullable AnimUtils.AnimationHolderData animationHolderDataWALK, @Nullable AnimUtils.AnimationHolderData animationHolderDataSneakIDLE, @Nullable AnimUtils.AnimationHolderData animationHolderDataSneakWALK) {
        super();
        this.animationHolderData1 = AnimUtils.ensureAnimHolderDataNotNull(animationHolderDataIDLE);
        this.animationHolderData2 = AnimUtils.ensureAnimHolderDataNotNull(animationHolderDataWALK);
        this.animationHolderData3 = AnimUtils.ensureAnimHolderDataNotNull(animationHolderDataSneakIDLE);
        this.animationHolderData4 = AnimUtils.ensureAnimHolderDataNotNull(animationHolderDataSneakWALK);
    }

    @Override
    public @Nullable AnimationHolder getAnimation(PlayerEntity player, AnimSystem.AnimSystemData data) {
        if (player.isInSneakingPose()) {
            return data.IsWalking ? animationHolder4 : animationHolder3;
        } else {
            return data.IsWalking ? animationHolder2 : animationHolder1;
        }

        // 可读性太差
        // return player.isSneaking() ? (data.IsWalking ? animationHolder4 : animationHolder3) : (data.IsWalking ? animationHolder2 : animationHolder1);
    }

    @Override
    public void registerAnim(PlayerEntity player, AnimSystem.AnimSystemData data) {
        this.animationHolder1 = this.animationHolderData1.build();
        this.animationHolder2 = this.animationHolderData2.build();
        this.animationHolder3 = this.animationHolderData3.build();
        this.animationHolder4 = this.animationHolderData4.build();
        super.registerAnim(player, data);
    }

    @Override
    public AbstractAnimStateController loadFormJson(JsonObject jsonObject) {
        this.animationHolderData1 = AnimUtils.readAnimInJson(jsonObject, "idleAnim", null);
        this.animationHolderData2 = AnimUtils.readAnimInJson(jsonObject, "walkAnim", null);
        this.animationHolderData3 = AnimUtils.readAnimInJson(jsonObject, "sneakIdleAnim", null);
        this.animationHolderData4 = AnimUtils.readAnimInJson(jsonObject, "sneakWalkAnim", null);
        return this;
    }

    @Override
    public @NotNull List<AnimationHolder> getAllAnimations() {
        // return DataDumper.buildList(animationHolder1, animationHolder2, animationHolder3, animationHolder4);
        return null;
    }
}