package elgatopro300.cal_lights.ui.panels.editor;

import elgatopro300.cal_lights.light.LightConfig;
import elgatopro300.cal_lights.light.auto.AutoLightManager;
import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.elements.CLUITrackpad;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;

/**
 * Renders and handles input for the engine settings tabs (Shadows, Volumetrics, Outline, Auto Lights).
 */
public class SettingsEngineTabs
{
    public static final int COL_W = 200;
    public static final int ITEM_SPACING = 20;

    private final List<TrackpadBinding> shadowTracks = new ArrayList<>();
    private final List<TrackpadBinding> surfaceTracks = new ArrayList<>();
    private final List<TrackpadBinding> volumetricLeftTracks = new ArrayList<>();
    private final List<TrackpadBinding> volumetricRightTracks = new ArrayList<>();
    private final List<TrackpadBinding> outlineTracks = new ArrayList<>();
    private final List<TrackpadBinding> autoLightTracks = new ArrayList<>();

    public SettingsEngineTabs()
    {
        this.shadowTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SHADOW_BLOCK_RADIUS, LightConfig.shadowBlockRadius, 4F, 96F, val -> LightConfig.shadowBlockRadius = Math.round(val)).setArrowStep(1F),
            () -> LightConfig.shadowBlockRadius
        ));
        this.shadowTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SHADOW_SOFTNESS, LightConfig.shadowSoftness, 0F, 0.8F, val -> LightConfig.shadowSoftness = val).setArrowStep(0.01F),
            () -> LightConfig.shadowSoftness
        ));
        this.shadowTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.MAX_SHADER_LIGHTS, LightConfig.maxShaderLights, 0F, 2048F, val -> LightConfig.maxShaderLights = Math.round(val)).setArrowStep(8F),
            () -> LightConfig.maxShaderLights
        ));

        this.surfaceTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SURFACE_INTENSITY, LightConfig.surfaceIntensity, 0F, 4F, val -> LightConfig.surfaceIntensity = val).setArrowStep(0.05F),
            () -> LightConfig.surfaceIntensity
        ));
        this.surfaceTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SURFACE_SPECULAR_INTENSITY, LightConfig.surfaceSpecularIntensity, 0F, 4F, val -> LightConfig.surfaceSpecularIntensity = val).setArrowStep(0.05F),
            () -> LightConfig.surfaceSpecularIntensity
        ));
        this.surfaceTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SURFACE_TOON_BANDS, LightConfig.toonBands, 2F, 8F, val -> LightConfig.toonBands = Math.round(val)).setArrowStep(1F),
            () -> LightConfig.toonBands
        ));
        this.surfaceTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.SURFACE_TOON_SMOOTH, LightConfig.toonSmooth, 0F, 0.5F, val -> LightConfig.toonSmooth = val).setArrowStep(0.02F),
            () -> LightConfig.toonSmooth
        ));

        this.volumetricLeftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_INTENSITY, LightConfig.vlIntensity, 0F, 5F, val -> LightConfig.vlIntensity = val).setArrowStep(0.05F),
            () -> LightConfig.vlIntensity
        ));
        this.volumetricLeftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_STEPS, LightConfig.vlSteps, 1F, 96F, val -> LightConfig.vlSteps = Math.round(val)).setArrowStep(1F),
            () -> LightConfig.vlSteps
        ));
        this.volumetricLeftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_MAX_DIST, LightConfig.vlMaxDist, 10F, 300F, val -> LightConfig.vlMaxDist = val).setArrowStep(5F),
            () -> LightConfig.vlMaxDist
        ));
        this.volumetricLeftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_TIP_BOOST, LightConfig.vlTipBoost, 0F, 10F, val -> LightConfig.vlTipBoost = val).setArrowStep(0.1F),
            () -> LightConfig.vlTipBoost
        ));
        this.volumetricLeftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_TIP_RADIUS, LightConfig.vlTipRadius, 0F, 10F, val -> LightConfig.vlTipRadius = val).setArrowStep(0.1F),
            () -> LightConfig.vlTipRadius
        ));

        this.volumetricRightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_NOISE_AMOUNT, LightConfig.vlNoiseAmount, 0F, 1F, val -> LightConfig.vlNoiseAmount = val).setArrowStep(0.05F),
            () -> LightConfig.vlNoiseAmount
        ));
        this.volumetricRightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_NOISE_SCALE, LightConfig.vlNoiseScale, 0.1F, 10F, val -> LightConfig.vlNoiseScale = val).setArrowStep(0.1F),
            () -> LightConfig.vlNoiseScale
        ));
        this.volumetricRightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_NOISE_SPEED, LightConfig.vlNoiseSpeed, 0F, 5F, val -> LightConfig.vlNoiseSpeed = val).setArrowStep(0.25F),
            () -> LightConfig.vlNoiseSpeed
        ));
        this.volumetricRightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.VL_NOISE_MORPH, LightConfig.vlNoiseMorph, 0F, 3F, val -> LightConfig.vlNoiseMorph = val).setArrowStep(0.25F),
            () -> LightConfig.vlNoiseMorph
        ));

        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_STRENGTH, LightConfig.outlineStrength, 0F, 3F, val -> LightConfig.outlineStrength = val).setArrowStep(0.05F),
            () -> LightConfig.outlineStrength
        ));
        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_PIXEL_SIZE, LightConfig.outlinePixelSize, 1F, 6F, val -> LightConfig.outlinePixelSize = Math.round(val)).setArrowStep(1F),
            () -> LightConfig.outlinePixelSize
        ));
        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_FRESNEL_POWER, LightConfig.outlineFresnelPower, 0.1F, 10F, val -> LightConfig.outlineFresnelPower = val).setArrowStep(0.1F),
            () -> LightConfig.outlineFresnelPower
        ));
        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_BACK, LightConfig.outlineBack, 0F, 2F, val -> LightConfig.outlineBack = val).setArrowStep(0.05F),
            () -> LightConfig.outlineBack
        ));
        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_FRONT_STRENGTH, LightConfig.outlineFrontStrength, 0F, 1.5F, val -> LightConfig.outlineFrontStrength = val).setArrowStep(0.05F),
            () -> LightConfig.outlineFrontStrength
        ));
        this.outlineTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.OUTLINE_GLOW_STRENGTH, LightConfig.outlineGlowStrength, 0F, 1F, val -> LightConfig.outlineGlowStrength = val).setArrowStep(0.05F),
            () -> LightConfig.outlineGlowStrength
        ));

        this.autoLightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.AUTO_LIGHT_INTENSITY, LightConfig.autoLightIntensity, 0F, 5F, val -> LightConfig.autoLightIntensity = val).setArrowStep(0.05F),
            () -> LightConfig.autoLightIntensity
        ));
        this.autoLightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.AUTO_LIGHT_REACH, LightConfig.autoLightReach, 0.25F, 3F, val -> LightConfig.autoLightReach = val).setArrowStep(0.05F),
            () -> LightConfig.autoLightReach
        ));
        this.autoLightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.AUTO_LIGHT_RADIUS, LightConfig.autoLightRadius, 8F, 96F, val -> LightConfig.autoLightRadius = Math.round(val)).setArrowStep(1F),
            () -> LightConfig.autoLightRadius
        ));
        this.autoLightTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.AUTO_LIGHT_MAX, LightConfig.autoLightMax, 0F, 2000F, val -> LightConfig.autoLightMax = Math.round(val)).setArrowStep(10F),
            () -> LightConfig.autoLightMax
        ));
    }

    public static void drawCheckbox(CLUIContext ctx, int x, int y, int hitW, String label, boolean checked)
    {
        int boxSize = 10;
        boolean hover = isCheckboxHit(ctx.mouseX, ctx.mouseY, x, y, hitW);

        ctx.batcher.box(x, y + 1, x + boxSize, y + 1 + boxSize, hover ? 0xFF2A2A35 : 0xFF141418);
        ctx.batcher.outline(x, y + 1, x + boxSize, y + 1 + boxSize, hover ? 0xFFFFAA00 : 0xFF3E3E4D, 1);

        if (checked)
        {
            ctx.batcher.box(x + 2, y + 3, x + boxSize - 2, y + boxSize - 1, 0xFFFFAA00);
        }

        ctx.batcher.text(label, x + boxSize + 6, y + 2, 0xFFE0E0E0);
    }

    public static boolean isCheckboxHit(int mx, int my, int x, int y, int hitW)
    {
        return mx >= x && mx < x + hitW && my >= y && my < y + 12;
    }

    public static void drawSegmentedBar(CLUIContext ctx, int x, int y, int totalW, int h, String[] labels, int activeIdx)
    {
        int gap = 3;
        int segW = (totalW - gap * (labels.length - 1)) / labels.length;

        for (int i = 0; i < labels.length; i++)
        {
            int btnX = x + i * (segW + gap);
            boolean hover = ctx.mouseX >= btnX && ctx.mouseX < btnX + segW && ctx.mouseY >= y && ctx.mouseY < y + h;
            boolean isCurrent = activeIdx == i;
            int bg = isCurrent ? 0xFF1976D2 : (hover ? 0xFF2A2A35 : 0xFF1E1E24);

            ctx.batcher.box(btnX, y, btnX + segW, y + h, bg);
            ctx.batcher.outline(btnX, y, btnX + segW, y + h, isCurrent ? 0xFF64B5F6 : 0xFF3E3E4D, 1);

            int textW = MinecraftClient.getInstance().textRenderer.getWidth(labels[i]);

            ctx.batcher.text(labels[i], btnX + (segW - textW) / 2, y + (h >= 16 ? 4 : 3), isCurrent ? 0xFFFFFFFF : 0xFFBBBBBB);
        }
    }

    public static boolean handleSegmentedClick(int mx, int my, int x, int y, int totalW, int h, int count, IntConsumer onPick)
    {
        if (my < y || my >= y + h)
        {
            return false;
        }

        int gap = 3;
        int segW = (totalW - gap * (count - 1)) / count;

        for (int i = 0; i < count; i++)
        {
            int btnX = x + i * (segW + gap);

            if (mx >= btnX && mx < btnX + segW)
            {
                onPick.accept(i);
                return true;
            }
        }

        return false;
    }

    public void renderTab(CLUIContext ctx, int category, int contentX, int startY)
    {
        switch (category)
        {
            case 4 -> this.renderShadowsTab(ctx, contentX, startY);
            case 5 -> this.renderVolumetricsTab(ctx, contentX, startY);
            case 6 -> this.renderOutlineTab(ctx, contentX, startY);
            case 7 -> this.renderAutoLightsTab(ctx, contentX, startY);
            case 9 -> this.renderSurfaceTab(ctx, contentX, startY);
            default -> {}
        }
    }

    public boolean mouseClicked(int category, int mx, int my, int btn, int startY, int contentX)
    {
        return switch (category)
        {
            case 4 -> this.handleShadowsClick(mx, my, btn, startY, contentX);
            case 5 -> this.handleVolumetricsClick(mx, my, btn, startY, contentX);
            case 6 -> this.handleOutlineClick(mx, my, btn, startY, contentX);
            case 7 -> this.handleAutoLightsClick(mx, my, btn, startY, contentX);
            case 9 -> this.handleSurfaceClick(mx, my, btn, startY, contentX);
            default -> false;
        };
    }

    public boolean mouseReleased(int category, int mx, int my, int btn)
    {
        for (TrackpadBinding binding : this.activeCategoryTracks(category))
        {
            if (binding.trackpad.mouseReleased(mx, my, btn))
            {
                return true;
            }
        }

        return false;
    }

    public boolean mouseDragged(int category, double mx, double my, int btn, double dx, double dy)
    {
        for (TrackpadBinding binding : this.activeCategoryTracks(category))
        {
            if (binding.trackpad.mouseDragged(mx, my, btn, dx, dy))
            {
                return true;
            }
        }

        return false;
    }

    private void renderShadowsTab(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;

        ctx.batcher.text(CALKeys.SHADOW_QUALITY.get(), contentX, curY, 0xFFCCCCCC);
        curY += 12;
        drawSegmentedBar(ctx, contentX, curY, COL_W, 14, new String[] { "LOW", "MED", "HIGH", "ULTRA" }, LightConfig.shadowQuality);
        curY += 20;

        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SHADOWS_LIVE.get(), LightConfig.shadowsLive);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SHADOW_CACHE.get(), LightConfig.shadowCache);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SHADOW_BLOCKS.get(), LightConfig.shadowBlocks);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SHADOW_PARTIAL_TILE.get(), LightConfig.shadowPartialTile);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.HOLD_BAKE.get(), LightConfig.holdBake);

        this.renderTrackpadColumn(ctx, this.shadowTracks, contentX + 215, startY);
    }

    private void renderSurfaceTab(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;

        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SURFACE_DIFFUSE.get(), LightConfig.surfaceDiffuse);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SURFACE_SPECULAR.get(), LightConfig.surfaceSpecular);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.SURFACE_TOON.get(), LightConfig.toon);

        this.renderTrackpadColumn(ctx, this.surfaceTracks, contentX + 215, startY);
    }

    private void renderVolumetricsTab(CLUIContext ctx, int contentX, int startY)
    {
        this.renderTrackpadColumn(ctx, this.volumetricLeftTracks, contentX, startY);

        int rightColX = contentX + 215;

        this.renderTrackpadColumn(ctx, this.volumetricRightTracks, rightColX, startY);

        int togglesY = startY + this.volumetricRightTracks.size() * ITEM_SPACING;

        drawCheckbox(ctx, rightColX, togglesY, 90, CALKeys.VL_SHADOWS_TOGGLE.get(), LightConfig.vlShadows);
        drawCheckbox(ctx, rightColX + 100, togglesY, 90, CALKeys.VL_NOISE_TOGGLE.get(), LightConfig.vlNoise);
        togglesY += 15;
        drawCheckbox(ctx, rightColX, togglesY, 90, CALKeys.VL_BLUE_NOISE.get(), LightConfig.vlBlueNoise);
        drawCheckbox(ctx, rightColX + 100, togglesY, 90, CALKeys.VL_DITHER_TEMPORAL.get(), LightConfig.vlDitherTemporal);
        togglesY += 15;
        drawCheckbox(ctx, rightColX, togglesY, 90, CALKeys.VL_CLUSTER_CULL.get(), LightConfig.vlClusterCull);
        drawCheckbox(ctx, rightColX + 100, togglesY, 90, CALKeys.VL_HIZ_CULL.get(), LightConfig.vlShadowHiz);
    }

    private void renderOutlineTab(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;

        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.OUTLINE_ENABLED.get(), LightConfig.outline);
        curY += ITEM_SPACING;

        ctx.batcher.text(CALKeys.OUTLINE_TARGET.get(), contentX, curY, 0xFFCCCCCC);
        curY += 12;

        String[] tLabels = { CALKeys.TARGET_ALL.get(), CALKeys.TARGET_ENTITIES.get(), CALKeys.TARGET_BLOCKS.get() };

        drawSegmentedBar(ctx, contentX, curY, COL_W, 14, tLabels, LightConfig.outlineTarget);
        curY += 20;

        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.OUTLINE_FRONT_TOGGLE.get(), LightConfig.outlineFront);
        curY += ITEM_SPACING;
        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.OUTLINE_GLOW_TOGGLE.get(), LightConfig.outlineGlow);

        this.renderTrackpadColumn(ctx, this.outlineTracks, contentX + 215, startY);
    }

    private void renderAutoLightsTab(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;

        drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.AUTO_LIGHTS.get(), LightConfig.autoLights);
        curY += ITEM_SPACING;

        if (LightConfig.autoLights)
        {
            drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.AUTO_LIGHT_CULLING.get(), LightConfig.autoLightCulling);
            curY += ITEM_SPACING;
            drawCheckbox(ctx, contentX, curY, COL_W, CALKeys.AUTO_LIGHT_SHADOWS.get(), LightConfig.autoLightShadows);
        }

        int rightColX = contentX + 215;

        if (LightConfig.autoLights)
        {
            this.renderTrackpadColumn(ctx, this.autoLightTracks, rightColX, startY);
            curY = startY + this.autoLightTracks.size() * ITEM_SPACING;
        }
        else
        {
            curY = startY;
        }

        ctx.batcher.text(CALKeys.AUTO_LIGHT_ACTIVE.get(AutoLightManager.activeCount()), rightColX, curY, 0xFF888899);
    }

    private boolean handleShadowsClick(int mx, int my, int btn, int startY, int contentX)
    {
        int curY = startY + 12;

        if (handleSegmentedClick(mx, my, contentX, curY, COL_W, 14, 4, i -> LightConfig.shadowQuality = i))
        {
            return true;
        }

        curY += 20;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.shadowsLive = !LightConfig.shadowsLive; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.shadowCache = !LightConfig.shadowCache; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.shadowBlocks = !LightConfig.shadowBlocks; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.shadowPartialTile = !LightConfig.shadowPartialTile; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.holdBake = !LightConfig.holdBake; return true; }

        return this.clickTrackpadList(this.shadowTracks, mx, my, btn);
    }

    private boolean handleSurfaceClick(int mx, int my, int btn, int startY, int contentX)
    {
        int curY = startY;

        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.surfaceDiffuse = !LightConfig.surfaceDiffuse; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.surfaceSpecular = !LightConfig.surfaceSpecular; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.toon = !LightConfig.toon; return true; }

        return this.clickTrackpadList(this.surfaceTracks, mx, my, btn);
    }

    private boolean handleVolumetricsClick(int mx, int my, int btn, int startY, int contentX)
    {
        if (this.clickTrackpadList(this.volumetricLeftTracks, mx, my, btn)
            || this.clickTrackpadList(this.volumetricRightTracks, mx, my, btn))
        {
            return true;
        }

        int rightColX = contentX + 215;
        int togglesY = startY + this.volumetricRightTracks.size() * ITEM_SPACING;

        if (isCheckboxHit(mx, my, rightColX, togglesY, 90)) { LightConfig.vlShadows = !LightConfig.vlShadows; return true; }
        if (isCheckboxHit(mx, my, rightColX + 100, togglesY, 90)) { LightConfig.vlNoise = !LightConfig.vlNoise; return true; }
        togglesY += 15;
        if (isCheckboxHit(mx, my, rightColX, togglesY, 90)) { LightConfig.vlBlueNoise = !LightConfig.vlBlueNoise; return true; }
        if (isCheckboxHit(mx, my, rightColX + 100, togglesY, 90)) { LightConfig.vlDitherTemporal = !LightConfig.vlDitherTemporal; return true; }
        togglesY += 15;
        if (isCheckboxHit(mx, my, rightColX, togglesY, 90)) { LightConfig.vlClusterCull = !LightConfig.vlClusterCull; return true; }
        if (isCheckboxHit(mx, my, rightColX + 100, togglesY, 90)) { LightConfig.vlShadowHiz = !LightConfig.vlShadowHiz; return true; }

        return false;
    }

    private boolean handleOutlineClick(int mx, int my, int btn, int startY, int contentX)
    {
        int curY = startY;

        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.outline = !LightConfig.outline; return true; }
        curY += ITEM_SPACING + 12;

        if (handleSegmentedClick(mx, my, contentX, curY, COL_W, 14, 3, i -> LightConfig.outlineTarget = i))
        {
            return true;
        }

        curY += 20;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.outlineFront = !LightConfig.outlineFront; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.outlineGlow = !LightConfig.outlineGlow; return true; }

        return this.clickTrackpadList(this.outlineTracks, mx, my, btn);
    }

    private boolean handleAutoLightsClick(int mx, int my, int btn, int startY, int contentX)
    {
        int curY = startY;

        if (isCheckboxHit(mx, my, contentX, curY, COL_W))
        {
            LightConfig.autoLights = !LightConfig.autoLights;
            return true;
        }

        if (!LightConfig.autoLights)
        {
            return false;
        }

        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.autoLightCulling = !LightConfig.autoLightCulling; return true; }
        curY += ITEM_SPACING;
        if (isCheckboxHit(mx, my, contentX, curY, COL_W)) { LightConfig.autoLightShadows = !LightConfig.autoLightShadows; return true; }

        return this.clickTrackpadList(this.autoLightTracks, mx, my, btn);
    }

    private void renderTrackpadColumn(CLUIContext ctx, List<TrackpadBinding> bindings, int x, int startY)
    {
        int curY = startY;

        for (TrackpadBinding binding : bindings)
        {
            binding.trackpad.resize(x, curY, COL_W, 14);
            binding.trackpad.setValue((float) binding.getter.getAsDouble());
            binding.trackpad.render(ctx);
            curY += ITEM_SPACING;
        }
    }

    private boolean clickTrackpadList(List<TrackpadBinding> bindings, int mx, int my, int btn)
    {
        for (TrackpadBinding binding : bindings)
        {
            if (binding.trackpad.mouseClicked(mx, my, btn))
            {
                return true;
            }
        }

        return false;
    }

    private List<TrackpadBinding> activeCategoryTracks(int category)
    {
        return switch (category)
        {
            case 4 -> this.shadowTracks;
            case 5 ->
            {
                List<TrackpadBinding> all = new ArrayList<>(this.volumetricLeftTracks.size() + this.volumetricRightTracks.size());

                all.addAll(this.volumetricLeftTracks);
                all.addAll(this.volumetricRightTracks);
                yield all;
            }
            case 6 -> this.outlineTracks;
            case 7 -> LightConfig.autoLights ? this.autoLightTracks : List.of();
            case 9 -> this.surfaceTracks;
            default -> List.of();
        };
    }

    private record TrackpadBinding(CLUITrackpad trackpad, DoubleSupplier getter)
    {
    }
}
