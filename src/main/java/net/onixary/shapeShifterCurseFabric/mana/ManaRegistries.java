package net.onixary.shapeShifterCurseFabric.mana;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.cursed_moon.CursedMoon;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Function;

public class ManaRegistries {
    // 不可变 防止某些天才操作同时把其他的ManaHandler给修改了 导致程序异常 当然Immutable为可选项 无论是否Immutable都支持注册 推荐为公共ManaHandler加上setImmutable
    public static final ManaHandler EMPTY_MANA_HANDLER = new ManaHandler().setImmutable();
    public static final ManaHandler DEBUG_MANA_HANDLER = new ManaHandler()
            // 所有Hook执行时间不保证在同一Tick
            .setOnClientManaFull((component, player) -> {
                player.sendMessage(Text.literal("[Client] 魔力值已满!").formatted(Formatting.GREEN));
            })
            .setOnClientManaEmpty((component, player) -> {
                player.sendMessage(Text.literal("[Client] 魔力值已空!").formatted(Formatting.RED));
            })
            .setOnServerManaFull((component, player) -> {
                player.sendMessage(Text.literal("[Server] 魔力值已满!").formatted(Formatting.GREEN));
            })
            .setOnServerManaEmpty((component, player) -> {
                player.sendMessage(Text.literal("[Server] 魔力值已空!").formatted(Formatting.RED));
            })
            .setImmutable();

    // 给我自己拓展留的访问权限 修改时需要使用特殊方式 如果用错误修改方式修改可能会出现特殊Bug 优先使用提供的2个函数修改 manaHandler没有提供函数 因为有可能拓展使用相同的handler
    public static final HashMap<Identifier, Function<PlayerEntity, Boolean>> manaConditionTypeRegistry = new HashMap<>();
    public static final HashMap<Identifier, ManaUtils.ModifierList> maxManaModifierRegistry = new HashMap<>();
    public static final HashMap<Identifier, ManaUtils.ModifierList> manaReginModifierRegistry = new HashMap<>();
    public static final HashMap<Identifier, ManaHandler> manaHandlerRegistry = new HashMap<>();

    public static final ManaUtils.ModifierList EMPTY_MAX_MANA_MODIFIER = new ManaUtils.ModifierList();
    public static final ManaUtils.ModifierList EMPTY_MANA_REGEN_MODIFIER = new ManaUtils.ModifierList();

    public static final Identifier MC_AlwaysTrue = registerManaConditionType(ShapeShifterCurseFabric.identifier("always_true"), player -> true);
    public static final Identifier MC_AlwaysFalse = registerManaConditionType(ShapeShifterCurseFabric.identifier("always_false"), player -> false);
    public static final Identifier MC_IsCursedMoon = registerManaConditionType(ShapeShifterCurseFabric.identifier("is_cursed_moon"), player -> CursedMoon.isInCursedMoon(player.getWorld()));

    public static final Identifier FAMILIAR_FOX_MANA = registerManaType(ShapeShifterCurseFabric.identifier("familiar_fox_mana"),
            new ManaUtils.ModifierList(
                    new Pair<Identifier, Pair<Identifier, ManaUtils.Modifier>>(
                            ShapeShifterCurseFabric.identifier("base_value"),
                            new Pair<Identifier, ManaUtils.Modifier>(
                                    MC_AlwaysTrue,
                                    new ManaUtils.Modifier(100d, 1.0d, 0d)
                            )
                    )
            ),
            new ManaUtils.ModifierList(
                    new Pair<Identifier, Pair<Identifier, ManaUtils.Modifier>>(
                            ShapeShifterCurseFabric.identifier("cursed_moon"),
                            new Pair<Identifier, ManaUtils.Modifier>(
                                    MC_IsCursedMoon,
                                    new ManaUtils.Modifier(0.02d, 1.0d, 0d)
                            )
                    )
            ),
            EMPTY_MANA_HANDLER
    );

    public static final Identifier WEB_RESOURCE = registerManaType(ShapeShifterCurseFabric.identifier("web_resource"),
            new ManaUtils.ModifierList(
                    new Pair<Identifier, Pair<Identifier, ManaUtils.Modifier>>(
                            ShapeShifterCurseFabric.identifier("base_value"),
                            new Pair<Identifier, ManaUtils.Modifier>(
                                    MC_AlwaysTrue,
                                    new ManaUtils.Modifier(100d, 1.0d, 0d)
                            )
                    )
            ),
            new ManaUtils.ModifierList(),
            EMPTY_MANA_HANDLER
    );

