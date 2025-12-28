package tech.thaiiko.minesweep

import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult

class MinesweeperBlock(properties: Properties) : Block(properties) {

    override fun properties(): Properties {
        // Accessing the 'properties' field from BlockBehaviour
        return super.properties.setId(BLOCK_KEY)
    }

    companion object {
        val REVEALED: BooleanProperty = BooleanProperty.create("revealed")
        val MINE: BooleanProperty = BooleanProperty.create("mine")
        val NEIGHBORS: IntegerProperty = IntegerProperty.create("neighbors", 0, 8)

        val ID: Identifier = Identifier.fromNamespaceAndPath(Minesweeper.MOD_ID, "minesweeper_block")
        val BLOCK_KEY: ResourceKey<Block> = ResourceKey.create(Registries.BLOCK, ID)
        val ITEM_KEY: ResourceKey<Item> = ResourceKey.create(Registries.ITEM, ID)
        val BLOCK: MinesweeperBlock = register()

        fun initialize() {}

        private fun register(): MinesweeperBlock {
            val props = Properties.ofFullCopy(Blocks.STONE).setId(BLOCK_KEY)
            val block = MinesweeperBlock(props)
            Registry.register(BuiltInRegistries.BLOCK, ID, block)
            Registry.register(BuiltInRegistries.ITEM, ID, BlockItem(block, Item.Properties().setId(ITEM_KEY)))
            return block
        }
    }

    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(REVEALED, false)
                .setValue(MINE, false)
                .setValue(NEIGHBORS, 0)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(REVEALED, MINE, NEIGHBORS)
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        if (level.isClientSide) return InteractionResult.SUCCESS

        if (state.getValue(REVEALED)) return InteractionResult.PASS

        // Check for flag entity above
        val flags = level.getEntitiesOfClass(MinesweeperEntities.FlagEntity::class.java, AABB(pos.above()))
        if (flags.isNotEmpty()) {
            return InteractionResult.FAIL
        }

        // Reveal logic
        reveal(level, pos, state)

        return InteractionResult.SUCCESS
    }

    private fun reveal(level: Level, pos: BlockPos, state: BlockState) {
        if (state.getValue(REVEALED)) return
        
        // Double check for flag before recursive reveal? 
        // Usually recursive reveal skips flagged ones too?
        // But flood fill logic usually only happens on 0-neighbor reveal which shouldn't happen near mines/flags?
        // If I reveal a 0, it expands. If it hits a flagged tile that is NOT a mine (mistake), should it reveal?
        // Standard Minesweeper: Recursive reveal reveals safe tiles. If a safe tile is flagged, it usually unflags it or reveals it?
        // Actually, if you flag a safe tile, flood fill might stop there.
        // I'll check for flags in recursion too.

        val flags = level.getEntitiesOfClass(MinesweeperEntities.FlagEntity::class.java, AABB(pos.above()))
        if (flags.isNotEmpty()) return

        val newState = state.setValue(REVEALED, true)
        level.setBlock(pos, newState, 3)

        if (state.getValue(MINE)) {
            level.explode(null, pos.x.toDouble() + 0.5, pos.y.toDouble() + 1.0, pos.z.toDouble() + 0.5, 2.0f, Level.ExplosionInteraction.NONE)
        } else if (state.getValue(NEIGHBORS) == 0) {
            // Flood fill
            for (dx in -1..1) {
                for (dz in -1..1) {
                    for (dy in -1..1) {
                        if (dx == 0 && dy == 0 && dz == 0) continue
                        val neighborPos = pos.offset(dx, dy, dz)
                        val neighborState = level.getBlockState(neighborPos)
                        if (neighborState.block is MinesweeperBlock && !neighborState.getValue(REVEALED)) {
                            reveal(level, neighborPos, neighborState)
                        }
                    }
                }
            }
        }
    }
}
