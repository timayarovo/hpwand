package com.example.hpwand.block;

import com.example.hpwand.table.WandTableContainer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

public class WandTableBlock extends Block {
    public WandTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                Hand hand, BlockRayTraceResult hit) {
        if (!world.isClientSide) {
            player.openMenu(new SimpleNamedContainerProvider(
                    (id, inventory, p) -> new WandTableContainer(id, inventory, IWorldPosCallable.create(world, pos)),
                    new TranslationTextComponent("container.hpwand.wand_table")));
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }
}
