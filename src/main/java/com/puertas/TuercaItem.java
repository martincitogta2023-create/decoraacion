package com.puertas;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class TuercaItem extends Item {
    public final boolean quita;

    public TuercaItem(Properties p, boolean quita) {
        super(p);
        this.quita = quita;
    }

    // Clic sobre la barrera invisible de la puerta
    @Override
    public InteractionResult useOn(UseOnContext c) {
        PuertaEntity puerta = PuertaEntity.buscar(c.getLevel(), c.getClickedPos());
        if (puerta == null) return InteractionResult.PASS;
        if (!c.getLevel().isClientSide) puerta.usarTuerca(quita);
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
}
