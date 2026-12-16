package net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateController;

import com.google.gson.JsonParser;
import dev.kosmx.playerAnim.core.data.gson.AnimationSerializing;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.onixary.shapeShifterCurseFabric.data.StaticParams;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimRegistries;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateControllerDP.OneAnimController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_form.DynamicForm;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_SikaDeer3;
import net.onixary.shapeShifterCurseFabric.player_form.forms.Form_SnowFox3_Sub_MarbledPolecat;

import java.io.IOException;

import static net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric.identifier;

public class TransformAnimationCheck {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void clipsMatchTransformDurations(TestContext c) throws IOException {
        checkClip(c, IForm.DEFAULT_TRANSFORM_ANIM_NORMAL_IN, "player_on_transform_normal_before", StaticParams.TRANSFORM_FX_DURATION_IN);
        checkClip(c, IForm.DEFAULT_TRANSFORM_ANIM_NORMAL_OUT, "player_on_transform_normal_after", StaticParams.TRANSFORM_FX_DURATION_OUT);
        checkClip(c, IForm.DEFAULT_TRANSFORM_ANIM_FERAL_IN, "player_on_transform_feral_before", StaticParams.TRANSFORM_FX_DURATION_IN);
        checkClip(c, IForm.DEFAULT_TRANSFORM_ANIM_FERAL_OUT, "player_on_transform_feral_after", StaticParams.TRANSFORM_FX_DURATION_OUT);
        checkClip(c, Form_SikaDeer3.TRANSFORM_BEFORE_CONTROLLER, "sika_deer_3_on_transform_before", StaticParams.TRANSFORM_FX_DURATION_IN);
        checkClip(c, Form_SikaDeer3.TRANSFORM_AFTER_CONTROLLER, "sika_deer_3_on_transform_after", StaticParams.TRANSFORM_FX_DURATION_OUT);
        checkClip(c, Form_SnowFox3_Sub_MarbledPolecat.TRANSFORM_BEFORE_CONTROLLER, "weasel_on_transform_before", StaticParams.TRANSFORM_FX_DURATION_IN);
        checkClip(c, Form_SnowFox3_Sub_MarbledPolecat.TRANSFORM_AFTER_CONTROLLER, "weasel_on_transform_after", StaticParams.TRANSFORM_FX_DURATION_OUT);
        c.complete();
    }

    private static void checkClip(TestContext c, AbstractAnimStateController controller, String name, int ticks) throws IOException {
        c.assertTrue(controller instanceof OneAnimController one && identifier(name).equals(one.getAnimationID()), "Controller: " + name);
        try (var stream = TransformAnimationCheck.class.getResourceAsStream("/assets/shape-shifter-curse/player_animation/" + name + ".json")) {
            c.assertTrue(stream != null, "Missing " + name);
            var clip = AnimationSerializing.deserializeAnimation(stream).get(0);
            c.assertTrue(name.equals(clip.extraData.get("name")) && !clip.isInfinite && clip.endTick == ticks, "Clip: " + name);
        }
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void formSwitchUsesBothSides(TestContext c) {
        var player = c.createMockCreativeServerPlayerInWorld();
        try {
            var data = new AnimSystem.AnimSystemData(player);
            int middle = StaticParams.TRANSFORM_FX_DURATION_IN;
            int end = middle + StaticParams.TRANSFORM_FX_DURATION_OUT;
            for (IForm form : RegPlayerForms.playerForms.values()) {
                if (form.isDynamicForm()) continue;
                String id = form.getFormID().toString();
                boolean feral = form.getBodyType() == PlayerFormBodyType.FERAL;
                var before = feral ? IForm.DEFAULT_TRANSFORM_ANIM_FERAL_IN : IForm.DEFAULT_TRANSFORM_ANIM_NORMAL_IN;
                var after = feral ? IForm.DEFAULT_TRANSFORM_ANIM_FERAL_OUT : IForm.DEFAULT_TRANSFORM_ANIM_NORMAL_OUT;
                if (form == RegPlayerForms.SIKA_DEER_3) {
                    before = Form_SikaDeer3.TRANSFORM_BEFORE_CONTROLLER;
                    after = Form_SikaDeer3.TRANSFORM_AFTER_CONTROLLER;
                } else if (form == RegPlayerForms.SNOW_FOX_3_SUB_MARBLED_POLECAT) {
                    before = Form_SnowFox3_Sub_MarbledPolecat.TRANSFORM_BEFORE_CONTROLLER;
                    after = Form_SnowFox3_Sub_MarbledPolecat.TRANSFORM_AFTER_CONTROLLER;
                }
                data.playerForm = form;
                c.assertTrue(form.getAnimStateController(player, data, AnimRegistries.ANIM_STATE_TRANSFORM_IN) == null
                        && form.getAnimStateController(player, data, AnimRegistries.ANIM_STATE_TRANSFORM_OUT) == null, "State fallback: " + id);
                for (IForm other : new IForm[]{RegPlayerForms.ORIGINAL_SHIFTER, RegPlayerForms.FERAL_CAT_SP}) {
                    String otherId = other.getFormID().toString();
                    data.playerForm = other;
                    c.assertTrue(TransformingController.resolve(player, data, 0, id, otherId) == before
                            && TransformingController.resolve(player, data, middle - 1, id, otherId) == before, "Source: " + id);
                    c.assertTrue(TransformingController.resolve(player, data, middle, otherId, id) == after
                            && TransformingController.resolve(player, data, end - 1, otherId, id) == after, "Target: " + id);
                }
            }
            c.assertTrue(TransformingController.resolve(player, data, end, null, null) == null, "Animation ends with the transformation");

            var custom = new DynamicForm(identifier("transform_test"), JsonParser.parseString("""
                    {
                      "bodyType": "FERAL",
                      "originLayerID": "origins:origin",
                      "originID": "shape-shifter-curse:form_transform_test",
                      "animDefault": {"controllerType": "shape-shifter-curse:empty_controller"},
                      "anim": {
                        "shape-shifter-curse:transform_out_state": {
                          "controllerType": "shape-shifter-curse:one_anim_controller",
                          "anim": {"animID": "shape-shifter-curse:custom_after"}
                        }
                      }
                    }
                    """).getAsJsonObject()) {
                @Override public boolean isModelExist() { return true; }
            };
            data.playerForm = custom;
            c.assertTrue(custom.getTransformAnim(player, data, false) == IForm.DEFAULT_TRANSFORM_ANIM_FERAL_IN, "Unspecified phase uses body type");
            c.assertTrue(custom.getTransformAnim(player, data, true) instanceof OneAnimController one
                    && identifier("custom_after").equals(one.getAnimationID()), "Explicit phase wins");
        } finally {
            player.discard();
        }
        c.complete();
    }
}
