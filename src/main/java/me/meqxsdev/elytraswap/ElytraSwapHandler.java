package me.meqxsdev.elytraswap;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

public class ElytraSwapHandler {
	
	public static void handleSwap(PlayerEntity player) {
		ItemStack chestItem = player.getEquippedStack(EquipmentSlot.CHEST);
		
		// Check if currently wearing elytra
		if (chestItem.isOf(Items.ELYTRA)) {
			// Try to find a chestplate in inventory
			int chestplateSlot = findChestplateSlot(player);
			if (chestplateSlot != -1) {
				ItemStack chestplate = player.getInventory().getStack(chestplateSlot);
				swapItems(player, chestItem.copy(), chestplate, chestplateSlot);
			} else {
				// No chestplate found, just remove elytra
				player.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
				addItemToInventory(player, chestItem.copy());
			}
		}
		// Check if currently wearing chestplate (armor)
		else if (!chestItem.isEmpty() && chestItem.isIn(ItemTags.CHEST_ARMOR) && !chestItem.isOf(Items.ELYTRA)) {
			// Try to find elytra in inventory
			int elytraSlot = findElytraSlot(player);
			if (elytraSlot != -1) {
				ItemStack elytra = player.getInventory().getStack(elytraSlot);
				swapItems(player, chestItem.copy(), elytra, elytraSlot);
			}
		}
		// Chest slot is empty, try to find elytra first, then chestplate
		else if (chestItem.isEmpty()) {
			int elytraSlot = findElytraSlot(player);
			if (elytraSlot != -1) {
				ItemStack elytra = player.getInventory().getStack(elytraSlot).copy();
				player.getInventory().removeStack(elytraSlot, 1);
				player.equipStack(EquipmentSlot.CHEST, elytra);
			} else {
				int chestplateSlot = findChestplateSlot(player);
				if (chestplateSlot != -1) {
					ItemStack chestplate = player.getInventory().getStack(chestplateSlot).copy();
					player.getInventory().removeStack(chestplateSlot, 1);
					player.equipStack(EquipmentSlot.CHEST, chestplate);
				}
			}
		}
	}
	
	private static int findElytraSlot(PlayerEntity player) {
		// Check all inventory slots (hotbar and main inventory)
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isOf(Items.ELYTRA)) {
				return i;
			}
		}
		return -1;
	}
	
	private static int findChestplateSlot(PlayerEntity player) {
		// Check all inventory slots (hotbar and main inventory)
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			if (stack.isIn(ItemTags.CHEST_ARMOR) && !stack.isOf(Items.ELYTRA)) {
				return i;
			}
		}
		return -1;
	}
	
	private static void swapItems(PlayerEntity player, ItemStack currentChest, ItemStack inventoryItem, int inventorySlot) {
		// Copy the inventory item before removing it
		ItemStack itemToEquip = inventoryItem.copy();
		
		// Remove the item from inventory
		player.getInventory().removeStack(inventorySlot, 1);
		
		// Equip the new item first - this properly syncs the equipment state
		player.equipStack(EquipmentSlot.CHEST, itemToEquip);
		
		// Add the old chest item to inventory after equipping new one
		addItemToInventory(player, currentChest.copy());
	}
	
	private static void addItemToInventory(PlayerEntity player, ItemStack stack) {
		if (!player.getInventory().insertStack(stack)) {
			// If inventory is full, drop the item
			player.dropItem(stack, false);
		}
	}
}