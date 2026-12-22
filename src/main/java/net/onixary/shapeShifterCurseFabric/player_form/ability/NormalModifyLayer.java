package net.onixary.shapeShifterCurseFabric.player_form.ability;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.entity.player.PlayerEntity;

public class NormalModifyLayer implements IModifyLayer {
    @Override
    public void modify(PowerCalcContext context, PlayerEntity player) {

    }

    public void loadFormJson(JsonObject json) throws JsonParseException {
        // TODO
    }
}
