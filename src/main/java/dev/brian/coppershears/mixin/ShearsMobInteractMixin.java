package dev.brian.coppershears.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.brian.coppershears.CopperShearsHook;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mob shearing: each target's {@code mobInteract} checks {@code stack.is(Items.SHEARS)} once.
 * Only the {@code stack.is(Items.SHEARS)} call is wrapped, so identity checks elsewhere (repair, grindstone,
 * anvil, {@code ItemStack.isSameItem}) still see copper shears as their own item.
 */
@Mixin({Sheep.class, MushroomCow.class, SnowGolem.class, Bogged.class, CopperGolem.class, SulfurCube.class})
public abstract class ShearsMobInteractMixin {
	@Definition(id = "SHEARS", field = "Lnet/minecraft/world/item/Items;SHEARS:Lnet/minecraft/world/item/Item;")
	@Definition(id = "is", method = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z")
	@Expression("?.is(SHEARS)")
	@WrapOperation(method = "mobInteract", at = @At("MIXINEXTRAS:EXPRESSION"), require = 1, allow = 1)
	private boolean coppershears$acceptCopperShears(ItemStack stack, Object item, Operation<Boolean> original) {
		return original.call(stack, item) || CopperShearsHook.matches(stack, item);
	}
}