    // 自然回复由追猎判定每 20 tick 结算一次，不叠加 Mana 的逐 tick 回复。
    public static final Identifier SIKA_DEER_COURAGE = registerManaType(ShapeShifterCurseFabric.identifier("sika_deer_courage"),
            new ManaUtils.ModifierList(new Pair<>(ShapeShifterCurseFabric.identifier("base_value"),
                    new Pair<>(MC_AlwaysTrue, new ManaUtils.Modifier(100d, 1d, 0d)))),
            EMPTY_MANA_REGEN_MODIFIER,
            new ManaHandler().setOnServerManaChange((component, player) -> {
                // 连续扣除 0.4 时，消除浮点误差，避免恰好 25 点仍能举盾。
                double tenths = Math.round(component.getMana() * 10d) / 10d;
                if (Math.abs(component.getMana() - tenths) < 1e-9) component.Mana = tenths;
            }).setImmutable()
    );

    // 给数据包提供一个空 Modifier 资源条吧
    public static final Identifier DP_MANA = registerManaType(ShapeShifterCurseFabric.identifier("dp_mana"), EMPTY_MAX_MANA_MODIFIER, EMPTY_MANA_REGEN_MODIFIER, EMPTY_MANA_HANDLER);

    public static Identifier registerManaType(Identifier identifier, ManaUtils.ModifierList defaultMaxManaModifier, ManaUtils.ModifierList defaultManaRegenModifier, @Nullable ManaHandler handler) {
        if (defaultManaRegenModifier == null) {
            defaultManaRegenModifier = EMPTY_MANA_REGEN_MODIFIER;
        }
        if (defaultMaxManaModifier == null) {
            defaultMaxManaModifier = EMPTY_MAX_MANA_MODIFIER;
        }
        maxManaModifierRegistry.put(identifier, defaultMaxManaModifier);
        manaReginModifierRegistry.put(identifier, defaultManaRegenModifier);
        if (handler != null) {
            manaHandlerRegistry.put(identifier, handler);
        }
        return identifier;
    }


    public static Identifier registerManaConditionType(Identifier identifier, Function<PlayerEntity, Boolean> condition) {
        manaConditionTypeRegistry.put(identifier, condition);
        return identifier;
    }

    public static void register() {}

    public static @NotNull ManaUtils.ModifierList getMaxManaModifier(@Nullable Identifier identifier) {
        return maxManaModifierRegistry.getOrDefault(identifier, EMPTY_MAX_MANA_MODIFIER).copy();
    }

    public static boolean modifyMaxManaModifier(@Nullable Identifier identifier, @NotNull Consumer<ManaUtils.ModifierList> modify) {
        if (!maxManaModifierRegistry.containsKey(identifier)) {
            return false;
        }
        ManaUtils.ModifierList data = maxManaModifierRegistry.getOrDefault(identifier, EMPTY_MAX_MANA_MODIFIER);
        if (data == null) {
            data = EMPTY_MAX_MANA_MODIFIER;
        }
        if (data == EMPTY_MAX_MANA_MODIFIER) {
            data = EMPTY_MAX_MANA_MODIFIER.copy();
        }
        modify.accept(data);
        maxManaModifierRegistry.put(identifier, data);
        return true;
    }

    public static @NotNull ManaUtils.ModifierList getManaRegenModifier(@Nullable Identifier identifier) {
        return manaReginModifierRegistry.getOrDefault(identifier, EMPTY_MANA_REGEN_MODIFIER).copy();
    }

    public static boolean modifyManaRegenModifier(@Nullable Identifier identifier, @NotNull Consumer<ManaUtils.ModifierList> modify) {
        if (!manaReginModifierRegistry.containsKey(identifier)) {
            return false;
        }
        ManaUtils.ModifierList data = manaReginModifierRegistry.getOrDefault(identifier, EMPTY_MANA_REGEN_MODIFIER);
        if (data == null) {
            data = EMPTY_MANA_REGEN_MODIFIER;
        }
        if (data == EMPTY_MANA_REGEN_MODIFIER) {
            data = EMPTY_MANA_REGEN_MODIFIER.copy();
        }
        modify.accept(data);
        manaReginModifierRegistry.put(identifier, data);
        return true;
    }

    public static @Nullable ManaHandler getManaHandler(@Nullable Identifier identifier) {
        return manaHandlerRegistry.get(identifier);
    }

    // Mana Handler 就不留API了 直接改注册表吧 修改起来非常麻烦

    public static @NotNull ManaHandler getManaHandlerOrDefault(@Nullable Identifier identifier) {
        return getManaHandlerOrDefault(identifier, EMPTY_MANA_HANDLER);
    }

    public static @NotNull ManaHandler getManaHandlerOrDefault(@Nullable Identifier identifier, @NotNull ManaHandler defaultHandler) {
        return manaHandlerRegistry.getOrDefault(identifier, defaultHandler);
    }

    public static boolean ManaConditionCheck(@Nullable Identifier identifier, PlayerEntity player) {
        return manaConditionTypeRegistry.getOrDefault(identifier, (p) -> false).apply(player);
    }
}
