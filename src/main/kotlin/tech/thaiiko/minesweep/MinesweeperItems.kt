package tech.thaiiko.minesweep

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import java.util.function.Function

object MinesweeperItems {
    fun initialize()  {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
            .register { itemGroupEntries ->  itemGroupEntries.accept(MinesweeperItems.FLAG) }
    }
    
    @JvmStatic
    fun <GenericItem : Item> register(
        name: String,
        itemFactory: Function<Item.Properties, GenericItem>,
        settings: Item.Properties
    ): GenericItem {
        val itemKey: ResourceKey<Item> = ResourceKey.create<Item>(Registries.ITEM, Identifier.fromNamespaceAndPath(
            Minesweeper.MOD_ID,
            name
        ))

        val item: GenericItem = itemFactory.apply(settings.setId(itemKey))

        Registry.register(BuiltInRegistries.ITEM, itemKey, item)
        return item
    }

    val FLAG: Item = register("flag", { p -> FlagSpawnItem(p) }, Item.Properties())

    class FlagSpawnItem(properties: Properties) : Item(properties) {
        override fun useOn(context: UseOnContext): InteractionResult {
            val level = context.level
            if (level !is ServerLevel) return InteractionResult.SUCCESS
            
            val pos = context.clickedPos.relative(context.clickedFace)
            
            val entity = MinesweeperEntities.FlagEntity(MinesweeperEntities.FLAG_ENTITY_TYPE, level)
            
            // Center in block
            entity.setPos(pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
            
            // Set appearance
            entity.setItemStack(ItemStack(MinesweeperItems.FLAG))
            entity.setItemTransform(ItemDisplayContext.FIXED)
            
            // Add to world
            level.addFreshEntity(entity)
            
            context.itemInHand.shrink(1)
            return InteractionResult.CONSUME
        }
    }
}