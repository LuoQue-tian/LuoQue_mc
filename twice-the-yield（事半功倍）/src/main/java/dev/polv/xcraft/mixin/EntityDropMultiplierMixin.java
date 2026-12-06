package dev.polv.xcraft.mixin;

import dev.polv.xcraft.MultiplierUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public abstract class EntityDropMultiplierMixin {

	@ModifyArg(
		method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"
		),
		index = 2
	)
	private Consumer<ItemStack> xcraft$multiplyMobDrops(Consumer<ItemStack> output) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self instanceof Player) return output;
		// Its own mobDropMultipliers entry, else hostile (Enemy: zombies, slimes, ghasts...) or passive, else mobs
		int multiplier = MultiplierUtil.mobMultiplier(self);
		if (multiplier <= 1) return output;
		return stack -> {
			// Loot is multiplied here: never again as a charged-creeper head (DropSpawnMixin)
			MultiplierUtil.MOB_HEAD.set(false);
			MultiplierUtil.multiply(stack, multiplier, output);
		};
	}

	/** A head marked by a charged creeper but never dropped must not apply to a later drop. */
	@Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
	private void xcraft$clearMobHead(CallbackInfo ci) {
		MultiplierUtil.MOB_HEAD.set(false);
	}
}
