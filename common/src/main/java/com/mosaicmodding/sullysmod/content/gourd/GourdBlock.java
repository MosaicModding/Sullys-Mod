package com.mosaicmodding.sullysmod.content.gourd;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mosaicmodding.sullysmod.registry.datapack.SMTags;
import net.mehvahdjukaar.moonlight.api.block.ModStairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class GourdBlock extends Block {
    public static final MapCodec<GourdBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("carved_block").forGetter(o -> o.getCarved().get()),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("seed").forGetter(o -> o.getSeed().get()),
            propertiesCodec()
            ).apply(instance, (carved, seed, props) -> new GourdBlock(() -> carved, () -> seed, props))
    );
    private final Supplier<Block> carved;
    private final Supplier<Item> seed;

    public GourdBlock(Supplier<Block> carved, Supplier<Item> seed, Properties properties) {
        super(properties);
        this.carved = carved;
        this.seed = seed;
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(SMTags.Items.TOOLS_SHEAR)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        } else if (level.isClientSide()) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        } else {
            Direction direction = hitResult.getDirection();
            Direction direction1 = direction.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : direction;
            level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, carved.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction1), 11);
            ItemEntity itementity = new ItemEntity(
                    level,
                    (double)pos.getX() + 0.5 + (double)direction1.getStepX() * 0.65,
                    (double)pos.getY() + 0.1,
                    (double)pos.getZ() + 0.5 + (double)direction1.getStepZ() * 0.65,
                    new ItemStack(seed.get(), 4)
            );
            itementity.setDeltaMovement(
                    0.05 * (double)direction1.getStepX() + level.random.nextDouble() * 0.02,
                    0.05,
                    0.05 * (double)direction1.getStepZ() + level.random.nextDouble() * 0.02
            );
            level.addFreshEntity(itementity);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.gameEvent(player, GameEvent.SHEAR, pos);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    @Override
    public MapCodec<GourdBlock> codec() {
        return CODEC;
    }

    public Supplier<Item> getSeed() {
        return this.seed;
    }

    public Supplier<Block> getCarved() {
        return this.carved;
    }
}
