package tech.thaiiko.minesweep

import net.fabricmc.api.ModInitializer
import org.slf4j.LoggerFactory

object Minesweeper : ModInitializer {
    private val logger = LoggerFactory.getLogger("minesweeper")

	const val MOD_ID = "minesweeper"

	override fun onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		logger.info("Hello Fabric world!")
		MinesweeperEntities.initialize()
		MinesweeperBlocks.initialize()
		MinesweeperItems.initialize()
		MinesweeperCommand.register()
	}
}