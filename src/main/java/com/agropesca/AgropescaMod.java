package com.agropesca;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public class AgropescaMod implements ModInitializer {
    public static final String MOD_ID = "agropesca";

    private static final ResourceKey<EntityType<?>> JACARE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, id("jacare"));
    private static final ResourceKey<EntityType<?>> PINGA_ENTITY_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, id("pinga"));
    private static final ResourceKey<Item> PINGA_KEY =
            ResourceKey.create(Registries.ITEM, id("pinga"));
    private static final ResourceKey<Item> OVO_KEY =
            ResourceKey.create(Registries.ITEM, id("jacare_spawn_egg"));

    public static final EntityType<JacareEntity> JACARE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, JACARE_KEY,
            EntityType.Builder.<JacareEntity>of(JacareEntity::new, MobCategory.CREATURE)
                    .sized(1.2F, 0.8F)
                    .build(JACARE_KEY));

    public static final EntityType<PingaEntity> PINGA_ENTITY = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, PINGA_ENTITY_KEY,
            EntityType.Builder.<PingaEntity>of(PingaEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(PINGA_ENTITY_KEY));

    public static final Item PINGA = Registry.register(
            BuiltInRegistries.ITEM, PINGA_KEY,
            new PingaItem(new Item.Properties().setId(PINGA_KEY).stacksTo(16)));

    public static final Item OVO_JACARE = Registry.register(
            BuiltInRegistries.ITEM, OVO_KEY,
            new SpawnEggItem(new Item.Properties().setId(OVO_KEY).spawns(JACARE)));

    public static Identifier id(String nome) {
        return Identifier.fromNamespaceAndPath(MOD_ID, nome);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(JACARE, JacareEntity.criarAtributos());

        CreativeModeTab aba = FabricCreativeModeTab.builder()
                .icon(() -> new ItemStack(PINGA))
                .title(Component.translatable("creativeTab.agropesca"))
                .displayItems((params, output) -> {
                    output.accept(PINGA);
                    output.accept(OVO_JACARE);
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("aba"), aba);
    }
}
