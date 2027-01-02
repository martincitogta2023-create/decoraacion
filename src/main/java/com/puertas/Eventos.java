package com.puertas;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "puertas")
public class Eventos {
    // Clic con la mano vacia sobre la puerta (operador o creativo): abre o cierra
    @SubscribeEvent
    public static void clic(PlayerInteractEvent.RightClickBlock e) {
        Player p = e.getEntity();
        if (e.getHand() != InteractionHand.MAIN_HAND || !p.getMainHandItem().isEmpty()) return;
        if (!p.isCreative() && !p.hasPermissions(2)) return;
        PuertaEntity puerta = PuertaEntity.buscar(e.getLevel(), e.getPos());
        if (puerta == null) return;
        if (!e.getLevel().isClientSide) puerta.alternar();
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }
}
