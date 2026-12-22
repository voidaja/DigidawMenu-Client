package id.digidaw.menu.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server-authoritative profile statistics sent by the DigidawMenu Paper plugin.
 * Keep field order and the 12-int wire format in sync with MenuPlugin#sendProfileStats.
 */
public record ProfileStatsPayload(
        int deaths,
        int playTicks,
        int blocksBroken,
        int blocksPlaced,
        int mobKills,
        int playerKills,
        int distanceWalkedCm,
        int jumps,
        int fishCaught,
        int animalsBred,
        int trades,
        int itemsCrafted
) implements CustomPacketPayload {

    public static final Type<ProfileStatsPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("digidawmenu", "profile_stats")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ProfileStatsPayload> CODEC =
            StreamCodec.of(
                    (buf, value) -> {
                        buf.writeInt(value.deaths());
                        buf.writeInt(value.playTicks());
                        buf.writeInt(value.blocksBroken());
                        buf.writeInt(value.blocksPlaced());
                        buf.writeInt(value.mobKills());
                        buf.writeInt(value.playerKills());
                        buf.writeInt(value.distanceWalkedCm());
                        buf.writeInt(value.jumps());
                        buf.writeInt(value.fishCaught());
                        buf.writeInt(value.animalsBred());
                        buf.writeInt(value.trades());
                        buf.writeInt(value.itemsCrafted());
                    },
                    buf -> new ProfileStatsPayload(
                            buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                            buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                            buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()
                    )
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
