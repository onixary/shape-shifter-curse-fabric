package net.onixary.shapeShifterCurseFabric.recipes.altar;

import com.google.gson.*;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.*;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;
import net.onixary.shapeShifterCurseFabric.recipes.RecipeSerializerRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AltarShapelessRecipe extends AltarRecipe {
    public final Identifier id;
    public final ItemStack output;
    public final DefaultedList<Ingredient> input;
    public final @Nullable Ingredient catalyst;
    public final int recipeTime;
    public final int fuelCostPerTick;

    public final @Nullable Identifier requireAdvancement;
    public final TransferNbtSetting transferNbtSetting;

    public AltarShapelessRecipe(Identifier id, ItemStack output, DefaultedList<Ingredient> input, Ingredient catalyst, int recipeTime, int fuelCostPerTick, Identifier requireAdvancement) {
        this(id, output, input, catalyst, recipeTime, fuelCostPerTick, requireAdvancement, NO_TRANSFER_NBT);
    }

    public AltarShapelessRecipe(Identifier id, ItemStack output, DefaultedList<Ingredient> input, Ingredient catalyst, int recipeTime, int fuelCostPerTick, Identifier requireAdvancement, TransferNbtSetting transferNbtSetting) {
        this.transferNbtSetting = transferNbtSetting;
        this.id = id;
        this.output = output;
        this.input = input;
        this.recipeTime = recipeTime;
        this.catalyst = catalyst;
        this.fuelCostPerTick = fuelCostPerTick;
        this.requireAdvancement = requireAdvancement;
    }

    @Override
    public DefaultedList<Ingredient> getIngredients() {
        return input;
    }

    @Override
    public int recipeTime() {
        return recipeTime;
    }

    @Override
    public boolean canCraft(PlayerEntity player) {
        if (requireAdvancement == null) {
            return true;
        }
        if (player instanceof ServerPlayerEntity playerEntity) {
            MinecraftServer server = playerEntity.getServer();
            if (server == null) {
                return false;
            }
            Advancement advancement = server.getAdvancementLoader().get(requireAdvancement);
            if (advancement == null) {
                return false;
            }
            AdvancementProgress advancementProgress = playerEntity.getAdvancementTracker().getProgress(advancement);
            if (advancementProgress == null) {
                return false;
            }
            return advancementProgress.isDone();
        }
        return false;
    }

    @Override
    public boolean matches(SidedInventory inventory, World world) {
        if (this.catalyst != null) {
            ItemStack itemStack = inventory.getStack(9);
            if (!this.catalyst.test(itemStack)) {
                return false;
            }
        }

        RecipeMatcher recipeMatcher = new RecipeMatcher();
        int i = 0;
        for(int j = 0; j < 9; ++j) {
            ItemStack itemStack = inventory.getStack(j);
            if (!itemStack.isEmpty()) {
                ++i;
                recipeMatcher.addInput(itemStack, 1);
            }
        }

        return i == this.input.size() && recipeMatcher.match(this, (IntList)null);
    }

    @Override
    public int fuelUsage() {
        return fuelCostPerTick;
    }

    @Override
    public ItemStack craft(SidedInventory inventory, DynamicRegistryManager registryManager) {
        ItemStack result = this.getOutput(registryManager).copy();
        if (this.transferNbtSetting == null || this.transferNbtSetting.index() < 0) {
            return result;
        }
        int slot = this.resolveInputSlot(inventory, this.transferNbtSetting.index());
        if (slot < 0 || slot >= inventory.size()) {
            return result;
        }
        ItemStack source = inventory.getStack(slot);
        if (source.isEmpty()) {
            return result;
        }
        AltarRecipe.transferNbt(source, result,
                this.transferNbtSetting.transferAllNbt(),
                this.transferNbtSetting.transferNbtKeys());
        return result;
    }

    private int resolveInputSlot(SidedInventory inventory, int ingredientIndex) {
        if (ingredientIndex < 0 || ingredientIndex >= this.input.size()) {
            return -1;
        }
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (!inventory.getStack(i).isEmpty()) {
                slots.add(i);
            }
        }
        if (slots.size() != this.input.size()) {
            return -1;
        }
        int[] assignment = new int[this.input.size()];
        java.util.Arrays.fill(assignment, -1);
        boolean[] used = new boolean[slots.size()];
        if (!assign(0, inventory, slots, used, assignment)) {
            return -1;
        }
        int assigned = assignment[ingredientIndex];
        return assigned < 0 ? -1 : slots.get(assigned);
    }

    private boolean assign(int ingredientIdx, SidedInventory inventory, List<Integer> slots, boolean[] used, int[] assignment) {
        if (ingredientIdx == this.input.size()) {
            return true;
        }
        Ingredient ingredient = this.input.get(ingredientIdx);
        for (int s = 0; s < slots.size(); s++) {
            if (used[s]) {
                continue;
            }
            if (!ingredient.test(inventory.getStack(slots.get(s)))) {
                continue;
            }
            used[s] = true;
            assignment[ingredientIdx] = s;
            if (assign(ingredientIdx + 1, inventory, slots, used, assignment)) {
                return true;
            }
            used[s] = false;
            assignment[ingredientIdx] = -1;
        }
        return false;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= this.input.size();
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager registryManager) {
        return this.output;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegister.ALTAR_SHAPELESS_RECIPE;
    }

    public static class Serializer implements RecipeSerializer<AltarShapelessRecipe> {
        public AltarShapelessRecipe read(Identifier identifier, JsonObject jsonObject) {
            int time = JsonHelper.getInt(jsonObject, "time", 200);
            DefaultedList<Ingredient> defaultedList = getIngredients(JsonHelper.getArray(jsonObject, "ingredients"));
            Ingredient catalyst = null;
            if (jsonObject.has("catalyst")) {
                catalyst = Ingredient.fromJson(jsonObject.get("catalyst"), true);
            }
            Identifier requireAdvancement = null;
            if (jsonObject.has("require_advancement")) {
                requireAdvancement = new Identifier(JsonHelper.getString(jsonObject, "require_advancement"));
            }
            int fuelCost = JsonHelper.getInt(jsonObject, "fuel_cost", 1);
            if (fuelCost < 0 || (long) fuelCost * time > Integer.MAX_VALUE) {
                throw new JsonSyntaxException("Invalid altar fuel_cost");
            }
            if (defaultedList.isEmpty()) {
                throw new JsonParseException("No ingredients for altar shapeless recipe");
            } else if (defaultedList.size() > 9) {
                throw new JsonParseException("Too many ingredients for altar shapeless recipe");
            } else {
                ItemStack itemStack = ShapedRecipe.outputFromJson(JsonHelper.getObject(jsonObject, "result"));
                TransferNbtSetting transferNbtSetting = readTransferNbt(jsonObject, defaultedList.size());
                return new AltarShapelessRecipe(identifier, itemStack, defaultedList, catalyst, time, fuelCost, requireAdvancement, transferNbtSetting);
            }
        }

        private static TransferNbtSetting readTransferNbt(JsonObject json, int ingredientCount) {
            if (!json.has("transfer_nbt")) {
                return NO_TRANSFER_NBT;
            }
            JsonObject tn = JsonHelper.getObject(json, "transfer_nbt");
            int index = JsonHelper.getInt(tn, "index", 0);
            if (index < 0 || index >= ingredientCount) {
                throw new JsonSyntaxException(
                        "transfer_nbt.index " + index + " is out of range [0, " + ingredientCount + ")");
            }
            boolean transferAllNbt = JsonHelper.getBoolean(tn, "transfer_all_nbt", true);
            List<String> transferNbtKeys = null;
            if (tn.has("transfer_nbt_keys")) {
                JsonArray arr = JsonHelper.getArray(tn, "transfer_nbt_keys");
                transferNbtKeys = new ArrayList<>(arr.size());
                for (JsonElement e : arr) {
                    transferNbtKeys.add(JsonHelper.asString(e, "transfer_nbt_keys"));
                }
            }
            return new TransferNbtSetting(index, transferAllNbt, transferNbtKeys);
        }

        private static DefaultedList<Ingredient> getIngredients(JsonArray json) {
            DefaultedList<Ingredient> defaultedList = DefaultedList.of();
            for(int i = 0; i < json.size(); ++i) {
                Ingredient ingredient = Ingredient.fromJson(json.get(i), false);
                if (!ingredient.isEmpty()) {
                    defaultedList.add(ingredient);
                }
            }
            return defaultedList;
        }

        public AltarShapelessRecipe read(Identifier identifier, PacketByteBuf packetByteBuf) {
            Ingredient catalyst = null;
            if (packetByteBuf.readBoolean()) {
                catalyst = Ingredient.fromPacket(packetByteBuf);
            }
            Identifier requireAdvancement = null;
            if (packetByteBuf.readBoolean()) {
                requireAdvancement = packetByteBuf.readIdentifier();
            }
            int i = packetByteBuf.readVarInt();
            DefaultedList<Ingredient> defaultedList = DefaultedList.ofSize(i, Ingredient.EMPTY);
            for(int j = 0; j < defaultedList.size(); ++j) {
                defaultedList.set(j, Ingredient.fromPacket(packetByteBuf));
            }
            ItemStack itemStack = packetByteBuf.readItemStack();
            int time = packetByteBuf.readVarInt();
            int fuelCost = packetByteBuf.readVarInt();
            int transferInputIndex = packetByteBuf.readInt();
            boolean transferAllNbt = packetByteBuf.readBoolean();
            List<String> transferNbtKeys = null;
            int size = packetByteBuf.readInt();
            if (size > 0) {
                transferNbtKeys = new ArrayList<>(size);
                for (int l = 0; l < size; ++l) {
                    transferNbtKeys.add(packetByteBuf.readString(32767));
                }
            }
            TransferNbtSetting transferNbtSetting = new TransferNbtSetting(transferInputIndex, transferAllNbt, transferNbtKeys);
            return new AltarShapelessRecipe(identifier, itemStack, defaultedList, catalyst, time, fuelCost, requireAdvancement, transferNbtSetting);
        }

        public void write(PacketByteBuf packetByteBuf, AltarShapelessRecipe shapelessRecipe) {
            if (shapelessRecipe.catalyst != null) {
                packetByteBuf.writeBoolean(true);
                shapelessRecipe.catalyst.write(packetByteBuf);
            } else {
                packetByteBuf.writeBoolean(false);
            }
            if (shapelessRecipe.requireAdvancement != null) {
                packetByteBuf.writeBoolean(true);
                packetByteBuf.writeIdentifier(shapelessRecipe.requireAdvancement);
            } else {
                packetByteBuf.writeBoolean(false);
            }
            packetByteBuf.writeVarInt(shapelessRecipe.input.size());
            for(Ingredient ingredient : shapelessRecipe.input) {
                ingredient.write(packetByteBuf);
            }
            packetByteBuf.writeItemStack(shapelessRecipe.output);
            packetByteBuf.writeVarInt(shapelessRecipe.recipeTime);
            packetByteBuf.writeVarInt(shapelessRecipe.fuelCostPerTick);
            packetByteBuf.writeInt(shapelessRecipe.transferNbtSetting.index());
            packetByteBuf.writeBoolean(shapelessRecipe.transferNbtSetting.transferAllNbt());
            List<String> keys = shapelessRecipe.transferNbtSetting.transferNbtKeys();
            if (keys != null) {
                packetByteBuf.writeInt(keys.size());
                for (String s : keys) {
                    packetByteBuf.writeString(s);
                }
            } else {
                packetByteBuf.writeInt(0);
            }
        }
    }
}
