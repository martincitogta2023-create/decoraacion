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

/** Luz de dos bloques de largo */
public class DobleBlock extends DecoBlock {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 1);

    public DobleBlock(Properties p, int[] caja) { super(p, caja, false); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, PART); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        BlockPos otro = ctx.getClickedPos().relative(s.getValue(FACING).getClockWise());
        return ctx.getLevel().getBlockState(otro).canBeReplaced(ctx) ? s : null;
    }

    @Override
    public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity e, ItemStack stack) {
        l.setBlockAndUpdate(pos.relative(s.getValue(FACING).getClockWise()), s.setValue(PART, 1));
    }

    @Override
    public BlockState updateShape(BlockState s, Direction dir, BlockState vecino,
                                  LevelAccessor l, BlockPos pos, BlockPos otro) {
        Direction pareja = s.getValue(PART) == 0 ? s.getValue(FACING).getClockWise()
                : s.getValue(FACING).getCounterClockWise();
        return dir == pareja && !vecino.is(this) ? Blocks.AIR.defaultBlockState() : s;
    }
}
