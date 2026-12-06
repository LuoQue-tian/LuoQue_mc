package dev.polv.xcraft.mixin;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceBlockEntityAccessor {

	@Accessor("cookingTimer")
	int xcraft$getCookingProgress();

	@Accessor("cookingTimer")
	void xcraft$setCookingProgress(int value);

	@Accessor("cookingTotalTime")
	int xcraft$getCookingTotalTime();

	@Accessor("litTimeRemaining")
	int xcraft$getLitTime();
}
