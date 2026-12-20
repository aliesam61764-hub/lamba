package com.smartlight.block;

import com.mojang.serialization.MapCodec;
import com.smartlight.block.entity.SwitchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SwitchBlock extends BaseEntityBlock {
    public static final MapCodec<SwitchBlock> CODEC = simpleCodec(SwitchBlock::new);
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public SwitchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SwitchBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof SwitchBlockEntity switchBe)) {
            return InteractionResult.PASS;
        }

        boolean newState = !state.getValue(POWERED);
        level.setBlockAndUpdate(pos, state.setValue(POWERED, newState));
        level.playSound(
                null,
                pos,
                SoundEvents.COMPARATOR_CLICK,
                SoundSource.BLOCKS,
                0.8F,
                newState ? 1.2F : 0.85F
        );

        int updated = switchBe.setLampsLit(level, newState);
        String label = newState ? "§aON" : "§cOFF";
        player.sendOverlayMessage(Component.literal("Switch: " + label + " §7(" + updated + " lamp(s) linked)"));
        return InteractionResult.SUCCESS;
    }
}
