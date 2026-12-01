package dev.brian.coppershears.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.brian.coppershears.CopperShearsHook;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Beehive honeycomb harvest and pumpkin carving: one {@code stack.is(Items.SHEARS)} in each {@code useItemOn}.
 * Only the {@code stack.is(Items.SHEARS)} call is wrapped, so identity checks elsewhere (repair, grindstone,
 * anvil, {@code ItemStack.isSameItem}) still see copper shears as their own item.
 */
@Mixin({BeehiveBlock.class, PumpkinBlock.class})
public abstract class ShearsUseItemOnMixin {
	@Definition(id = "SHEARS", field = "Lnet/minecraft/world/item/Items;SHEARS:Lnet/minecraft/world/item/Item;")
	@Definition(id = "is", method = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z")
	@Expression("?.is(SHEARS)")
	@WrapOperation(method = "useItemOn", at = @At("MIXINEXTRAS:EXPRESSION"), require = 1, allow = 1)
	private boolean coppershears$acceptCopperShears(ItemStack stack, Object item, Operation<Boolean> original) {
		return original.call(stack, item) || CopperShearsHook.matches(stack, item);
	}
}
