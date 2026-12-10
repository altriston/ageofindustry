package com.ageofindustry.network;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.guide.ClientQuestData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record QuestSyncPayload(List<String> done) implements CustomPacketPayload {
    public static final Type<QuestSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AgeOfIndustry.MODID, "quest_sync"));

    public static final StreamCodec<ByteBuf, QuestSyncPayload> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(QuestSyncPayload::new, QuestSyncPayload::done);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(QuestSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientQuestData.set(payload.done()));
    }
}
