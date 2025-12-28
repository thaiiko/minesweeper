package tech.thaiiko.minesweep

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.Level

object MinesweeperEntities {

    val FLAG_ENTITY_ID = Identifier.fromNamespaceAndPath(Minesweeper.MOD_ID, "flag_entity")
    val FLAG_ENTITY_KEY = ResourceKey.create(Registries.ENTITY_TYPE, FLAG_ENTITY_ID)

    val FLAG_ENTITY_TYPE: EntityType<FlagEntity> = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        FLAG_ENTITY_KEY,
        EntityType.Builder.of(::FlagEntity, MobCategory.MISC)
            .sized(0.5f, 0.5f)
            .build(FLAG_ENTITY_KEY)
    )

    fun initialize() {
        // No attributes for Display entity
    }

    class FlagEntity(type: EntityType<out Display.ItemDisplay>, level: Level) : Display.ItemDisplay(type, level) {
        
        private var initialized = false

        override fun tick() {
            super.tick()
            if (!this.level().isClientSide) {
                if (!initialized) {
                    initialized = true
                    checkPlacement()
                }
                if (this.tickCount % 20 == 0) {
                   checkPlacement()
                }
            }
        }

        private fun checkPlacement() {
             val pos = this.blockPosition().below()
             val state = this.level().getBlockState(pos)
             
             if (state.block is MinesweeperBlock) {
                 if (state.getValue(MinesweeperBlock.REVEALED)) {
                     this.discard() 
                 }
             } else {
                 this.discard()
             }
        }
    }
}
