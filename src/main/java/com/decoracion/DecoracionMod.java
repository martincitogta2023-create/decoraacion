package com.decoracion;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("decoracion")
public class DecoracionMod {
    private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(ForgeRegistries.BLOCKS, "decoracion");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "decoracion");
    private static final List<RegistryObject<Item>> TODOS = new ArrayList<>();

    static {
        registrar("camara_pared", 3, 6, 0, 13, 16, 16, 0, false);
        registrar("camara_esquina", 0, 5, 0, 16, 16, 16, 0, true);
        registrar("megafono_negro", 2, 1, 0, 14, 16, 16, 0, false);
        registrar("megafono_blanco", 2, 1, 0, 14, 16, 16, 0, false);
        registrar("luz_larga", 0,6,0,16,10,3, 0, false);
        registrar("luz_corta", 0, 3, 0, 16, 13, 7, 0, false);
    }

    private static void registrar(String nombre, int x1, int y1, int z1, int x2, int y2, int z2,
                                  int luz, boolean esquina) {
        RegistryObject<Block> b = BLOQUES.register(nombre, () -> crear(nombre, BlockBehaviour.Properties.of()
                .strength(1f).sound(SoundType.METAL).noOcclusion().noCollission().lightLevel(s -> luz),
                new int[]{x1, y1, z1, x2, y2, z2}, esquina));
        TODOS.add(ITEMS.register(nombre, () -> new BlockItem(b.get(), new Item.Properties())));
    }

    private static Block crear(String nombre, BlockBehaviour.Properties p, int[] caja, boolean esquina) {
        if (nombre.equals("luz_larga")) return new DobleBlock(p, caja);
        if (nombre.equals("camara_pared") || nombre.startsWith("megafono")) return new LineaBlock(p, caja);
        return new DecoBlock(p, caja, esquina);
    }

    public DecoracionMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOQUES.register(bus);
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) TODOS.forEach(i -> e.accept(i.get()));
        });
    }
}
