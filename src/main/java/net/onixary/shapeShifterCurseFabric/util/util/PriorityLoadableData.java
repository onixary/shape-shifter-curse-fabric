package net.onixary.shapeShifterCurseFabric.util.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public interface PriorityLoadableData <T extends PriorityLoadableData<T>> {
    Identifier getID();

    int getPriority();

    boolean isOverride();

    void setID(Identifier id);

    void setPriority(int priority, boolean setDefault) throws JsonParseException;

    void setOverride(boolean override, boolean setDefault) throws JsonParseException;

    default void __loadData(Identifier idFromLoader, JsonObject json) throws JsonParseException {
        if (json.has("priority")) {
            setPriority(json.get("priority").getAsInt(), false);
        } else {
            setPriority(0, true);
        }
        if (json.has("override")) {
            setOverride(json.get("override").getAsBoolean(), false);
        } else {
            setOverride(true, true);
        }
        this.setID(json.has("id") ? new Identifier(json.get("id").getAsString()) : idFromLoader);
        loadData(json);
    }

    T createBase(@Nullable Identifier id);

    default T __createFormJson(Identifier idFromLoader, JsonObject json) throws JsonParseException {
        T base = createBase(idFromLoader);
        base.__loadData(idFromLoader, json);
        return base;
    }

    void loadData(JsonObject json) throws JsonParseException;

    void applyNonOverride(T other);
}
