package com.smartlight.block.entity;

import com.mojang.serialization.Codec;
import com.smartlight.SmartLightMod;
import com.smartlight.block.LampBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class SwitchBlockEntity extends BlockEntity {
    private static final int MAX_LAMPS = 64;
    private final List<BlockPos> linkedLamps = new ArrayList<>();

    public SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(SmartLightMod.SWITCH_BLOCK_ENTITY, pos, state);
    }

    /**
     * Toggles whether the given lamp position is linked to this switch.
     *
     * @return true if linked, false if unlinked
     */
    public boolean toggleLink(BlockPos lampPos, boolean currentSwitchPowered, Level level) {
        if (linkedLamps.remove(lampPos)) {
            LampBlock.setLit(level, lampPos, false);
            setChanged();
            return false;
        }
        if (linkedLamps.size() >= MAX_LAMPS) {
            return false;
        }
        linkedLamps.add(lampPos.immutable());
        LampBlock.setLit(level, lampPos, currentSwitchPowered);
        setChanged();
        return true;
    }

    public int getLinkedCount() {
        return linkedLamps.size();
    }

    public int setLampsLit(Level level, boolean lit) {
        List<BlockPos> valid = new ArrayList<>();
        int count = 0;
        for (BlockPos lampPos : linkedLamps) {
            if (!level.isLoaded(lampPos)) {
                valid.add(lampPos);
                continue;
            }
            if (level.getBlockState(lampPos).getBlock() instanceof LampBlock) {
                LampBlock.setLit(level, lampPos, lit);
                valid.add(lampPos);
                count++;
            }
        }
        if (valid.size() != linkedLamps.size()) {
            linkedLamps.clear();
            linkedLamps.addAll(valid);
            setChanged();
        }
        return count;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        List<Long> packed = new ArrayList<>(linkedLamps.size());
        for (BlockPos p : linkedLamps) {
            packed.add(p.asLong());
        }
        output.store("linked_lamps", Codec.LONG.listOf(), packed);
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        linkedLamps.clear();
        input.read("linked_lamps", Codec.LONG.listOf()).ifPresent(list -> {
            for (Long raw : list) {
                linkedLamps.add(BlockPos.of(raw));
            }
        });
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }
}
