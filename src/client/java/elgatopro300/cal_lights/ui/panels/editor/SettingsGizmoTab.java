package elgatopro300.cal_lights.ui.panels.editor;

import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.CalSettings;
import elgatopro300.cal_lights.ui.elements.CLUITrackpad;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * Dedicated Gizmo settings tab inside {@link EditorSettingsPopup} exposing all CML 3.0
 * appearance, Style 1/2/3, and interaction knobs.
 */
public class SettingsGizmoTab
{
    private final List<TrackpadBinding> leftTracks = new ArrayList<>();

    public SettingsGizmoTab()
    {
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_SIZE, CalSettings.INSTANCE.gizmoSize, 2F, 25F, val ->
            {
                CalSettings.INSTANCE.gizmoSize = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.5F),
            () -> CalSettings.INSTANCE.gizmoSize
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_THICKNESS, CalSettings.INSTANCE.gizmoThickness, 0.3F, 3F, val ->
            {
                CalSettings.INSTANCE.gizmoThickness = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> CalSettings.INSTANCE.gizmoThickness
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_OPACITY, CalSettings.INSTANCE.gizmoOpacity, 0.1F, 1F, val ->
            {
                CalSettings.INSTANCE.gizmoOpacity = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.05F),
            () -> CalSettings.INSTANCE.gizmoOpacity
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_PLANE_SIZE, CalSettings.INSTANCE.gizmoPlaneSize, 0.25F, 3F, val ->
            {
                CalSettings.INSTANCE.gizmoPlaneSize = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> CalSettings.INSTANCE.gizmoPlaneSize
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_TRACKBALL_SCALE, CalSettings.INSTANCE.gizmoTrackballScale, 1F, 5F, val ->
            {
                CalSettings.INSTANCE.gizmoTrackballScale = Math.round(val);
                CalSettings.INSTANCE.save();
            }).setArrowStep(1F),
            () -> CalSettings.INSTANCE.gizmoTrackballScale
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_HITBOX, CalSettings.INSTANCE.gizmoHitbox, 0.5F, 2F, val ->
            {
                CalSettings.INSTANCE.gizmoHitbox = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> CalSettings.INSTANCE.gizmoHitbox
        ));
        this.leftTracks.add(new TrackpadBinding(
            new CLUITrackpad(CALKeys.GIZMO_GUIDE_OPACITY, CalSettings.INSTANCE.gizmoGuideOpacity, 0.05F, 1F, val ->
            {
                CalSettings.INSTANCE.gizmoGuideOpacity = val;
                CalSettings.INSTANCE.save();
            }).setArrowStep(0.05F),
            () -> CalSettings.INSTANCE.gizmoGuideOpacity
        ));
    }

    /**
     * Renders the two-column CML 3.0 gizmo configuration panel.
     */
    public void render(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;

        for (TrackpadBinding binding : this.leftTracks)
        {
            binding.trackpad.resize(contentX, curY, SettingsEngineTabs.COL_W, 14);
            binding.trackpad.setValue((float) binding.getter.getAsDouble());
            binding.trackpad.render(ctx);
            curY += SettingsEngineTabs.ITEM_SPACING;
        }

        int rightX = contentX + 215;
        int ry = startY;
        String[] styles = {
            CALKeys.GIZMO_STYLE_1.get(),
            CALKeys.GIZMO_STYLE_2.get(),
            CALKeys.GIZMO_STYLE_3.get()
        };

        ctx.batcher.text(CALKeys.GIZMO_STYLE.get(), rightX, ry, 0xFFCCCCCC);
        ry += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, rightX, ry, SettingsEngineTabs.COL_W, 16, styles, CalSettings.INSTANCE.gizmoStyle);
        ry += 26;

        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, CALKeys.GIZMO_KEEP_SCREEN_SIZE.get(), CalSettings.INSTANCE.gizmoKeepScreenSize);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, CALKeys.GIZMO_FLIP_AXES.get(), CalSettings.INSTANCE.gizmoFlipAxes);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, CALKeys.GIZMO_FULL_RINGS.get(), CalSettings.INSTANCE.gizmoFullRotationRings);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, CALKeys.GIZMO_HIDE_INACTIVE.get(), CalSettings.INSTANCE.gizmoHideInactiveHandles);
        ry += 24;

        boolean hoverReset = ctx.mouseX >= rightX && ctx.mouseX < rightX + 110 && ctx.mouseY >= ry && ctx.mouseY < ry + 16;

        ctx.batcher.box(rightX, ry, rightX + 110, ry + 16, hoverReset ? 0xFF3A3A4A : 0xFF1E1E24);
        ctx.batcher.outline(rightX, ry, rightX + 110, ry + 16, hoverReset ? 0xFFFFAA00 : 0xFF3E3E4D, 1);

        String resetText = CALKeys.GIZMO_RESET.get();
        int tw = MinecraftClient.getInstance().textRenderer.getWidth(resetText);

        ctx.batcher.text(resetText, rightX + (110 - tw) / 2, ry + 4, hoverReset ? 0xFFFFAA00 : 0xFFE0E0E0);
    }

    public boolean mouseClicked(int mx, int my, int btn, int startY, int contentX)
    {
        for (TrackpadBinding binding : this.leftTracks)
        {
            if (binding.trackpad.mouseClicked(mx, my, btn))
            {
                return true;
            }
        }

        int rightX = contentX + 215;
        int ry = startY + 12;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, rightX, ry, SettingsEngineTabs.COL_W, 16, 3, i ->
        {
            CalSettings.INSTANCE.gizmoStyle = i;
            CalSettings.INSTANCE.save();
        }))
        {
            return true;
        }

        ry += 26;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { CalSettings.INSTANCE.gizmoKeepScreenSize = !CalSettings.INSTANCE.gizmoKeepScreenSize; CalSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { CalSettings.INSTANCE.gizmoFlipAxes = !CalSettings.INSTANCE.gizmoFlipAxes; CalSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { CalSettings.INSTANCE.gizmoFullRotationRings = !CalSettings.INSTANCE.gizmoFullRotationRings; CalSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { CalSettings.INSTANCE.gizmoHideInactiveHandles = !CalSettings.INSTANCE.gizmoHideInactiveHandles; CalSettings.INSTANCE.save(); return true; }
        ry += 24;

        if (mx >= rightX && mx < rightX + 110 && my >= ry && my < ry + 16)
        {
            this.resetDefaults();
            return true;
        }

        return false;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        for (TrackpadBinding binding : this.leftTracks)
        {
            if (binding.trackpad.mouseReleased(mx, my, btn))
            {
                return true;
            }
        }

        return false;
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        for (TrackpadBinding binding : this.leftTracks)
        {
            if (binding.trackpad.mouseDragged(mx, my, btn, dx, dy))
            {
                return true;
            }
        }

        return false;
    }

    private void resetDefaults()
    {
        CalSettings s = CalSettings.INSTANCE;

        s.gizmoSize = 10F;
        s.gizmoThickness = 1F;
        s.gizmoOpacity = 1F;
        s.gizmoPlaneSize = 2F;
        s.gizmoStyle = 0;
        s.gizmoTrackballScale = 1;
        s.gizmoHitbox = 1F;
        s.gizmoKeepScreenSize = true;
        s.gizmoFlipAxes = true;
        s.gizmoFullRotationRings = false;
        s.gizmoHideInactiveHandles = true;
        s.gizmoGuideOpacity = 0.35F;
        s.save();
    }

    private record TrackpadBinding(CLUITrackpad trackpad, DoubleSupplier getter)
    {
    }
}
