package net.onixary.shapeShifterCurseFabric.networking;

import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;

public class ModPackets {
    public static final Identifier SHOW_ENTITY_MARKER = ShapeShifterCurseFabric.identifier("show_entity_marker");
    public static final Identifier SHOW_TARGET_ENTITY_MARKER = ShapeShifterCurseFabric.identifier("show_target_entity_marker");
    public static final Identifier START_WORLD_DEPTH_PULSE = ShapeShifterCurseFabric.identifier("start_world_depth_pulse");
    public static final Identifier CHANNEL = new Identifier(ShapeShifterCurseFabric.MOD_ID, "main");

    public static final Identifier VALIDATE_START_BOOK_BUTTON = new Identifier(ShapeShifterCurseFabric.MOD_ID, "validate_start_book_button");

    // 新增服务端到客户端的附件同步包
    // New server-to-client attachment sync packet
    // public static final Identifier SYNC_EFFECT_ATTACHMENT = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_effect_attachment");


    public static final Identifier SYNC_CURSED_MOON_DATA = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_cursed_moon_data");

    // 添加形态变化同步包
    public static final Identifier SYNC_FORM_CHANGE = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_form_change");

    // 添加变身状态同步包
    public static final Identifier SYNC_TRANSFORM_STATE = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_transform_state");

    // 添加Overlay效果相关的网络包
    public static final Identifier RESET_FIRST_PERSON = new Identifier(ShapeShifterCurseFabric.MOD_ID, "reset_first_person");

    // Bat attach power sync packet
    public static final Identifier SYNC_BAT_ATTACH_STATE = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_bat_attach_state");
    public static final Identifier JUMP_DETACH_REQUEST_ID = new Identifier(ShapeShifterCurseFabric.MOD_ID, "jump_detach_request");
    public static final Identifier SYNC_OTHER_PLAYER_BAT_ATTACH_STATE = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_other_player_bat_attach_state");

    // jump_event packets
    public static final Identifier JUMP_EVENT_ID = new Identifier(ShapeShifterCurseFabric.MOD_ID, "jump_event");
    public static final Identifier RELEASE_ANTLER_BLOCK = ShapeShifterCurseFabric.identifier("release_antler_block");

    public static final Identifier SPRINTING_TO_SNEAKING_EVENT_ID = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sprinting_to_sneaking_event");

    public static final Identifier SYNC_FORCE_SNEAK_STATE = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_force_sneak_state");

    public static final Identifier UPDATE_DYNAMIC_FORM = new Identifier(ShapeShifterCurseFabric.MOD_ID, "update_dynamic_form");
    public static final Identifier REMOVE_DYNAMIC_FORM_EXCEPT = new Identifier(ShapeShifterCurseFabric.MOD_ID, "remove_dynamic_form_except");

    public static final Identifier LOGIN_PACKET = new Identifier(ShapeShifterCurseFabric.MOD_ID, "login_packet");  // 我暂时没找到玩家进入服务去时的Hook，所以暂时由服务器询问来代替
    public static final Identifier UPDATE_CUSTOM_SETTING = new Identifier(ShapeShifterCurseFabric.MOD_ID, "update_custom_setting");
    public static final Identifier UPDATE_CUSTOM_COLOR = new Identifier(ShapeShifterCurseFabric.MOD_ID, "update_custom_color");

    public static final Identifier ACTIVE_VIRTUAL_TOTEM = new Identifier(ShapeShifterCurseFabric.MOD_ID, "active_virtual_totem");

    // 老版
    // public static final Identifier OLD_UPDATE_PATRON_LEVEL = new Identifier(ShapeShifterCurseFabric.MOD_ID, "old_update_patron_level");
    // public static final Identifier OLD_OPEN_PATRON_FORM_SELECT_MENU = new Identifier(ShapeShifterCurseFabric.MOD_ID, "old_open_patron_form_select_menu");
    // public static final Identifier OLD_SET_PATRON_FORM = new Identifier(ShapeShifterCurseFabric.MOD_ID, "old_set_patron_form");

    // S2C 结构: UUID-玩家UUID Boolean-是否启用动画, (仅在启用动画时包含)Identifier-动画ID, Int-动画次数. Int-动画时长
    public static final Identifier UPDATE_POWER_ANIM_DATA_TO_CLIENT = new Identifier(ShapeShifterCurseFabric.MOD_ID, "update_power_anim_data_to_client");
    // C2S 结构: Boolean-是否启用动画, (仅在启用动画时包含)Identifier-动画ID, Int-动画次数. Int-动画时长
    public static final Identifier UPDATE_POWER_ANIM_DATA_TO_SERVER = new Identifier(ShapeShifterCurseFabric.MOD_ID, "update_power_anim_data_to_server");
    // C2S 结构: UUID-玩家UUID
    public static final Identifier REQUEST_POWER_ANIM_DATA = new Identifier(ShapeShifterCurseFabric.MOD_ID, "request_power_anim_data");

    public static final Identifier SET_FORM = new Identifier(ShapeShifterCurseFabric.MOD_ID, "set_form");
    public static final Identifier OPEN_FORM_SELECT_MENU = new Identifier(ShapeShifterCurseFabric.MOD_ID, "open_form_select_menu");

    public static final Identifier SET_NO_JUMP_TICK = new Identifier(ShapeShifterCurseFabric.MOD_ID, "set_no_jump_tick");
    public static final Identifier SET_NO_MOVE_TICK = new Identifier(ShapeShifterCurseFabric.MOD_ID, "set_no_move_tick");

    public static final Identifier OPEN_FORM_COLOR_SELECT_MENU = new Identifier(ShapeShifterCurseFabric.MOD_ID, "open_form_color_select_menu");
    public static final Identifier MODIFY_FCD_DATA = new Identifier(ShapeShifterCurseFabric.MOD_ID, "modify_fcd_data");

    public static final Identifier SET_SUPER_USER_LEVEL = new Identifier(ShapeShifterCurseFabric.MOD_ID, "set_super_user_level");

    public static final Identifier ADD_PERK = new Identifier(ShapeShifterCurseFabric.MOD_ID, "add_perk");
    public static final Identifier REQUEST_PERK_AVAILABILITY = new Identifier(ShapeShifterCurseFabric.MOD_ID, "request_perk_availability");
    public static final Identifier SYNC_PERK_AVAILABILITY = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_perk_availability");
    public static final Identifier REQUEST_PERK_DATA = new Identifier(ShapeShifterCurseFabric.MOD_ID, "request_perk_data");
    public static final Identifier SYNC_PERK_DATA = new Identifier(ShapeShifterCurseFabric.MOD_ID, "sync_perk_data");
    public static final Identifier OPEN_FORM_UPGRADE_MENU = new Identifier(ShapeShifterCurseFabric.MOD_ID, "open_form_upgrade_menu");

    public static final Identifier OPEN_SELECT_SUB_FORM_MENU = new Identifier(ShapeShifterCurseFabric.MOD_ID, "open_select_sub_form_menu");
    public static final Identifier REQUEST_SET_SUB_FORM = new Identifier(ShapeShifterCurseFabric.MOD_ID, "request_set_sub_form");

    public static final Identifier REQUEST_SYNC_POWER = new Identifier(ShapeShifterCurseFabric.MOD_ID, "request_sync_power");
}
