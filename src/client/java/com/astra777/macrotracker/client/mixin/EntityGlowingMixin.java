package com.astra777.macrotracker.client.mixin;

import com.astra777.macrotracker.client.MacroTrackerClient;
import com.astra777.macrotracker.client.access.EntityFlagAccess;
import com.astra777.macrotracker.client.config.MacroTrackerConfig;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Entity.class)
public abstract class EntityGlowingMixin {
    private final MacroTrackerConfig config = MacroTrackerClient.CONFIG;

    @Inject(
            method = "onSyncedDataUpdated",
            at = @At("TAIL")
    )
    private void macrotracker$onSyncedDataUpdated(
            List<SynchedEntityData.DataValue<?>> updatedItems,
            CallbackInfo ci
    ) {
        Entity entity = (Entity) (Object) this;
        if (!entity.level().isClientSide()) return;
        if (!(entity instanceof Player player)) return;

        if (player.isSpectator()) return;

        if (config.isTrackedPlayer(player.getGameProfile().name())) {
            ((EntityFlagAccess) player).macrotracker$setSharedFlag(6, true);
        }
    }
}
