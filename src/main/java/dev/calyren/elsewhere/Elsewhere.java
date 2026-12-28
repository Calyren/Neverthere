package dev.calyren.elsewhere;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

import java.util.function.Supplier;

@Mod(Elsewhere.MODID)
public class Elsewhere {
    public static final String MODID = "elsewhere";
    public static final String PLACES = "places";

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Elsewhere.MODID);

    public static final Supplier<AttachmentType<CompoundTag>> SAVED_INVENTORY = ATTACHMENT_TYPES.register(
            "saved_inventory",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(CompoundTag.CODEC)
                    .copyOnDeath()
                    .build());

    public Elsewhere(IEventBus modEventBus, ModContainer modContainer) {
        ATTACHMENT_TYPES.register(modEventBus);
        modEventBus.addListener(this::addPacks);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void addPacks(AddPackFindersEvent event) {
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(MODID, "datapacks/no_entrances"),
                PackType.SERVER_DATA,
                Component.literal("Elsewhere: No Backrooms Entrances"),
                PackSource.BUILT_IN,
                true,               // always enabled
                Pack.Position.TOP); // overrides Places
    }
}