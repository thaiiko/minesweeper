package tech.thaiiko.minesweep

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.context.CommandContext
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import kotlin.random.Random

object MinesweeperCommand {
    fun register() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            registerCommand(dispatcher)
        }
    }

    private fun registerCommand(dispatcher: CommandDispatcher<CommandSourceStack>) {
        dispatcher.register(
            Commands.literal("minesweeper")
                .then(Commands.literal("gen")
                    .then(Commands.argument("width", IntegerArgumentType.integer(2, 50))
                        .then(Commands.argument("height", IntegerArgumentType.integer(2, 50))
                            .then(Commands.argument("mines", IntegerArgumentType.integer(1))
                                .executes { ctx -> generateMinesweeper(ctx) }
                            )
                        )
                    )
                )
        )
    }

    private fun generateMinesweeper(ctx: CommandContext<CommandSourceStack>): Int {
        val src = ctx.source
        val player = src.entity as? ServerPlayer ?: return 0
        val width = IntegerArgumentType.getInteger(ctx, "width")
        val height = IntegerArgumentType.getInteger(ctx, "height")
        val mines = IntegerArgumentType.getInteger(ctx, "mines")

        if (mines >= width * height) {
            src.sendFailure(Component.literal("Too many mines for the grid size!"))
            return 0
        }

        val startPos = player.blockPosition().below()
        val level = src.level

        // 1. Initialize grid (false = empty, true = mine)
        val grid = Array(width) { BooleanArray(height) }
        var placedMines = 0
        while (placedMines < mines) {
            val x = Random.nextInt(width)
            val z = Random.nextInt(height)
            if (!grid[x][z]) {
                grid[x][z] = true
                placedMines++
            }
        }

        // 2. Place blocks
        for (x in 0 until width) {
            for (z in 0 until height) {
                val isMine = grid[x][z]
                var neighbors = 0
                if (!isMine) {
                    for (dx in -1..1) {
                        for (dz in -1..1) {
                            if (dx == 0 && dz == 0) continue
                            val nx = x + dx
                            val nz = z + dz
                            if (nx in 0 until width && nz in 0 until height) {
                                if (grid[nx][nz]) neighbors++
                            }
                        }
                    }
                }

                val worldPos = startPos.offset(x, 0, z)
                val state = MinesweeperBlock.BLOCK.defaultBlockState()
                    .setValue(MinesweeperBlock.MINE, isMine)
                    .setValue(MinesweeperBlock.NEIGHBORS, neighbors)
                    .setValue(MinesweeperBlock.REVEALED, false)

                level.setBlock(worldPos, state, 3)
            }
        }

        src.sendSuccess({ Component.literal("Generated Minesweeper grid ($width x $height) with $mines mines.") }, true)
        return 1
    }
}
