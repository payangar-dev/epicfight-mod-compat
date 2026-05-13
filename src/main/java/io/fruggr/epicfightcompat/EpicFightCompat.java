package io.fruggr.epicfightcompat;

import com.mojang.logging.LogUtils;
import io.fruggr.epicfightcompat.compat.CompatRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import org.slf4j.Logger;

@Mod(EpicFightCompat.MOD_ID)
public class EpicFightCompat {
    public static final String MOD_ID = "epicfightcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EpicFightCompat(IEventBus modEventBus) {
        LOGGER.info("Epic Fight Compat initializing");
        modEventBus.addListener(this::onAttributeModification);
    }

    private void onAttributeModification(EntityAttributeModificationEvent event) {
        CompatRegistry.forEachActive(module -> module.registerAttributes(event));
    }
}
