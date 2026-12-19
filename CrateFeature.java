package landfallmatcha.crate;

import landfallmatcha.lib.Reg;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The tea chest: a budget shulker box. Wood, leather and a chest get you 18 slots you can pick up and carry. */
public final class CrateFeature {
    public static final SoundEvent OPEN = Reg.sound("tea_chest_open");
    public static final SoundEvent CLOSE = Reg.sound("tea_chest_close");

    public static final CrateBlock BLOCK = Reg.block("tea_chest", new CrateBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY).ignitedByLava()));

    public static final BlockEntityType<CrateBlockEntity> ENTITY = Reg.blockEntity("tea_chest", CrateBlockEntity::new, BLOCK);

    public static final Item ITEM = Reg.item("tea_chest", new BlockItem(BLOCK, new Item.Properties().stacksTo(1)) {
        @Override
        public boolean canFitInsideContainerItems() {
            return false; // no chests in chests in chests
        }
    });

    public static void init() {
        Reg.showInTab(out -> out.accept(ITEM));
    }
}
