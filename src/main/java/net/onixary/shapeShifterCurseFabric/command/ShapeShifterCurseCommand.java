package net.onixary.shapeShifterCurseFabric.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.cursed_moon.CursedMoon;
import net.onixary.shapeShifterCurseFabric.mana.RegManaComponent;
import net.onixary.shapeShifterCurseFabric.minion.RegPlayerMinionComponent;
import net.onixary.shapeShifterCurseFabric.networking.ModPacketsS2CServer;
import net.onixary.shapeShifterCurseFabric.perk.PerkUtils;
import net.onixary.shapeShifterCurseFabric.perk.RegPerks;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.skin.RegPlayerSkinComponent;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import net.onixary.shapeShifterCurseFabric.player_form.utils.TransformManager;
import net.onixary.shapeShifterCurseFabric.status_effects.attachment.EffectManager;
import net.onixary.shapeShifterCurseFabric.util.FormColorData;
import net.onixary.shapeShifterCurseFabric.util.FormTextureUtils;
import net.onixary.shapeShifterCurseFabric.util.SuperUserUtils;
import net.onixary.shapeShifterCurseFabric.util.Verify.DebuggerUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ShapeShifterCurseCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher){
        dispatcher.register(
                literal("shape_shifter_curse")
                        .then(PerkCommand.builder())
                        .then(literal("set_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.setForm(context, Text.translatable("command.shape_shifter_curse.no_permission_form")))
                                        )
                                )
                        )
                        .then(literal("transform_to_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.transformToForm(context, Text.translatable("command.shape_shifter_curse.no_permission_form")))
                                        )
                                )
                        )
                        .then(literal("set_dynamic_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_DYNAMIC_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.setForm(context, Text.translatable("command.shape_shifter_curse.no_permission_dynamic_form")))
                                        )
                                )
                        )
                        .then(literal("transform_to_dynamic_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_DYNAMIC_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.transformToForm(context, Text.translatable("command.shape_shifter_curse.no_permission_dynamic_form")))
                                        )
                                )
                        )
                        .then(literal("set_sub_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_SUB_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.setForm(context, Text.translatable("command.shape_shifter_curse.no_permission_sub_form")))
                                        )
                                )
                        )
                        .then(literal("transform_to_sub_form").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("target", EntityArgumentType.player())
                                        .then(argument("form", new FormArgumentType(FormArgumentType.SET_SUB_FORM_ARG))
                                                .executes(context -> ShapeShifterCurseCommand.transformToForm(context, Text.translatable("command.shape_shifter_curse.no_permission_sub_form")))
                                        )
                                )
                        )
                        .then(literal("jump_to_next_cursed_moon").requires(cs -> cs.hasPermissionLevel(2))
                                .executes(ShapeShifterCurseCommand::jumpToNextCursedMoon)
                        )
                        .then(literal("world_time").requires(cs -> cs.hasPermissionLevel(2))
                                .then(literal("set").then(argument("time", IntegerArgumentType.integer())
                                        .executes(ShapeShifterCurseCommand::setWorldTime))
                                )
                                .then(literal("add").then(argument("time", IntegerArgumentType.integer())
                                        .executes(ShapeShifterCurseCommand::addWorldTime))
                                )
                        )
                        .then(literal("adjust_feral_item_loc").requires(cs -> cs.hasPermissionLevel(2))
                                .then(argument("rot_center", Vec3ArgumentType.vec3())
                                        .then(argument("pos_offset", Vec3ArgumentType.vec3())
                                                .then(argument("euler_x", FloatArgumentType.floatArg())
                                                        .executes(ShapeShifterCurseCommand::adjustFeralItemLoc)
                                                )
                                        )
                                )
                        )
                        .then(literal("keep_original_skin").requires(cs -> cs.hasPermissionLevel(0))
                                .then(argument("value", BoolArgumentType.bool())
                                        .executes(ShapeShifterCurseCommand::setPlayerSkin)
                                )
                        )
                        .then(literal("set_form_color").requires(cs -> cs.hasPermissionLevel(0))
                                .executes(ShapeShifterCurseCommand::logFormColorSetting)
                                .then(argument("enable", BoolArgumentType.bool())
                                        .executes(ShapeShifterCurseCommand::setFormColorEnable)
                                        .then(argument("primaryColorRGBA", StringArgumentType.string())
                                                .then(argument("accentColor1RGBA", StringArgumentType.string())
                                                        .then(argument("accentColor2RGBA", StringArgumentType.string())
                                                                .then(argument("eyeColor", StringArgumentType.string())
                                                                        .then(argument("primaryGreyReverse", BoolArgumentType.bool())
                                                                                .then(argument("accent1GreyReverse", BoolArgumentType.bool())
                                                                                        .then(argument("accent2GreyReverse", BoolArgumentType.bool())
                                                                                                .executes(ShapeShifterCurseCommand::setFormColor)
                                                                                        )
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(literal("debug")
                                .then(literal("dev_command").executes(ShapeShifterCurseCommand::devCommand))
                                .then(literal("clear_player_form_data")
                                        .then(argument("target", EntityArgumentType.player())
                                                .executes(ShapeShifterCurseCommand::clearPlayerFormData)
                                        )
                                )
                                .then(literal("clear_player_skin_data")
                                        .then(argument("target", EntityArgumentType.player())
                                                .executes(ShapeShifterCurseCommand::clearPlayerSkinData)
                                        )
                                )
                                .then(literal("clear_player_minion_data")
                                        .then(argument("target", EntityArgumentType.player())
                                                .executes(ShapeShifterCurseCommand::clearPlayerMinionData)
                                        )
                                )
                                .then(literal("clear_player_mana_data")
                                        .then(argument("target", EntityArgumentType.player())
                                                .executes(ShapeShifterCurseCommand::clearPlayerManaData)
                                        )
                                )
                                .then(literal("su")
                                        .then(argument("level", IntegerArgumentType.integer(-1, 4))
                                                .executes(ShapeShifterCurseCommand::SU_Command)
                                        )
                                )
                                .then(literal("set_form")
                                        .then(argument("target", EntityArgumentType.player())
                                                .then(argument("form", new FormArgumentType(FormArgumentType.ALL_FORM_ARG))
                                                        .executes(ShapeShifterCurseCommand::setDebugForm)
                                                )
                                        )
                                )
                                .then(literal("reupload_auth_file")
                                        .executes(ShapeShifterCurseCommand::requestNewAuthData)
                                )
                        )
                        .then(literal("patron_info").requires(cs -> cs.hasPermissionLevel(0))
                                .executes(ShapeShifterCurseCommand::logPatronInfo)
                        )
                        .then(literal("form_color").requires(cs -> cs.hasPermissionLevel(0))
                                .then(literal("menu").executes(ShapeShifterCurseCommand::FC_Menu))
                                .then(literal("save")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("form", "global", "form_default"))
                                                .then(argument("slot_name", StringArgumentType.string())
                                                        .executes(ShapeShifterCurseCommand::FC_Save)
                                                        .then(argument("form", new FormArgumentType(FormArgumentType.ALL_FORM_ARG))
                                                                .executes(ShapeShifterCurseCommand::FC_Save)
                                                        )
                                                )
                                        )
                                )
                                .then(literal("load")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("form", "global", "form_default"))
                                                .then(argument("slot_name", StringArgumentType.string())
                                                        .executes(ShapeShifterCurseCommand::FC_Load)
                                                        .then(argument("form", new FormArgumentType(FormArgumentType.ALL_FORM_ARG))
                                                                .executes(ShapeShifterCurseCommand::FC_Load)
                                                        )
                                                )
                                        )
                                )
                                .then(literal("delete")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("form", "global", "form_default"))
                                                .then(argument("slot_name", StringArgumentType.string())
                                                        .executes(ShapeShifterCurseCommand::FC_Delete)
                                                        .then(argument("form", new FormArgumentType(FormArgumentType.ALL_FORM_ARG))
                                                                .executes(ShapeShifterCurseCommand::FC_Delete)
                                                        )
                                                )
                                        )
                                )
                                .then(literal("config")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("enable_default_color"))
                                                .executes(ShapeShifterCurseCommand::FC_Config)
                                        )
                                )
                                .then(literal("list")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("form", "global", "form_default"))
                                                .executes(ShapeShifterCurseCommand::FC_List)
                                                .then(argument("form", new FormArgumentType(FormArgumentType.ALL_FORM_ARG))
                                                        .executes(ShapeShifterCurseCommand::FC_List)
                                                )
                                        )
                                )
                                .then(literal("to_chat")
                                        .then(argument("type", new MiscArgumentType.Enum_ArgumentType("local", "server"))
                                                .then(argument("message_type", new MiscArgumentType.Enum_ArgumentType("raw", "command"))
                                                        .then(argument("encode_type", new MiscArgumentType.Enum_ArgumentType("base64", "hex"))
                                                                .executes(ShapeShifterCurseCommand::FC_ToChat)
                                                        )
                                                )
                                        )
                                )
                                .then(literal("set_color_from_string")
                                        .then(argument("color_string", StringArgumentType.string())
                                                .executes(ShapeShifterCurseCommand::FC_SetColorFromString)
                                        )
                                )
                        )
        );
    }

    private static int setForm(CommandContext<ServerCommandSource> commandContext, Text failText) throws CommandSyntaxException {
        // set form without transform effect
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        IForm form = FormArgumentType.getForm(commandContext, "form");
        ServerCommandSource serverCommandSource = commandContext.getSource();
        if (form == null) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.invalid_form_id"));
            return 0;
        }
        try {
            boolean success = TransformManager.forceTransform(target, form, true);
            if (!success) {
                commandContext.getSource().sendError(failText);
            }
        }
        catch (Exception e){
            // 调试时在此打断点
            ShapeShifterCurseFabric.LOGGER.error("Exception when set form", e);
            throw e;
        }

        return 1;

    }

    private static int transformToForm(CommandContext<ServerCommandSource> commandContext, Text failText) throws CommandSyntaxException {
        // this with transform effect
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        IForm form = FormArgumentType.getForm(commandContext, "form");
        ServerCommandSource serverCommandSource = commandContext.getSource();
        if (form == null) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.invalid_form_id"));
            return 0;
        }
        try {
            boolean success = TransformManager.forceTransform(target, form, false);
            if (!success) {
                commandContext.getSource().sendError(failText);
            }
        }
        catch (Exception e){
            // 调试时在此打断点
            ShapeShifterCurseFabric.LOGGER.error("Exception when transform form", e);
            throw e;
        }
        return 1;
    }

    private static int jumpToNextCursedMoon(CommandContext<ServerCommandSource> commandContext) {
        ServerWorld world = commandContext.getSource().getWorld();
        CursedMoon.forceTriggerCursedMoon(world);
        ServerCommandSource serverCommandSource = commandContext.getSource();
        serverCommandSource.sendFeedback(() -> Text.translatable("command.shape_shifter_curse.set_cursed_moon"), true);
        return 1;
    }

    private static int adjustFeralItemLoc(CommandContext<ServerCommandSource> commandContext) {
        Vec3d rotCenter = Vec3ArgumentType.getVec3(commandContext, "rot_center");
        Vec3d posOffset = Vec3ArgumentType.getVec3(commandContext, "pos_offset");
        float eulerX = FloatArgumentType.getFloat(commandContext, "euler_x");
        ShapeShifterCurseFabric.feralItemCenter = rotCenter;
        ShapeShifterCurseFabric.feralItemPosOffset = posOffset;
        ShapeShifterCurseFabric.feralItemEulerX = eulerX;
        ServerCommandSource serverCommandSource = commandContext.getSource();
        serverCommandSource.sendFeedback(() -> Text.translatable("command.shape_shifter_curse.location_adjusted", rotCenter, posOffset, eulerX), true);
        return 1;
    }

    private static int setPlayerSkin(CommandContext<ServerCommandSource> commandContext) {
        try {
            ServerPlayerEntity player = commandContext.getSource().getPlayer();
            boolean newSetting = BoolArgumentType.getBool(commandContext, "value");
            RegPlayerSkinComponent.SKIN_SETTINGS.get(player).setKeepOriginalSkin(newSetting);
            RegPlayerSkinComponent.SKIN_SETTINGS.sync(player);
            String message = newSetting
                    ? "Successfully set to use your original skin!"
                    : "Successfully set to use built-in skin!";
            player.sendMessage(Text.literal(message), false);

            return 1;
        } catch (Exception e) {
            // 处理其他可能的错误
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.error_change_skin", e.getMessage()));
            ShapeShifterCurseFabric.LOGGER.error("Error when change player skin: ", e);
            return 0;
        }
    }

    private static String getColorHexFormABGR(int color) {
        int ARGB = FormTextureUtils.ABGR2ARGB(color);
        String String = Integer.toHexString(ARGB);
        if (String.length() < 8) {
            return "00000000".substring(0, 8 - String.length()) + String;
        }
        return String;
    }

    private static int logFormColorSetting(CommandContext<ServerCommandSource> commandContext) {
        try {
            ServerPlayerEntity player = commandContext.getSource().getPlayer();
            if (player == null) {
                commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.must_be_player"));
                return 0;
            }
            String message = "Form color setting: \n";
            message += "Enable: " + RegPlayerSkinComponent.SKIN_SETTINGS.get(player).isEnableFormColor() + "\n";
            message += "Primary Color ARGB: " + getColorHexFormABGR(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getPrimaryColor()) + "\n";
            message += "Accent Color 1 ARGB: " + getColorHexFormABGR(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getAccentColor1()) + "\n";
            message += "Accent Color 2 ARGB: " + getColorHexFormABGR(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getAccentColor2()) + "\n";
            message += "Eye Color A ARGB: " + getColorHexFormABGR(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getEyeColorA()) + "\n";
            message += "Eye Color B ARGB: " + getColorHexFormABGR(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getEyeColorB()) + "\n";
            message += "Primary Grey Reverse: " + RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getPrimaryGreyReverse() + "\n";
            message += "Accent 1 Grey Reverse: " + RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getAccent1GreyReverse() + "\n";
            message += "Accent 2 Grey Reverse: " + RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor().getAccent2GreyReverse() + "\n";
            player.sendMessage(Text.literal(message), false);
            return 1;
        }
        catch (Exception e) {
            // 处理其他可能的错误
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.error_log_form_color", e.getMessage()));
            ShapeShifterCurseFabric.LOGGER.error("Error when log player form color: ", e);
            return 0;
        }
    }

    private static int setFormColorEnable(CommandContext<ServerCommandSource> commandContext) {
        try {
            ServerPlayerEntity player = commandContext.getSource().getPlayer();
            if (player == null) {
                commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.must_be_player"));
                return 0;
            }
            boolean enable = BoolArgumentType.getBool(commandContext, "enable");
            RegPlayerSkinComponent.SKIN_SETTINGS.get(player).setEnableFormColor(enable);
            RegPlayerSkinComponent.SKIN_SETTINGS.sync(player);
            return 1;
        } catch (Exception e) {
            // 处理其他可能的错误
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.error_change_form_color", e.getMessage()));
            ShapeShifterCurseFabric.LOGGER.error("Error when change player form color: ", e);
            return 0;
        }
    }

    private static int setFormColor(CommandContext<ServerCommandSource> commandContext) {
        try {
            ServerPlayerEntity player = commandContext.getSource().getPlayer();
            if (player == null) {
                commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.must_be_player"));
                return 0;
            }
            boolean enable = BoolArgumentType.getBool(commandContext, "enable");
            String primaryColorRGBA = StringArgumentType.getString(commandContext, "primaryColorRGBA");
            String accentColor1RGBA = StringArgumentType.getString(commandContext, "accentColor1RGBA");
            String accentColor2RGBA = StringArgumentType.getString(commandContext, "accentColor2RGBA");
            String eyeColorA = StringArgumentType.getString(commandContext, "eyeColorA");
            String eyeColorB = StringArgumentType.getString(commandContext, "eyeColorB");
            if (!RegPlayerSkinComponent.SKIN_SETTINGS.get(player).setFormColor(primaryColorRGBA, accentColor1RGBA, accentColor2RGBA, eyeColorA, eyeColorB, BoolArgumentType.getBool(commandContext, "primaryGreyReverse"), BoolArgumentType.getBool(commandContext, "accent1GreyReverse"), BoolArgumentType.getBool(commandContext, "accent2GreyReverse"))) {
                commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.invalid_color_format"));
                return 0;
            }
            RegPlayerSkinComponent.SKIN_SETTINGS.get(player).setEnableFormColor(enable);
            RegPlayerSkinComponent.SKIN_SETTINGS.sync(player);
            return 1;
        } catch (Exception e) {
            // 处理其他可能的错误
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.error_change_form_color", e.getMessage()));
            ShapeShifterCurseFabric.LOGGER.error("Error when change player form color: ", e);
            return 0;
        }
    }

    private static int logPatronInfo(CommandContext<ServerCommandSource> commandContext) {
        // try {
        //     ServerPlayerEntity player = commandContext.getSource().getPlayer();
        //     if (player == null) {
        //         commandContext.getSource().sendError(Text.literal("Must be a player!"));
        //         return 0;
        //     }
        //     PatronDataSegment patronDataSegment = PatronDataSegment.getPatronDataSegment(player);
        //     StringBuilder message = new StringBuilder("Patron Info:\n");
        //     message.append("UUID: ").append(player.getUuid()).append("\n");
        //     message.append("Patron Level: ").append(patronDataSegment != null ? patronDataSegment.getLevel() : 0).append("\n");
        //     if (patronDataSegment != null) {
        //         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        //         long expireTime = patronDataSegment.getExpireTime();
        //         message.append("Expire Time: ").append(LocalDateTime.ofInstant(Instant.ofEpochSecond(expireTime), ZoneId.systemDefault()).format(formatter)).append("\n");
        //     }
        //     // message.append("\n");
        //     player.sendMessage(Text.literal(message.toString()), false);
        // } catch (Exception e) {
        //     // 处理其他可能的错误
        //     commandContext.getSource().sendError(Text.literal("Error when log player patron info: " + e.getMessage()));
        //     ShapeShifterCurseFabric.LOGGER.error("Error when log player patron info: ", e);
        // }
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.must_be_player"));
            return 0;
        }
        StringBuilder message = new StringBuilder("Patron Feature Are Disable By Developer\n");
        player.sendMessage(Text.literal(message.toString()), false);
        return 1;
    }

    // private static int logPatronInfo(CommandContext<ServerCommandSource> commandContext) {
    //     if (!PatronUtils.EnablePatronFeature) {
    //         commandContext.getSource().sendError(Text.literal("Patron feature is disabled!"));
    //         return 0;
    //     }
    //     try {
    //         ServerPlayerEntity player = commandContext.getSource().getPlayer();
    //         if (player == null) {
    //             commandContext.getSource().sendError(Text.literal("Must be a player!"));
    //             return 0;
    //         }
    //         StringBuilder message = new StringBuilder("Patron Info:\n");
    //         message.append("UUID: ").append(player.getUuid()).append("\n");
    //         message.append("Patron Level: ").append(PatronUtils.PatronLevels.getOrDefault(player.getUuid(), 0)).append("\n");
    //         message.append("Available FormID: ");
    //         for (Identifier formID : getAvailableForms(player)) {
    //             message.append(formID.toString()).append(" ");
    //         }
    //         message.append("\n");
    //         player.sendMessage(Text.literal(message.toString()), false);
    //     } catch (Exception e) {
    //         // 处理其他可能的错误
    //         commandContext.getSource().sendError(Text.literal("Error when log player patron info: " + e.getMessage()));
    //         ShapeShifterCurseFabric.LOGGER.error("Error when log player patron info: ", e);
    //     }
    //     return 1;
    // }
