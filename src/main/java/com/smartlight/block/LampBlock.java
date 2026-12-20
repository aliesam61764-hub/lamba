package com.smartlight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class LampBlock extends Block {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    public LampBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    public static int getLuminance(BlockState state) {
        return state.getValue(LIT) ? 15 : 0;
    }

    public static void setLit(Level level, BlockPos pos, boolean lit) {
        if (!level.isLoaded(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LampBlock && state.getValue(LIT) != lit) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, lit));
        }
    }
}
