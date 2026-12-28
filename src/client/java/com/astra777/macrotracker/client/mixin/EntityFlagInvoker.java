package com.astra777.macrotracker.client.mixin;

import com.astra777.macrotracker.client.access.EntityFlagAccess;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public abstract class EntityFlagInvoker implements EntityFlagAccess {
	@Invoker("setSharedFlag")
	public abstract void macrotracker$setSharedFlag(int flag, boolean value);
}