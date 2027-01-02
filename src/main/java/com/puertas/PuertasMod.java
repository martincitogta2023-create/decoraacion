package com.puertas;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("puertas")
public class PuertasMod {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "puertas");
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "puertas");

    public static final RegistryObject<EntityType<PuertaEntity>> PUERTA = ENTIDADES.register("puerta",
            () -> EntityType.Builder.<PuertaEntity>of(PuertaEntity::new, MobCategory.MISC)
                    .sized(1.0F, 5.0F).clientTrackingRange(10).build("puerta"));
    public static final RegistryObject<Item> HUEVO = ITEMS.register("huevo_puerta", () -> new HuevoItem(new Item.Properties()));
    public static final RegistryObject<Item> GIRAR = ITEMS.register("tuerca_girar", () -> new TuercaItem(new Item.Properties().stacksTo(1), false));
    public static final RegistryObject<Item> QUITAR = ITEMS.register("tuerca_quitar", () -> new TuercaItem(new Item.Properties().stacksTo(1), true));

    public PuertasMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTIDADES.register(bus);
        bus.addListener(this::creativo);
    }

    private void creativo(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(HUEVO);
            e.accept(GIRAR);
            e.accept(QUITAR);
        }
    }
}
