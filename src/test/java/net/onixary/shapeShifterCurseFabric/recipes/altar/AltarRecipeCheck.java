package net.onixary.shapeShifterCurseFabric.recipes.altar;

import com.google.gson.JsonParser;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.onixary.shapeShifterCurseFabric.recipes.RecipeUtils;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.onixary.shapeShifterCurseFabric.blocks.RegCustomBlock;
import net.onixary.shapeShifterCurseFabric.blocks.block_entity.AltarBlockEntity;
import net.onixary.shapeShifterCurseFabric.integration.jei.AltarIngredientExamples;
import net.onixary.shapeShifterCurseFabric.items.RegCustomItem;
import net.onixary.shapeShifterCurseFabric.util.TrinketUtils;
import io.github.apace100.apoli.power.PowerTypeRegistry;

import java.util.Arrays;
import java.util.List;

/** Runs inside Fabric's existing GameTest server: ./gradlew checkAltarRecipes */
public final class AltarRecipeCheck {
    private static final Identifier ID = new Identifier("test", "altar");

    private static final class Inventory extends SimpleInventory implements SidedInventory {
        Inventory() { super(12); }
        public int[] getAvailableSlots(Direction side) { return new int[]{0, 1, 9}; }
        public boolean canInsert(int slot, ItemStack stack, Direction side) { return true; }
        public boolean canExtract(int slot, ItemStack stack, Direction side) { return true; }
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static AltarShapelessRecipe recipe(int seconds, int fuelPerTick) {
        return new AltarShapelessRecipe.Serializer().read(ID, JsonParser.parseString("""
                {"ingredients":[{"item":"minecraft:stick"}],
                 "catalyst":{"item":"minecraft:diamond"},
                 "result":{"item":"minecraft:emerald"},"time":%d,"fuel_cost":%d}
                """.formatted(seconds * 20, fuelPerTick)).getAsJsonObject());
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void morphscaleCatalyst(TestContext context) {
        AltarBlockEntity altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
        altar.setWorld(context.getWorld());
        altar.setStack(0, new ItemStack(Items.DIAMOND_CHESTPLATE));
        var recipe = RegBuiltinAlterRecipe.MorphScaleArmorRecipe;
        check(!recipe.matches(altar, context.getWorld()), "Morphscale upgrade requires its catalyst");
        altar.setStack(9, new ItemStack(Items.NETHER_STAR));
        check(!recipe.matches(altar, context.getWorld()), "A nether star no longer substitutes for the core");
        altar.setStack(9, new ItemStack(RegCustomItem.MORPHSCALE_CATALYST_CORE));
        check(recipe.matches(altar, context.getWorld()), "New core enables equipment morphscale upgrades");
        ItemStack output = recipe.craft(altar, context.getWorld().getRegistryManager());
        check(output.isOf(Items.DIAMOND_CHESTPLATE) && output.getOrCreateNbt().getBoolean(
                net.onixary.shapeShifterCurseFabric.additional_power.IsMorphScaleItemCondition.IsMorphScaleArmorTagName),
                "Output retains equipment and gains the morphscale flag");
        recipe.consumeInputs(altar);
        check(altar.getStack(0).isEmpty(), "Equipment input consumed");
        check(altar.getStack(9).isOf(RegCustomItem.MORPHSCALE_CATALYST_CORE), "Morphscale catalyst retained");
        altar.setStack(0, output);
        check(!recipe.matches(altar, context.getWorld()), "Already upgraded equipment is rejected");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void fragrantKnotMixedFlowers(TestContext context) {
        var world = context.getWorld();
        var altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
        altar.setWorld(world);
        altar.fuelTime = 4000;
        altar.setStack(1, new ItemStack(RegCustomItem.MOONDUST_CRYSTAL_SHARD));
        int[] slots = {0, 2, 3, 5, 6, 7, 8};
        for (int slot : slots) altar.setStack(slot, new ItemStack(Items.POPPY));
        var knot = altar.nowRecipe;
        check(knot != null && knot.getOutput(world.getRegistryManager()).isOf(RegCustomItem.FRAGRANT_KNOT),
                "Seven of the same flower still work");
        long distinct = Arrays.stream(slots)
                .mapToObj(slot -> AltarIngredientExamples.forSlot(knot.getIngredients().get(slot), slot).get(0).getItem())
                .distinct().count();
        check(distinct == slots.length, "Recipe examples show seven different flowers at once");
        altar.setStack(0, new ItemStack(Items.STICK));
        check(altar.nowRecipe == null, "A non-flower cannot replace a flower");

        var flowers = List.of(Items.POPPY, Items.DANDELION, Items.ALLIUM, Items.CORNFLOWER,
                Items.SUNFLOWER, Items.LILAC, Items.PEONY);
        for (int i = 0; i < slots.length; i++) altar.setStack(slots[i], new ItemStack(flowers.get(i)));
        for (int tick = 0; tick < 100; tick++) altar.tick(world, BlockPos.ORIGIN, altar.getCachedState(), altar);
        check(altar.getStack(11).isOf(RegCustomItem.FRAGRANT_KNOT), "Small and tall flowers can be mixed");
        for (int slot : slots) check(altar.getStack(slot).isEmpty(), "Each flower is consumed");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void thornAntlerRingBooks(TestContext context) {
        var world = context.getWorld();
        var altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
        altar.setWorld(world);
        altar.fuelTime = 4000;
        for (int slot : new int[]{3, 5, 7}) altar.setStack(slot, new ItemStack(Items.VINE));
        altar.setStack(4, new ItemStack(RegCustomItem.MOONDUST_CRYSTAL_SHARD));
        ItemStack book = EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(Enchantments.MENDING, 1));
        altar.setStack(1, new ItemStack(Items.STRING));
        check(altar.nowRecipe == null, "String no longer makes the ring");
        altar.setStack(1, book);
        check(altar.nowRecipe == null, "A book without Thorns is rejected");
        for (int level = 1; level <= 3; level++) {
            altar.setStack(1, EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(Enchantments.THORNS, level)));
            check(altar.nowRecipe instanceof AltarShapedRecipe, "Thorns level " + level + " matches");
        }
        var recipe = (AltarShapedRecipe) altar.nowRecipe;
        var serializer = new AltarShapedRecipe.Serializer();
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        try {
            serializer.write(buf, recipe);
            var synced = serializer.read(recipe.getId(), buf);
            var levels = AltarIngredientExamples.forSlot(synced.input.get(1), 1).stream()
                    .map(stack -> EnchantmentHelper.get(stack).get(Enchantments.THORNS)).toList();
            check(levels.equals(List.of(1, 2, 3)), "Synced examples show all three Thorns levels, not level zero");
            altar.setStack(1, book);
            check(!synced.matches(altar, world), "Synced recipe still checks stored enchantments");
            EnchantedBookItem.addEnchantment(book, new EnchantmentLevelEntry(Enchantments.THORNS, 2));
            altar.setStack(1, book);
            check(synced.matches(altar, world), "Thorns need not be the only or first enchantment");
        } finally {
            buf.release();
        }
        for (int tick = 0; tick < 100; tick++) altar.tick(world, BlockPos.ORIGIN, altar.getCachedState(), altar);
        check(altar.getStack(11).isOf(RegCustomItem.THORN_ANTLER_RING) && altar.getStack(1).isEmpty(),
                "The altar consumes the enchanted book and produces the ring");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void enchantmentInheritance(TestContext context) {
        var registries = context.getWorld().getRegistryManager();
        for (boolean shaped : new boolean[]{false, true}) {
            var json = JsonParser.parseString("""
                    {"ingredients":[{"item":"minecraft:diamond_pickaxe"}],
                     "pattern":["P"],"key":{"P":{"item":"minecraft:diamond_pickaxe"}},
                     "transfer_nbt":{"pattern":"P","index":0,"transfer_all_nbt":false,"transfer_nbt_keys":["Enchantments"]},
                     "result":{"item":"minecraft:netherite_pickaxe"}}
                    """).getAsJsonObject();
            AltarRecipe recipe = shaped ? new AltarShapedRecipe.Serializer().read(ID, json)
                    : new AltarShapelessRecipe.Serializer().read(ID, json);
            PacketByteBuf packet = new PacketByteBuf(Unpooled.buffer());
            if (shaped) {
                new AltarShapedRecipe.Serializer().write(packet, (AltarShapedRecipe) recipe);
                recipe = new AltarShapedRecipe.Serializer().read(ID, packet);
            } else {
                new AltarShapelessRecipe.Serializer().write(packet, (AltarShapelessRecipe) recipe);
                recipe = new AltarShapelessRecipe.Serializer().read(ID, packet);
            }
            packet.release();
            Inventory inventory = new Inventory();
            ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
            tool.addEnchantment(Enchantments.UNBREAKING, 3);
            tool.addEnchantment(Enchantments.VANISHING_CURSE, 1);
            tool.setDamage(45);
            tool.setCustomName(Text.literal("Old tool"));
            inventory.setStack(8, tool);
            check(recipe.matches(inventory, context.getWorld()), "Enchanted input matches at any grid position");
            ItemStack output = recipe.craft(inventory, registries);
            check(output.getEnchantments().equals(tool.getEnchantments()), "Packet roundtrip preserves enchantments and curses");
            check(output.getDamage() == 0 && !output.hasCustomName(), "Only enchantments are inherited");
            output.addEnchantment(Enchantments.MENDING, 1);
            check(tool.getEnchantments().size() == 2 && !recipe.getOutput(registries).hasEnchantments(), "No shared mutable NBT");
            inventory.setStack(8, new ItemStack(Items.DIAMOND_PICKAXE));
            inventory.setStack(9, tool);
            check(!recipe.craft(inventory, registries).hasEnchantments(), "Unenchanted inputs and catalysts do not leak enchantments");
            json.remove("transfer_nbt");
            recipe = shaped ? new AltarShapedRecipe.Serializer().read(ID, json)
                    : new AltarShapelessRecipe.Serializer().read(ID, json);
            inventory.setStack(8, tool);
            check(!recipe.craft(inventory, registries).hasEnchantments(), "Omitted field retains old behavior");
        }
        int upgrades = 0;
        for (AltarRecipe recipe : context.getWorld().getRecipeManager().listAllOfType(RecipeUtils.ALTAR_RECIPE)) {
            String path = recipe.getId().getPath();
            if (!path.endsWith("_plus") && !path.endsWith("explosive_charm_paper")) continue;
            check(recipe instanceof AltarShapelessRecipe, "Current upgrade recipe type");
            AltarShapelessRecipe upgrade = (AltarShapelessRecipe) recipe;
            Inventory inventory = new Inventory();
            for (int i = 0; i < upgrade.input.size(); i++) {
                inventory.setStack(i, upgrade.input.get(i).getMatchingStacks()[0].copy());
            }
            ItemStack original = inventory.getStack(0);
            original.addEnchantment(Enchantments.UNBREAKING, 3);
            original.addEnchantment(Enchantments.VANISHING_CURSE, 1);
            if (upgrade.catalyst != null) inventory.setStack(9, upgrade.catalyst.getMatchingStacks()[0].copy());
            inventory.getStack(9).addEnchantment(Enchantments.MENDING, 1);
            if (!inventory.getStack(1).isEmpty()) inventory.getStack(1).addEnchantment(Enchantments.MENDING, 1);
            check(upgrade.matches(inventory, context.getWorld()), "Actual enchanted upgrade matches: " + path);
            check(upgrade.craft(inventory, registries).getEnchantments().equals(original.getEnchantments()),
                    "Actual upgrade inherits only original equipment enchantments: " + path);
            upgrades++;
        }
        check(upgrades == 13, "All 13 current equipment upgrades are configured");
        AltarBlockEntity altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
        altar.setWorld(context.getWorld());
        altar.fuelTime = 12800;
        ItemStack original = new ItemStack(RegCustomItem.BOTTLED_SNOWFALL);
        original.addEnchantment(Enchantments.UNBREAKING, 3);
        original.addEnchantment(Enchantments.VANISHING_CURSE, 1);
        original.setCustomName(Text.literal("Old bottle"));
        altar.setStack(0, original);
        altar.setStack(1, new ItemStack(Items.END_CRYSTAL));
        altar.setStack(9, new ItemStack(RegCustomItem.FROST_CATALYST_CORE));
        var saved = altar.createNbt();
        altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
        altar.readNbt(saved);
        altar.setWorld(context.getWorld());
        for (int tick = 0; tick < 800; tick++) altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
        check(altar.getStack(11).isOf(RegCustomItem.BOTTLED_SNOWFALL_PLUS), "Actual altar completes snowfall upgrade");
        check(altar.getStack(11).getEnchantments().equals(original.getEnchantments()), "Actual altar preserves enchantments after inventory reload");
        check(!altar.getStack(11).hasCustomName(), "Actual altar does not inherit names");
        check(altar.getStack(0).isEmpty() && altar.getStack(1).isEmpty(), "Upgrade inputs consumed");
        check(altar.fuelTime == 0 && altar.getStack(9).isOf(RegCustomItem.FROST_CATALYST_CORE), "Fuel consumed and catalyst retained");
        context.complete();
    }

    // @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    // public void recipes(TestContext context) {
    //     for (int[] example : new int[][]{{5, 5}, {10, 10}, {30, 16}, {60, 9}, {5, 0}}) {
    //         AltarShapelessRecipe recipe = recipe(example[0], example[1]);
    //         int total = 0;
    //         for (int tick = 0; tick < recipe.recipeTime(); tick++) {
    //             int cost = recipe.fuelUsage();
    //             check(cost >= 0, "Fuel must never be created");
    //             total += cost;
    //         }
    //         check(total == example[1] * example[0] * 20, "Exact per-tick fuel cost over full duration");
    //         PacketByteBuf packet = new PacketByteBuf(Unpooled.buffer());
    //         new AltarShapelessRecipe.Serializer().write(packet, recipe);
    //         AltarShapelessRecipe copy = new AltarShapelessRecipe.Serializer().read(ID, packet);
    //         check(copy.totalFuelUsage() == total && copy.recipeTime() == recipe.recipeTime(), "Shapeless network roundtrip");
    //         packet.release();
    //     }
//
    //     AltarShapelessRecipe recipe = recipe(30, 16);
    //     Inventory inventory = new Inventory();
    //     inventory.setStack(0, new ItemStack(Items.STICK));
    //     check(!recipe.matches(inventory, null), "A catalyst is required");
    //     inventory.setStack(9, new ItemStack(Items.DIAMOND));
    //     check(recipe.matches(inventory, null), "Correct ingredients and catalyst match");
    //     inventory.setStack(0, new ItemStack(Items.DIRT));
    //     check(!recipe.matches(inventory, null), "Same occupied slot count must not match wrong ingredients");
    //     inventory.setStack(0, new ItemStack(Items.STICK));
    //     recipe.consumeInputs(inventory);
    //     check(inventory.getStack(0).isEmpty(), "Input is consumed");
    //     check(inventory.getStack(9).isOf(Items.DIAMOND), "Catalyst is never consumed");
    //     inventory.setStack(0, new ItemStack(Items.POWDER_SNOW_BUCKET));
    //     recipe.consumeInputs(inventory);
    //     check(inventory.getStack(0).isOf(Items.BUCKET), "Frost core returns its bucket");
    //     inventory.setStack(0, new ItemStack(Items.HONEY_BOTTLE, 2));
    //     check(recipe.getExtraOutput(inventory).get(0).isOf(Items.GLASS_BOTTLE), "Stacked container inputs return extra containers");
//
    //     AltarShapedRecipe shaped = new AltarShapedRecipe.Serializer().read(ID, JsonParser.parseString("""
    //             {"pattern":["SS"],"key":{"S":{"item":"minecraft:stick"}},
    //              "result":{"item":"minecraft:emerald"},"time":600,"fuel_cost":16}
    //             """).getAsJsonObject());
    //     PacketByteBuf packet = new PacketByteBuf(Unpooled.buffer());
    //     new AltarShapedRecipe.Serializer().write(packet, shaped);
    //     AltarShapedRecipe copy = new AltarShapedRecipe.Serializer().read(ID, packet);
    //     check(copy.totalFuelUsage() == 9600 && copy.recipeTime() == 600, "Shaped network roundtrip");
    //     packet.release();
    //     Inventory shapedInventory = new Inventory();
    //     shapedInventory.setStack(0, new ItemStack(Items.STICK));
    //     check(!copy.matches(shapedInventory, null), "Repeated ingredients require both slots");
    //     shapedInventory.setStack(1, new ItemStack(Items.STICK));
    //     check(copy.matches(shapedInventory, null), "Shaped ingredients match");
//
    //     AltarShapelessRecipe legacy = new AltarShapelessRecipe.Serializer().read(ID, JsonParser.parseString("""
    //             {"ingredients":[{"item":"minecraft:stick"}],"result":{"item":"minecraft:emerald"},
    //              "time":100,"fuel_cost":3}
    //             """).getAsJsonObject());
    //     check(legacy.fuelUsage() == 3 && legacy.totalFuelUsage() == 300, "Legacy per-tick fuel remains compatible");
//
    //     // Check the actual loaded data, not only the vanilla-item fixtures above.
    //     int upgradeMappings = 0;
    //     for (var entry : TrinketUtils.accessoryPowerRegistry.entrySet()) {
    //         if (!entry.getKey().getPath().endsWith("_plus")) continue;
    //         upgradeMappings++;
    //         for (var group : entry.getValue().layerPowerAddMap.values()) {
    //             for (var powers : group.values()) {
    //                 for (Identifier id : powers) {
    //                     check(PowerTypeRegistry.get(id) != null, "Missing upgraded power: " + id);
    //                 }
    //             }
    //         }
    //     }
    //     check(upgradeMappings == 10, "All data-driven accessory mappings loaded (spindle uses its projectile hook)");
    //     check(PowerTypeRegistry.get(new Identifier("shape-shifter-curse", "form_familiar_fox_explosive_charm_paper")) != null,
    //             "Explosive charm action loaded");
    //     check(PowerTypeRegistry.get(new Identifier("shape-shifter-curse", "form_snow_fox_bottled_snowfall_plus_tool")) != null,
    //             "Upgraded snowfall action loaded");
//
    //     AltarBlockEntity altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
    //     altar.setWorld(context.getWorld());
    //     ItemStack oldHook = new ItemStack(RegCustomItem.ATTACH_HOOK);
    //     oldHook.setCustomName(Text.literal("Must not be inherited"));
    //     altar.setStack(0, oldHook);
    //     altar.setStack(9, new ItemStack(RegCustomItem.NIGHT_CATALYST_CORE));
    //     altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
    //     check(altar.progress == 0, "No progress without fuel");
    //     altar.setStack(10, new ItemStack(RegCustomItem.UNTREATED_MOONDUST, 20));
    //     // The altar preloads fuel before starting; reload currently requires a full recipe's reserve.
    //     for (int tick = 0; tick < 16; tick++) altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
    //     check(altar.progress == 0 && altar.fuelTime == 12800, "Fuel preloaded before first crafting tick");
    //     for (int tick = 0; tick < 200; tick++) altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
    //     var saved = altar.createNbt();
    //     altar = new AltarBlockEntity(BlockPos.ORIGIN, RegCustomBlock.ALTAR_BLOCK.getDefaultState());
    //     altar.readNbt(saved);
    //     altar.setWorld(context.getWorld());
    //     for (int tick = 200; tick < 799; tick++) altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
    //     check(altar.getStack(11).isEmpty(), "Upgrade takes the full 40 seconds");
    //     altar.tick(context.getWorld(), BlockPos.ORIGIN, altar.getCachedState(), altar);
    //     check(altar.getStack(11).isOf(RegCustomItem.ATTACH_HOOK_PLUS), "Correct standalone upgrade output");
    //     check(!altar.getStack(11).hasCustomName(), "No input NBT inheritance");
    //     check(altar.fuelTime == 3200 && altar.getStack(10).isEmpty(), "Exactly 16 of 20 moondust consumed; four remain as fuel");
    //     check(altar.getStack(9).isOf(RegCustomItem.NIGHT_CATALYST_CORE), "Actual catalyst retained");
    //     altar.setStack(0, new ItemStack(RegCustomItem.ATTACH_HOOK));
    //     check(altar.nowRecipe == null, "Do not overstack an upgraded accessory in the output slot");
    //     System.out.println("Altar recipe checks passed.");
    //     context.complete();
    // }
}
