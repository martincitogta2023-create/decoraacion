package com.puertas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class HuevoItem extends Item {
    public HuevoItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel();
        if (!level.isClientSide) {
            BlockPos pos = c.getClickedPos().relative(c.getClickedFace());
            PuertaEntity puerta = new PuertaEntity(PuertasMod.PUERTA.get(), level);
            puerta.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            puerta.setGiro(c.getHorizontalDirection().getOpposite().get2DDataValue());   // mira hacia ti
            level.addFreshEntity(puerta);
            puerta.barreras(true);
            if (c.getPlayer() != null && !c.getPlayer().isCreative()) c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
