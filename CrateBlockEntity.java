package landfallmatcha.crate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;

public class CrateBlockEntity extends BaseContainerBlockEntity {
    public static final int SLOTS = 18; // two rows. a shulker has three, that's the trade for being cheap

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final ChestLidController lid = new ChestLidController();

    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            play(CrateFeature.OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            play(CrateFeature.CLOSE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int before, int now) {
            level.blockEvent(pos, state.getBlock(), 1, now); // ends up in triggerEvent() on every client
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == CrateBlockEntity.this;
        }
    };

    public CrateBlockEntity(BlockPos pos, BlockState state) {
        super(CrateFeature.ENTITY, pos, state);
    }

    private void play(SoundEvent sound) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.7f, 0.9f + level.random.nextFloat() * 0.2f);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CrateBlockEntity crate) {
        crate.lid.tickLid();
    }

    /** 0 is shut, 1 is all the way open. */
    public float openness(float partial) {
        return lid.getOpenness(partial);
    }

    public void recheck() {
        if (!remove) openers.recheckOpeners(level, worldPosition, getBlockState());
    }

    @Override
    public boolean triggerEvent(int event, int value) {
        if (event != 1) return super.triggerEvent(event, value);
        lid.shouldBeOpen(value > 0);
        return true;
    }

    @Override
    public void startOpen(Player player) {
        if (!remove && !player.isSpectator()) openers.incrementOpeners(player, level, worldPosition, getBlockState());
    }

    @Override
    public void stopOpen(Player player) {
        if (!remove && !player.isSpectator()) openers.decrementOpeners(player, level, worldPosition, getBlockState());
    }

    /** Hoppers ask this too, so nobody can sneak a shulker in that way. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new CrateMenu(id, inventory, this);
    }

    /** Vanilla's two row chest screen, except the slots listen to canPlaceItem. */
    private static class CrateMenu extends ChestMenu {
        CrateMenu(int id, Inventory inventory, CrateBlockEntity crate) {
            super(MenuType.GENERIC_9x2, id, inventory, crate, 2);
            for (int i = 0; i < SLOTS; i++) {
                var old = slots.get(i);
                var picky = new net.minecraft.world.inventory.Slot(crate, i, old.x, old.y) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return container.canPlaceItem(getContainerSlot(), stack);
                    }
                };
                picky.index = i;
                slots.set(i, picky);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.landfall_matcha.tea_chest");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }
}
