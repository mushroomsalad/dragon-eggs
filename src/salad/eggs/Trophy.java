package salad.eggs;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import salad.eggs.EggOdds.Shade;

public final class Trophy extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1,0,1,15,16,15);
    public final Shade shade;
    public Trophy(Properties settings, Shade shade) { super(settings); this.shade=shade; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new TrophyStorage(pos,state); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override public void onPlace(BlockState state,Level world,BlockPos pos,BlockState old,boolean moving) {
        super.onPlace(state,world,pos,old,moving); if(!world.isClientSide) world.scheduleTick(pos,this,5);
    }
    @Override public BlockState updateShape(BlockState state,Direction dir,BlockState neighbour,LevelAccessor world,BlockPos pos,BlockPos other) {
        if(dir==Direction.DOWN) world.scheduleTick(pos,this,5);
        return super.updateShape(state,dir,neighbour,world,pos,other);
    }
    @Override public void tick(BlockState state,ServerLevel world,BlockPos pos,RandomSource random) {
        if (!FallingBlock.isFree(world.getBlockState(pos.below())) || !(world.getBlockEntity(pos) instanceof TrophyStorage stored) || pos.getY()<world.getMinBuildHeight()) return;
        var data=stored.saveWithoutMetadata(); var generation=stored.generation();
        FallingBlockEntity falling=FallingBlockEntity.fall(world,pos,state); falling.blockData=data;
        if(world.getEntity(falling.getUUID()) != falling && world.isEmptyBlock(pos)) {
            world.setBlockAndUpdate(pos,state);
            if(world.getBlockEntity(pos) instanceof TrophyStorage replacement) replacement.setGeneration(generation);
        }
    }
    @Override public void setPlacedBy(Level world,BlockPos pos,BlockState state,LivingEntity who,ItemStack stack) {
        super.setPlacedBy(world,pos,state,who,stack);
        if (!world.isClientSide && world.getBlockEntity(pos) instanceof TrophyStorage stored) stored.setGeneration(TrophyItem.generation(stack));
    }
    @Override public ItemStack getCloneItemStack(BlockGetter world,BlockPos pos,BlockState state) {
        return world.getBlockEntity(pos) instanceof TrophyStorage stored? stored.item():Eggs.create(shade,"?");
    }
    @Override public List<ItemStack> getDrops(BlockState state,LootParams.Builder loot) {
        return List.of(loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TrophyStorage stored? stored.item():Eggs.create(shade,"?"));
    }
    @Override public InteractionResult use(BlockState state,Level world,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
        if(player.isShiftKeyDown()) return InteractionResult.PASS;
        if(!world.isClientSide && world.getBlockEntity(pos) instanceof TrophyStorage stored) {
            Component msg=stored.item().getHoverName().copy().append("\n").append(TrophyItem.lore(stored.generation()));
            player.sendSystemMessage(msg);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    public void refresh(Player player) {
        switch(shade) {
            case CRIMSON -> player.setSecondsOnFire(2);
            case GOLDEN -> player.addEffect(new MobEffectInstance(MobEffects.GLOWING,100));
            default -> {}
        }
    }
    public static void standing(ServerPlayer player) {
        if(!player.onGround() || !player.isAlive() || player.isSpectator() || player.isPassenger()) return;
        var pos=player.mainSupportingBlockPos.orElse(null);
        if(pos==null || Math.abs(player.getY()-pos.getY()-1)>.0001) return;
        if(player.level().getBlockState(pos).getBlock() instanceof Trophy egg &&
            player.getBoundingBox().intersects(new AABB(pos).deflate(.0625,0,.0625).expandTowards(0,.001,0))) egg.refresh(player);
    }
    /** Teleport only a regular egg; preserve the generation and avoid void/unloaded destinations. */
    public void move(ServerLevel world,BlockPos from) {
        if(shade!=Shade.BLACK || !(world.getBlockEntity(from) instanceof TrophyStorage old)) return;
        String generation=old.generation(); var random=world.getRandom();
        for(int i=0;i<1000;i++) {
            BlockPos to=from.offset(random.nextInt(16)-random.nextInt(16),random.nextInt(8)-random.nextInt(8),random.nextInt(16)-random.nextInt(16));
            if(!world.isInWorldBounds(to)||!world.getWorldBorder().isWithinBounds(to)||!world.hasChunkAt(to)||!world.isEmptyBlock(to)) continue;
            BlockPos landing=to;
            while(landing.getY()>world.getMinBuildHeight() && world.isEmptyBlock(landing.below())) landing=landing.below();
            if(landing.below().equals(from) || !world.getBlockState(landing.below()).isFaceSturdy(world,landing.below(),Direction.UP)
                || !world.isUnobstructed(defaultBlockState(),to,CollisionContext.empty())) continue;
            if(!world.setBlock(to,defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_SUPPRESS_DROPS)) continue;
            if(!(world.getBlockEntity(to) instanceof TrophyStorage next)) {world.removeBlock(to,false);return;}
            next.setGeneration(generation);
            if(!world.removeBlock(from,false)) {world.removeBlock(to,false);return;}
            world.updateNeighborsAt(to,this);
            for(int j=0;j<=24;j++) {
                var v=Vec3.atCenterOf(from).lerp(Vec3.atCenterOf(to),j/24.0);
                world.sendParticles(ParticleTypes.PORTAL,v.x,v.y,v.z,4,.22,.25,.22,.1);
            }
            return;
        }
    }
}
