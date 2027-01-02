package com.puertas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import java.util.ArrayList;
import java.util.List;

public class PuertaEntity extends Entity {
    private static final EntityDataAccessor<Integer> GIRO = SynchedEntityData.defineId(PuertaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ABIERTA = SynchedEntityData.defineId(PuertaEntity.class, EntityDataSerializers.BOOLEAN);
    public float antes = 0;
    public float apertura = 0;   // 0 cerrada, 1 arriba del todo

    public PuertaEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public int getGiro() { return entityData.get(GIRO); }
    public void setGiro(int g) { entityData.set(GIRO, Math.floorMod(g, 4)); }
    public boolean estaAbierta() { return entityData.get(ABIERTA); }

    // Los bloques que tapa la puerta: 3 bloques y medio de ancho (barreras en 3) y 5 de alto
    private List<BlockPos> celdas() {
        List<BlockPos> lista = new ArrayList<>();
        BlockPos base = blockPosition();
        for (int a = -1; a <= 1; a++) {
            for (int y = 0; y < 5; y++) {
                int g = getGiro();
                lista.add(g == 0 ? base.offset(a, y, 0) : g == 1 ? base.offset(0, y, a)
                        : g == 2 ? base.offset(-a, y, 0) : base.offset(0, y, -a));
            }
        }
        return lista;
    }

    // Barreras invisibles para que no se pueda atravesar
    public void barreras(boolean poner) {
        for (BlockPos p : celdas()) {
            if (poner && level().getBlockState(p).isAir()) level().setBlock(p, Blocks.BARRIER.defaultBlockState(), 3);
            if (!poner && level().getBlockState(p).is(Blocks.BARRIER)) level().setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    public static PuertaEntity buscar(Level level, BlockPos pos) {
        for (PuertaEntity p : level.getEntitiesOfClass(PuertaEntity.class, new AABB(pos).inflate(3, 6, 3))) {
            if (p.celdas().contains(pos)) return p;
        }
        return null;
    }

    public void usarTuerca(boolean quitar) {
        if (quitar) {
            discard();
            return;
        }
        barreras(false);
        setGiro(getGiro() + 1);
        if (!estaAbierta()) barreras(true);
        level().playSound(null, blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1F, 1.4F);
    }

    public void alternar() {
        boolean abrir = !estaAbierta();
        entityData.set(ABIERTA, abrir);
        barreras(!abrir);
        level().playSound(null, blockPosition(), abrir ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE,
                SoundSource.BLOCKS, 1F, 0.6F);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack mano = player.getItemInHand(hand);
        if (mano.getItem() instanceof TuercaItem t) {
            if (!level().isClientSide) usarTuerca(t.quita);
        } else if (mano.isEmpty() && (player.isCreative() || player.hasPermissions(2))) {
            if (!level().isClientSide) alternar();
        } else {
            return InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void tick() {
        super.tick();
        antes = apertura;
        apertura = Math.max(0F, Math.min(1F, apertura + (estaAbierta() ? 0.025F : -0.025F)));
        if (!level().isClientSide && !estaAbierta() && tickCount % 40 == 0) barreras(true);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy()) barreras(false);
        super.remove(reason);
    }

    @Override
    public boolean isPickable() { return true; }

    @Override
    protected void defineSynchedData() {
        entityData.define(GIRO, 0);
        entityData.define(ABIERTA, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setGiro(tag.getInt("giro"));
        entityData.set(ABIERTA, tag.getBoolean("abierta"));
        apertura = antes = estaAbierta() ? 1F : 0F;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("giro", getGiro());
        tag.putBoolean("abierta", estaAbierta());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }

    @Override
    public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(2, 6, 2); }
}
