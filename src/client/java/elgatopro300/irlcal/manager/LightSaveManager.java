package elgatopro300.irlcal.manager;

import elgatopro300.irlcal.CALLightsClient;
import elgatopro300.irlcal.light.LightConfig;

import net.minecraft.client.MinecraftClient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * World-scoped JSON persistence adapter for persistent CAL lights.
 */
public class LightSaveManager
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type DTO_LIST_TYPE = new TypeToken<ArrayList<LightInstanceDto>>() {}.getType();

    private static String lastWorldId;

    public static void tick(MinecraftClient client)
    {
        if (client.world == null)
        {
            if (lastWorldId != null)
            {
                saveLights(lastWorldId);
                lastWorldId = null;
                LightManager.INSTANCE.clear();
            }

            return;
        }

        String currentId = getCurrentWorldId(client);

        if (currentId == null)
        {
            return;
        }

        if (!currentId.equals(lastWorldId))
        {
            if (lastWorldId != null)
            {
                saveLights(lastWorldId);
            }

            lastWorldId = currentId;
            loadLights(currentId);
            LightConfig.holdBake = LightConfig.holdBakeOnJoin;
        }
    }

    public static void saveLights(String worldId)
    {
        if (worldId == null)
        {
            return;
        }

        File file = getSaveFile(worldId);

        try
        {
            List<LightInstanceDto> list = LightDtoMapper.collectPersistentDtos(LightManager.INSTANCE);

            try (FileWriter writer = new FileWriter(file))
            {
                GSON.toJson(list, writer);
            }

            CALLightsClient.LOGGER.info("Saved {} persistent lights for world: {}", list.size(), worldId);
        }
        catch (Exception e)
        {
            CALLightsClient.LOGGER.error("Failed to save lights for world: {}", worldId, e);
        }
    }

    public static void loadLights(String worldId)
    {
        if (worldId == null)
        {
            return;
        }

        LightManager.INSTANCE.clear();

        File file = getSaveFile(worldId);
        boolean migrated = false;

        if (!file.exists())
        {
            File legacy = getLegacySaveFile(worldId);

            if (legacy.exists())
            {
                file = legacy;
                migrated = true;
            }
            else
            {
                CALLightsClient.LOGGER.info("No saved lights found for world: {}", worldId);
                return;
            }
        }

        try (FileReader reader = new FileReader(file))
        {
            List<LightInstanceDto> dtos = GSON.fromJson(reader, DTO_LIST_TYPE);

            if (dtos != null)
            {
                for (LightInstanceDto dto : dtos)
                {
                    LightDtoMapper.applyToManager(LightManager.INSTANCE, dto, true);
                }

                CALLightsClient.LOGGER.info("Loaded {} persistent lights for world: {}", dtos.size(), worldId);

                if (migrated)
                {
                    saveLights(worldId);
                }
            }
        }
        catch (Exception e)
        {
            CALLightsClient.LOGGER.error("Failed to load lights for world: {}", worldId, e);
        }
    }

    public static void forceSaveCurrent()
    {
        if (lastWorldId != null)
        {
            saveLights(lastWorldId);
        }
    }

    private static String getCurrentWorldId(MinecraftClient client)
    {
        if (client.isInSingleplayer() && client.getServer() != null)
        {
            return "singleplayer_" + client.getServer().getSaveProperties().getLevelName();
        }
        else if (client.getCurrentServerEntry() != null)
        {
            return "multiplayer_" + client.getCurrentServerEntry().address.replace(":", "_");
        }
        else if (client.world != null)
        {
            return "world_" + client.world.getRegistryKey().getValue().getPath();
        }

        return null;
    }

    private static File getSaveFile(String worldId)
    {
        File dir = new File(MinecraftClient.getInstance().runDirectory, "config/irlcal/saved_lights");

        if (!dir.exists())
        {
            dir.mkdirs();
        }

        String safeId = worldId.replaceAll("[^a-zA-Z0-9_.-]", "_");

        return new File(dir, safeId + ".json");
    }

    private static File getLegacySaveFile(String worldId)
    {
        File dir = new File(MinecraftClient.getInstance().runDirectory, "config/cal_lights/saved_lights");
        String safeId = worldId.replaceAll("[^a-zA-Z0-9_.-]", "_");

        return new File(dir, safeId + ".json");
    }
}
