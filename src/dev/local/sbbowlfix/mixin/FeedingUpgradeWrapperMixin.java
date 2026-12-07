package dev.local.sbbowlfix.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.feeding.FeedingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.util.InventoryHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/*
 * Minecraft members are written with their SRG runtime names because this is compiled directly
 * against the server's srg jar (no ForgeGradle / reobf step):
 *   m_21223_ getHealth   m_21233_ getMaxHealth   m_150109_ getInventory   m_21205_ getMainHandItem
 *   f_35974_ items       f_35977_ selected       m_41619_ isEmpty         m_41777_ copy
 *   m_41764_ setCount    m_41774_ shrink         m_41682_ use             m_19089_ getResult
 *   m_41720_ getItem     m_5922_ finishUsingItem
 */
@SuppressWarnings("rawtypes")
@Mixin(value = FeedingUpgradeWrapper.class, remap = false)
public abstract class FeedingUpgradeWrapperMixin extends UpgradeWrapperBase {
	@Shadow @Final private FilterLogic filterLogic;

	@SuppressWarnings("unchecked")
	protected FeedingUpgradeWrapperMixin() {
		super(null, null, null);
	}

	@Shadow private static boolean isEdible(ItemStack stack, LivingEntity player) { throw new AssertionError(); }
	@Shadow private boolean isHungryEnoughForFood(int hungerLevel, ItemStack stack, Player player) { throw new AssertionError(); }
	@Shadow public abstract boolean shouldFeedImmediatelyWhenHurt();

	/**
	 * @author sbbowlfix
	 * @reason Backport of upstream 1.20.1 fix: feed a count-1 copy so container items (bowls, bottles)
	 * come back as the use result and are inserted into the backpack first instead of the player inventory.
	 */
	@Overwrite
	private boolean tryFeedingFoodFromStorage(Level world, int hungerLevel, Player player) {
		boolean isHurt = player.m_21223_() < player.m_21233_() - 0.1F;
		IItemHandlerModifiable inventory = storageWrapper.getInventoryForUpgradeProcessing();
		for (int slot = 0; slot < inventory.getSlots(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack.m_41619_() || !isEdible(stack, player) || !filterLogic.matchesFilter(stack)) {
				continue;
			}
			if (!(isHungryEnoughForFood(hungerLevel, stack, player) || shouldFeedImmediatelyWhenHurt() && hungerLevel > 0 && isHurt)) {
				continue;
			}
			Inventory playerInv = player.m_150109_();
			ItemStack mainHandItem = player.m_21205_();
			ItemStack single = stack.m_41777_();
			single.m_41764_(1);
			playerInv.f_35974_.set(playerInv.f_35977_, single);
			if (single.m_41682_(world, player, InteractionHand.MAIN_HAND).m_19089_() == InteractionResult.CONSUME) {
				ItemStack result = ForgeEventFactory.onItemUseFinish(player, single.m_41777_(), 0, single.m_41720_().m_5922_(single, world, player));
				ItemStack remaining = stack.m_41777_();
				remaining.m_41774_(1);
				inventory.setStackInSlot(slot, remaining);
				if (!result.m_41619_()) {
					// backpack first, then player inventory, then drop
					// (same handler the player's ITEM_HANDLER capability returns for Direction.UP)
					InventoryHelper.insertOrDropItem(player, result, inventory, new PlayerMainInvWrapper(playerInv));
				}
				playerInv.f_35974_.set(playerInv.f_35977_, mainHandItem);
				return true;
			}
			playerInv.f_35974_.set(playerInv.f_35977_, mainHandItem);
		}
		return false;
	}
}
