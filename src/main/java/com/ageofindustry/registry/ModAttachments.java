package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AgeOfIndustry.MODID);

    private static final Codec<Set<String>> STRING_SET =
            Codec.STRING.listOf().xmap(l -> (Set<String>) new HashSet<>(l), s -> List.copyOf(s));

    /** Per-player set of completed quest ids (plus the internal marker "_book" once the guide was given). */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<String>>> QUESTS = TYPES.register("quests",
            () -> AttachmentType.<Set<String>>builder(() -> new HashSet<>()).serialize(STRING_SET).copyOnDeath().build());
}
