package com.example.hpwand.block;

import com.example.hpwand.spell.PlayerMagic;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Invisible temporary light that follows a player casting Lumos. */
public class LumosLightBlock extends Block {
    public LumosLightBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public void onPlace(BlockState state, World world, BlockPos pos, BlockState old, boolean moving) {
        world.getBlockTicks().scheduleTick(pos, this, 5);
    }

    @Override
    public void tick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean used = !world.getEntitiesOfClass(PlayerEntity.class, new AxisAlignedBB(pos).inflate(1.0D),
                p -> PlayerMagic.isLumos(p) && new BlockPos(p.getEyePosition(1.0F)).equals(pos)).isEmpty();
        if (used) {
            world.getBlockTicks().scheduleTick(pos, this, 5);
        } else {
            world.removeBlock(pos, false);
        }
    }
}
