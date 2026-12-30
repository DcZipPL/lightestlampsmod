package dev.prefex.lightestlamp.blocks;

import dev.prefex.lightestlamp.entities.OmegaLampBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

// TODO: Move to normal lamp block
public class OmegaLampBlock extends LightestLampBlock {

    public OmegaLampBlock(Properties properties) {
        this(properties, false);
    }

    public OmegaLampBlock(Properties properties, boolean luminant) {
        super(properties, Type.NORMAL, Tier.OMEGA, luminant);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OmegaLampBlockEntity(pos, state);
    }
}