//
    // // 仅用于logPatronInfo 使用
    // private static List<Identifier> getAvailableForms(ServerPlayerEntity player) {
    //     List<Identifier> availableForms = new ArrayList<>();
    //     for (Identifier formID : RegPlayerForms.dynamicPlayerForms) {
    //         IForm form = RegPlayerForms.getPlayerForm(formID);
    //         if (form instanceof DynamicForm pfd) {
    //             if (pfd.IsPatronForm && pfd.IsPlayerCanUse(player)) {
    //                 if (!availableForms.contains(formID)) {
    //                     availableForms.add(formID);
    //                 }
    //             }
    //         }
    //     }
    //     return availableForms;
    // }

    private static int setWorldTime(CommandContext<ServerCommandSource> commandContext) {
        ServerWorld world = commandContext.getSource().getWorld();
        world.setTimeOfDay(IntegerArgumentType.getInteger(commandContext, "time"));
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.world_time_set", commandContext.getSource().getWorld().getTimeOfDay());}, false);
        return 1;
    }

    private static int addWorldTime(CommandContext<ServerCommandSource> commandContext) {
        ServerWorld world = commandContext.getSource().getWorld();
        long TargetTime = world.getTimeOfDay() + IntegerArgumentType.getInteger(commandContext, "time");
        world.setTimeOfDay(TargetTime);
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.world_time_set", TargetTime);}, false);
        return 1;
    }

    private static int devCommand(CommandContext<ServerCommandSource> commandContext) {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 1)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerWorld world = commandContext.getSource().getWorld();
        if (player == null) {
            return 0;
        }
        try {
            List<Identifier> PerkTrees = new ArrayList<>(RegPerks.PerkTreeRegistry.keySet());
            Identifier nowPerkTree = PerkUtils.getPlayerNowPerkTreeID(player);
            int index = PerkTrees.indexOf(nowPerkTree);
            if (index == -1) {
                index = 0;
            }
            index = (index + 1) % PerkTrees.size();
            PerkUtils.setPlayerNowPerkTreeID(player, PerkTrees.get(index));
        } catch (Exception e) {
            ShapeShifterCurseFabric.LOGGER.error("Error Dev Command", e);
            return 0;
        }
        return 1;
    }


    private static int clearPlayerFormData(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 1)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        PlayerFormComponent.COMPONENT.get(target).clear();
        PlayerFormComponent.COMPONENT.sync(target);
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.form_data_cleared");}, false);
        return 1;
    }

    private static int clearPlayerSkinData(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 1)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        RegPlayerSkinComponent.SKIN_SETTINGS.get(target).clear();
        RegPlayerSkinComponent.SKIN_SETTINGS.sync(target);
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.skin_data_cleared");}, false);
        return 1;
    }

    private static int clearPlayerMinionData(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 1)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        RegPlayerMinionComponent.PLAYER_MINION_DATA.get(target).clear();
        RegPlayerMinionComponent.PLAYER_MINION_DATA.sync(target);
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.minion_data_cleared");}, false);
        return 1;
    }

    private static int clearPlayerManaData(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 1)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        RegManaComponent.MANA.get(target).clear();
        RegManaComponent.MANA.sync(target);
        commandContext.getSource().sendFeedback(() -> {return Text.translatable("command.shape_shifter_curse.mana_data_cleared");}, false);
        return 1;
    }

    private static int FC_Menu(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        ModPacketsS2CServer.sendOpenFCSMenu(player);
        return 1;
    }

    private static int FC_Save(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        Identifier formID = null;
        try {
            formID = commandContext.getArgument("form", Identifier.class);
        } catch (Exception e) {
            formID = FormUtils.getPlayerForm(player).getFormID();
        }
        String type = commandContext.getArgument("type", String.class);
        String slotName = commandContext.getArgument("slot_name", String.class);
        ModPacketsS2CServer.sendModifyFCDData(player, "save", formID, type, slotName, "", "");
        return 1;
    }

    private static int FC_Load(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        Identifier formID = null;
        try {
            formID = commandContext.getArgument("form", Identifier.class);
        } catch (Exception e) {
            formID = FormUtils.getPlayerForm(player).getFormID();
        }
        String type = commandContext.getArgument("type", String.class);
        String slotName = commandContext.getArgument("slot_name", String.class);
        ModPacketsS2CServer.sendModifyFCDData(player, "load", formID, type, slotName, "", "");
        return 1;
    }

    private static int FC_Delete(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        Identifier formID = null;
        try {
            formID = commandContext.getArgument("form", Identifier.class);
        } catch (Exception e) {
            formID = FormUtils.getPlayerForm(player).getFormID();
        }
        String type = commandContext.getArgument("type", String.class);
        String slotName = commandContext.getArgument("slot_name", String.class);
        ModPacketsS2CServer.sendModifyFCDData(player, "delete", formID, type, slotName, "", "");
        return 1;
    }

    private static final Identifier NO_ID = ShapeShifterCurseFabric.identifier("empty");

    private static int FC_Config(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        String type = commandContext.getArgument("type", String.class);
        ModPacketsS2CServer.sendModifyFCDData(player, "config", NO_ID, type, "", "", "");
        return 1;
    }

    private static int FC_List(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        Identifier formID = null;
        try {
            formID = commandContext.getArgument("form", Identifier.class);
        } catch (Exception e) {
            formID = FormUtils.getPlayerForm(player).getFormID();
        }
        String type = commandContext.getArgument("type", String.class);
        ModPacketsS2CServer.sendModifyFCDData(player, "list", formID, type, "", "", "");
        return 1;
    }

    private static int FC_ToChat(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        String type = commandContext.getArgument("type", String.class);
        String messageType = commandContext.getArgument("message_type", String.class);
        String encodeType = commandContext.getArgument("encode_type", String.class);
        FormTextureUtils.ColorSetting colorSetting = FormColorData.ABGR2ARGB(RegPlayerSkinComponent.SKIN_SETTINGS.get(player).getFormColor());
        String Data = "";
        switch (encodeType) {
            case "base64" -> {
                Data = FormColorData.ColorSettingtoString(colorSetting, true);
            }
            case "hex" -> {
                Data = FormColorData.ColorSettingtoString(colorSetting, false);
            }
        }
        switch (messageType) {
            case "raw" -> {
            }
            case "command" -> {
                Data = "/shape_shifter_curse form_color set_color_from_string \"" + Data + "\"";
            }
        }
        Text text = Text.translatable("message.shape-shifter-curse.form_color_data", player.getName());
        text = FormColorData.appendCopyableText(text, Data);
        switch (type) {
            case "local" -> {
                player.sendMessage(text, false);
            }
            case "server" -> {
                Objects.requireNonNull(player.getServer()).getPlayerManager().broadcast(text, false);
            }
        }
        return 1;
    }

    private static int FC_SetColorFromString(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        String colorSettingString = commandContext.getArgument("color_string", String.class);
        try {
            FormTextureUtils.ColorSetting colorSetting = FormColorData.ColorSettingFormString(colorSettingString);
            if (colorSetting != null) {
                RegPlayerSkinComponent.SKIN_SETTINGS.get(player).setFormColor(FormColorData.ARGB2ABGR(colorSetting));
                RegPlayerSkinComponent.SKIN_SETTINGS.sync(player);
                return 1;
            }
        } catch (Exception e) {
            player.getCommandSource().sendError(Text.translatable("command.shape_shifter_curse.error_apply_color"));
            return 0;
        }
        return 0;
    }

    private static int SU_Command(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        // 需要开启配置后才能使用 毕竟如果还允许权限2 那么就能实现提权了
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 2)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        if (player == null) {
            return 0;
        }
        int level = commandContext.getArgument("level", Integer.class);
        try {
            SuperUserUtils.setSULevel(player, level);
            player.getServer().getPlayerManager().sendCommandTree(player);
            player.getCommandSource().sendFeedback(() -> Text.translatable("command.shape_shifter_curse.set_su_level", level), false);
        } catch (Exception e) {
            player.getCommandSource().sendError(Text.translatable("command.shape_shifter_curse.error_set_su_level"));
            return 0;
        }
        return 1;
    }

    private static int setDebugForm(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (!DebuggerUtils.canExecute(commandContext, player, 3)) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.no_permission"));
            return 0;
        }
        ServerPlayerEntity target = EntityArgumentType.getPlayer(commandContext, "target");
        IForm form = FormArgumentType.getForm(commandContext, "form");
        ServerCommandSource serverCommandSource = commandContext.getSource();
        if (form == null) {
            commandContext.getSource().sendError(Text.translatable("command.shape_shifter_curse.invalid_form_id"));
            return 0;
        }
        try {
            EffectManager.clearTransformativeEffect(target);
            FormUtils._setForm(target, form);
            FormUtils.updateFormHistory(target, form);
            TransformManager.sendClientFirstPersonReset(target);
        }
        catch (Exception e){
            // 调试时在此打断点
            ShapeShifterCurseFabric.LOGGER.error("Exception when set form", e);
            throw e;
        }
        return 1;
    }

    private static int requestNewAuthData(CommandContext<ServerCommandSource> commandContext) throws CommandSyntaxException {
        ServerPlayerEntity player = commandContext.getSource().getPlayer();
        if (player == null) {
            return 0;
        }
        try {
            ModPacketsS2CServer.requestPatronAuthFile(player, true);
        } catch (Exception e) {
            player.getCommandSource().sendError(Text.translatable("command.shape_shifter_curse.error_request_auth_file"));
            return 0;
        }
        return 1;
    }
}
