package elgatopro300.irlcal;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CALLights implements ModInitializer {
    public static final String MOD_ID = "cal";
    public static final Logger LOGGER = LoggerFactory.getLogger("IRL CAL");

    @Override
    public void onInitialize() {
        LOGGER.info("IRL CAL mod initialized on Server/Common!");
    }
}
