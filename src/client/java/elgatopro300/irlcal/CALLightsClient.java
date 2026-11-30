package elgatopro300.irlcal;

import elgatopro300.irlcal.bbs.client.BbsRuntimeBridge;
import elgatopro300.irlcal.bbs.client.diag.VlProfiler;
import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.core.light.IrlSamplers;
import elgatopro300.irlcal.core.light.shadow.RedactorEntityCasterSource;
import elgatopro300.irlcal.core.light.shadow.ShadowBakeProbe;
import elgatopro300.irlcal.core.light.shadow.ShadowEngine;
import elgatopro300.irlcal.core.patcher.Patcher;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.light.LightConfig;
import elgatopro300.irlcal.light.LightGuideRenderer;
import elgatopro300.irlcal.light.auto.AutoLightManager;
import elgatopro300.irlcal.light.cookie.CookieArray;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.LightSaveManager;
import elgatopro300.irlcal.patcher.CALPatcherHost;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALEditorScreen;
import elgatopro300.irlcal.ui.state.EditorSessionState;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.math.Vec3d;

import org.lwjgl.opengl.GL30;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Fabric client entrypoint for IRL CAL Editor.
 */
public class CALLightsClient implements ClientModInitializer
{
    public static final Logger LOGGER = LoggerFactory.getLogger("IRL CAL Editor Client");
    public static KeyBinding editorKeyBinding;
    public static KeyBinding createLightKeyBinding;

    private final EditorSessionState sessionState = new EditorSessionState();

    @Override
    public void onInitializeClient()
    {
        LOGGER.info("IRL CAL Editor mod initialized on Client!");
        LightGuideRenderer.register();

        boolean bbsPresent = FabricLoader.getInstance().isModLoaded("bbs");

        Patcher.install(new CALPatcherHost());
        IrlSamplers.register("irl_cookieArray", CookieArray::getGlTextureId, GL30.GL_TEXTURE_2D_ARRAY);
        RenderApi.registerProfilerHud();
        ShadowEngine.installBakeProbe(new ShadowBakeProbe()
        {
            @Override
            public boolean detailedTimings()
            {
                return VlProfiler.detailedTimings();
            }

            @Override
            public void section(String name)
            {
                VlProfiler.switchPass(name);
            }

            @Override
            public void counter(String key, int amount)
            {
                VlProfiler.counter(key, amount);
            }
        });

        if (bbsPresent)
        {
            LOGGER.info("BBS/CML detected — enabling unified BBS forms, silhouettes, and replay tracking.");
            BbsRuntimeBridge.init();
            ShadowEngine.install(BbsRuntimeBridge.createCasterSource(), LightConfig.SHADOW);
        }
        else
        {
            ShadowEngine.install(new RedactorEntityCasterSource(), LightConfig.SHADOW);
        }

        editorKeyBinding = CalPlatform.registerKeyBinding(
            "key.cal.editor",
            CalInputKeys.KEY_F8,
            "category.cal",
            "cal"
        );

        createLightKeyBinding = CalPlatform.registerKeyBinding(
            "key.cal.create_light",
            CalInputKeys.KEY_F7,
            "category.cal",
            "cal"
        );

        ClientLifecycleEvents.CLIENT_STARTED.register(client ->
        {
            LOGGER.info("Initializing IRL CAL Editor Icons...");
            CalLightsIcons.init();

            LOGGER.info("Initializing IRL CAL Editor 3D Gizmo...");
            LightGizmo.INSTANCE.init();

            LOGGER.info("Initializing IRL CAL Editor cookie array...");
            CookieArray.init();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            LightSaveManager.tick(client);
            LightManager.INSTANCE.tick();

            if (client.world != null && client.player != null)
            {
                AutoLightManager.tick(
                    client.world,
                    client.player.getX(),
                    client.player.getEyeY(),
                    client.player.getZ()
                );
            }

            while (editorKeyBinding.wasPressed())
            {
                if (client.player != null && RenderApi.screen() == null)
                {
                    CalPlatform.setScreen(new CALEditorScreen(this.sessionState));
                }
            }

            while (createLightKeyBinding.wasPressed())
            {
                if (client.player != null)
                {
                    Vec3d p = RenderApi.cameraPosition(RenderApi.camera());
                    int id = ThreadLocalRandom.current().nextInt(100000, 999999);
                    boolean isSpot = ThreadLocalRandom.current().nextBoolean();

                    if (isSpot)
                    {
                        /* angle=35, soft=10, distance=12 (IRL defaults) */
                        LightInstance light = LightManager.INSTANCE.updateSpot(
                            id,
                            (float) p.x,
                            (float) p.y,
                            (float) p.z,
                            0F,
                            -1F,
                            0F,
                            1F,
                            1F,
                            1F,
                            1F,
                            35F,
                            10F,
                            12F
                        );

                        light.persistent = true;
                        CalPlatform.actionBarTranslatable("message.cal.created_spot", id);
                    }
                    else
                    {
                        LightInstance light = LightManager.INSTANCE.updatePoint(
                            id,
                            (float) p.x,
                            (float) p.y,
                            (float) p.z,
                            1F,
                            1F,
                            1F,
                            1F,
                            6F
                        );

                        light.persistent = true;
                        CalPlatform.actionBarTranslatable("message.cal.created_point", id);
                    }
                }
            }
        });

        /* Light registration and shadow baking are handled by FramePipeline in GameRendererLightMixin. */
    }
}
