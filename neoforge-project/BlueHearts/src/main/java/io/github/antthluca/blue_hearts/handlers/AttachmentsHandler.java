package io.github.antthluca.blue_hearts.handlers;

import io.github.antthluca.blue_hearts.init.InitAttachmentTypes;
import io.github.antthluca.blue_hearts.net.packets.BlueBloodDataSyncPayload;
import io.github.antthluca.blue_hearts.serializers.custom.BlueBloodData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

public class AttachmentsHandler {
    public static BlueBloodData getBlueBlood(Player player) {
        return player.getData(InitAttachmentTypes.PLAYER_BLUE_BLOOD);
    }

    public static void setAndSyncBlueBlood(Player player, BlueBloodData data) {
        player.setData(
            InitAttachmentTypes.PLAYER_BLUE_BLOOD,
            data
        );

        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new BlueBloodDataSyncPayload(data));
        }
    }

    public static void syncBlueBlood(ServerPlayer serverPlayer) {
        PacketDistributor.sendToPlayer(serverPlayer, new BlueBloodDataSyncPayload(
            serverPlayer.getData(InitAttachmentTypes.PLAYER_BLUE_BLOOD)
        ));
    }
}
