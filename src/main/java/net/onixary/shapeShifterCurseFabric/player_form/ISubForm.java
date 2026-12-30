package net.onixary.shapeShifterCurseFabric.player_form;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import net.onixary.shapeShifterCurseFabric.player_form.ability.IModifyLayer;
import net.onixary.shapeShifterCurseFabric.player_form.ability.RegModifyLayers;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.shapeShifterCurseFabric.player_form.utils.PlayerFormComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface ISubForm extends IForm {
    default Boolean isSubForm() {
        return true;
    }

    @Nullable IForm getMasterForm();

    @Nullable Pair<List<Identifier>, List<Identifier>> getLayerModifier();

    @Override
    default void onTransform_Finish(PlayerEntity player) {
        PlayerFormComponent pfc = PlayerFormComponent.COMPONENT.get(player);
        pfc.setFallbackForm(this.getMasterForm().getFormID());
    }

    @Override
    default void onRegister() {
        IForm masterForm = this.getMasterForm();
        if (masterForm != null) {
            RegPlayerForms.registerSubForm(masterForm, this);
        }
    }

    @Override
    default @Nullable IModifyLayer getModifyLayer(PlayerEntity player) {
        IForm masterForm = this.getMasterForm();
        if (masterForm != null) {
            return masterForm.getModifyLayer(player);
        }
        throw new RuntimeException("Master form is null");
    }

    default @Nullable IModifyLayer getSubFormModifyLayers(PlayerEntity player) {
        Identifier formID = this.getFormID();
        Identifier layerID = Identifier.of(formID.getNamespace(), "form/" + formID.getPath());
        @Nullable IModifyLayer layer = RegModifyLayers.get(layerID);
        return layer;
    }
}
