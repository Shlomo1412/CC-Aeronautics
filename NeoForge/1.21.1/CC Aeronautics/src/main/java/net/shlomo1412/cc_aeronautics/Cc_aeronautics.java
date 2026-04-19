package net.shlomo1412.cc_aeronautics;

import com.mojang.logging.LogUtils;
import dan200.computercraft.api.ComputerCraftAPI;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Cc_aeronautics.MODID)
public class Cc_aeronautics {
    public static final String MODID = "cc_aeronautics";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Cc_aeronautics(IEventBus modEventBus, ModContainer modContainer) {
        ComputerCraftAPI.registerAPIFactory(SubLevelAPI::new);
        LOGGER.info("CC Aeronautics loaded — subLevel API registered");
    }
}
