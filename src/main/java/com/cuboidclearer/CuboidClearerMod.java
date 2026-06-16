package com.cuboidclearer;

import com.cuboidclearer.command.CuboidCommands;
import com.cuboidclearer.game.Hammer;
import com.cuboidclearer.game.Selection;
import com.cuboidclearer.util.Effects;
import com.cuboidclearer.util.Messages;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

import java.util.UUID;

import static com.cuboidclearer.util.Messages.BOLD;
import static com.cuboidclearer.util.Messages.GOLD;
import static com.cuboidclearer.util.Messages.GRAY;
import static com.cuboidclearer.util.Messages.GREEN;
import static com.cuboidclearer.util.Messages.RED;
import static com.cuboidclearer.util.Messages.RESET;
import static com.cuboidclearer.util.Messages.WHITE;
import static com.cuboidclearer.util.Messages.YELLOW;

/**
 * NeoForge entry point. All it does is wire the loader's events to the shared
 * command, selection and hammer logic.
 */
@Mod("cuboidclearer")
public class CuboidClearerMod {

    public CuboidClearerMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onStickRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!event.getEntity().isShiftKeyDown() || event.getEntity().getMainHandItem().getItem() != Items.STICK) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }

        UUID uuid = serverPlayer.getUUID();
        BlockPos clicked = event.getHitVec().getBlockPos();
        ServerLevel level = (ServerLevel) event.getLevel();

        if (!Selection.hasFirstCorner(uuid)) {
            Selection.setFirstCorner(uuid, clicked);
            serverPlayer.sendSystemMessage(Messages.text(
                GREEN + "Pos1 set to " + clicked.toShortString() + " " + GRAY + "(sneak+right-click again for Pos2)"));
            Effects.marker(level, serverPlayer, clicked, false);
        } else {
            Selection.setSecondCorner(uuid, clicked);
            serverPlayer.sendSystemMessage(Messages.text(
                RED + "Pos2 set to " + clicked.toShortString() + " " + YELLOW + "(run " + WHITE + "/cc clear" + YELLOW + " or " + WHITE + "/cc fill" + YELLOW + ")"));
            Effects.marker(level, serverPlayer, clicked, true);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onBlockBreak(BreakBlockEvent event) {
        if (event.getLevel().isClientSide() || !(event.getPlayer() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        UUID uuid = serverPlayer.getUUID();
        if (!Selection.hammerEnabled(uuid) || Selection.hammerBusy(uuid)) {
            return;
        }
        Selection.setHammerBusy(uuid, true);
        Hammer.breakAround((ServerLevel) event.getLevel(), serverPlayer, event.getPos());
        Selection.setHammerBusy(uuid, false);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Messages.text(
                GOLD + BOLD + "CuboidClearer " + RESET + GRAY + "loaded. Type " + WHITE + "/cc info " + GRAY + "for help."));
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CuboidCommands.register(event.getDispatcher());
    }
}
