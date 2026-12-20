package com.smartlight.item;

import com.smartlight.block.LampBlock;
import com.smartlight.block.SwitchBlock;
import com.smartlight.block.entity.SwitchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LinkerItem extends Item {
    private static final Map<UUID, BlockPos> SELECTED_LAMPS = new ConcurrentHashMap<>();

    public LinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() instanceof LampBlock) {
            SELECTED_LAMPS.put(player.getUUID(), pos.immutable());
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.3F);
            player.sendOverlayMessage(Component.literal(
                    "§eSelected Lamp §f(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"
            ));
            return InteractionResult.SUCCESS;
        }

        if (state.getBlock() instanceof SwitchBlock && level.getBlockEntity(pos) instanceof SwitchBlockEntity switchBe) {
            BlockPos lampPos = SELECTED_LAMPS.get(player.getUUID());
            if (lampPos == null) {
                player.sendOverlayMessage(Component.literal("§cRight-click a Smart Lamp first!"));
                return InteractionResult.FAIL;
            }
            boolean powered = state.getValue(SwitchBlock.POWERED);
            boolean linked = switchBe.toggleLink(lampPos, powered, level);
            level.playSound(
                    null,
                    pos,
                    SoundEvents.UI_BUTTON_CLICK.value(),
                    SoundSource.PLAYERS,
                    0.8F,
                    linked ? 1.4F : 0.7F
            );
            String msg = linked
                    ? "§aLamp linked! §7(Total: " + switchBe.getLinkedCount() + ")"
                    : "§eLamp unlinked! §7(Total: " + switchBe.getLinkedCount() + ")";
            player.sendOverlayMessage(Component.literal(msg));
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
