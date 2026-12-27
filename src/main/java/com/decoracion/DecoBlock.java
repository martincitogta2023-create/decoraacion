package com.decoracion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DecoBlock extends HorizontalDirectionalBlock {
    protected final int[] c;
    private final boolean esquina;

    public DecoBlock(Properties p, int[] caja, boolean esquina) {
        super(p);
        this.c = caja;
        this.esquina = esquina;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction d;
        if (esquina) {
            // Se orienta hacia la esquina que esta mirando el jugador
            float yaw = (ctx.getRotation() % 360 + 360) % 360;
            Direction[] orden = {Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH};
            d = orden[(int) (yaw / 90) % 4];
        } else {
            Direction cara = ctx.getClickedFace();
            d = cara.getAxis().isHorizontal() ? cara.getOpposite() : ctx.getHorizontalDirection();
        }
        return defaultBlockState().setValue(FACING, d);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext ctx) {
        return switch (s.getValue(FACING)) {
            case SOUTH -> box(16 - c[3], c[1], 16 - c[5], 16 - c[0], c[4], 16 - c[2]);
            case EAST -> box(16 - c[5], c[1], c[0], 16 - c[2], c[4], c[3]);
            case WEST -> box(c[2], c[1], 16 - c[3], c[5], c[4], 16 - c[0]);
            default -> box(c[0], c[1], c[2], c[3], c[4], c[5]);
        };
    }
}
