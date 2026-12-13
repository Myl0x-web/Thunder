package dev.thunderstorm

import net.fabricmc.api.ModInitializer
import org.slf4j.LoggerFactory

object ThunderStorm : ModInitializer {
    const val MOD_ID = "thunderstorm"
    val LOGGER = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        LOGGER.info("ThunderStorm common initialized")
    }
}
