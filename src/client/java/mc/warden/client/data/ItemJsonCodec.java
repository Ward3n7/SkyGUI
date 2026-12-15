package mc.warden.client.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * encoder and decoder for item to load the item texture, name and color from skyblock api.
 */
public final class ItemJsonCodec {
	private ItemJsonCodec() {}

	public static boolean isRegistryReady() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level != null;
	}

	public static JsonElement encode(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return JsonNull.INSTANCE;
		}
		DynamicOps<JsonElement> ops = createOps();
		if (ops == null) {
			return JsonNull.INSTANCE;
		}
		return ItemStack.CODEC.encodeStart(ops, stack).result().orElse(JsonNull.INSTANCE);
	}

	public static ItemStack decode(JsonElement el) {
		if (el == null || el.isJsonNull() || !el.isJsonObject()) {
			return ItemStack.EMPTY;
		}
		DynamicOps<JsonElement> ops = createOps();
		if (ops == null) {
			return ItemStack.EMPTY;
		}
		return ItemStack.CODEC.parse(ops, el).result().orElse(ItemStack.EMPTY);
	}

	public static JsonArray encodeArray(ItemStack[] items) {
		JsonArray arr = new JsonArray();
		for (ItemStack stack : items) {
			arr.add(encode(stack));
		}
		return arr;
	}

	public static ItemStack[] decodeArray(JsonArray arr, int length) {
		ItemStack[] items = new ItemStack[length];
		for (int i = 0; i < length; i++) {
			items[i] = ItemStack.EMPTY;
		}
		if (arr != null) {
			for (int i = 0; i < Math.min(length, arr.size()); i++) {
				items[i] = decode(arr.get(i));
			}
		}
		return items;
	}

	private static DynamicOps<JsonElement> createOps() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return null;
		}
		return mc.level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
	}
}
