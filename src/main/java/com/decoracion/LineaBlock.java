package com.decoracion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Se coloca montado sobre la linea entre dos bloques, segun donde se haga clic */
public class LineaBlock extends DecoBlock {
    public static final IntegerProperty EDGE = IntegerProperty.create("edge", 0, 3);

    public LineaBlock(Properties p, int[] caja) { super(p, caja, false); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, EDGE); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        Vec3 h = ctx.getClickLocation().subtract(Vec3.atCenterOf(ctx.getClickedPos()));
        Direction derecha = s.getValue(FACING).getClockWise();
        double u = h.x * derecha.getStepX() + h.z * derecha.getStepZ();
        int borde = Math.abs(u) >= Math.abs(h.y) ? (u < 0 ? 0 : 1) : (h.y > 0 ? 2 : 3);
        return s.setValue(EDGE, borde);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext ctx) {
        int e = s.getValue(EDGE);
        Direction derecha = s.getValue(FACING).getClockWise();
        int lado = e == 0 ? -8 : e == 1 ? 8 : 0;
        int alto = e == 2 ? 8 : e == 3 ? -8 : 0;
        return super.getShape(s, l, pos, ctx)
                .move(derecha.getStepX() * lado / 16.0, alto / 16.0, derecha.getStepZ() * lado / 16.0);
    }
}
