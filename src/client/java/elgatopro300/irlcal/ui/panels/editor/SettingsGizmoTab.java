package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UITrackpad;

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
            new UITrackpad(UIKeys.GIZMO_SIZE, EditorSettings.INSTANCE.gizmoSize, 2F, 25F, val ->
            {
                EditorSettings.INSTANCE.gizmoSize = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.5F),
            () -> EditorSettings.INSTANCE.gizmoSize
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_THICKNESS, EditorSettings.INSTANCE.gizmoThickness, 0.3F, 3F, val ->
            {
                EditorSettings.INSTANCE.gizmoThickness = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> EditorSettings.INSTANCE.gizmoThickness
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_OPACITY, EditorSettings.INSTANCE.gizmoOpacity, 0.1F, 1F, val ->
            {
                EditorSettings.INSTANCE.gizmoOpacity = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.05F),
            () -> EditorSettings.INSTANCE.gizmoOpacity
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_PLANE_SIZE, EditorSettings.INSTANCE.gizmoPlaneSize, 0.25F, 3F, val ->
            {
                EditorSettings.INSTANCE.gizmoPlaneSize = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> EditorSettings.INSTANCE.gizmoPlaneSize
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_TRACKBALL_SCALE, EditorSettings.INSTANCE.gizmoTrackballScale, 1F, 5F, val ->
            {
                EditorSettings.INSTANCE.gizmoTrackballScale = Math.round(val);
                EditorSettings.INSTANCE.save();
            }).setArrowStep(1F),
            () -> EditorSettings.INSTANCE.gizmoTrackballScale
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_HITBOX, EditorSettings.INSTANCE.gizmoHitbox, 0.5F, 2F, val ->
            {
                EditorSettings.INSTANCE.gizmoHitbox = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.1F),
            () -> EditorSettings.INSTANCE.gizmoHitbox
        ));
        this.leftTracks.add(new TrackpadBinding(
            new UITrackpad(UIKeys.GIZMO_GUIDE_OPACITY, EditorSettings.INSTANCE.gizmoGuideOpacity, 0.05F, 1F, val ->
            {
                EditorSettings.INSTANCE.gizmoGuideOpacity = val;
                EditorSettings.INSTANCE.save();
            }).setArrowStep(0.05F),
            () -> EditorSettings.INSTANCE.gizmoGuideOpacity
        ));
    }

    /**
     * Renders the two-column CML 3.0 gizmo configuration panel.
     */
    public void render(UIContext ctx, int contentX, int startY)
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
            UIKeys.GIZMO_STYLE_1.get(),
            UIKeys.GIZMO_STYLE_2.get(),
            UIKeys.GIZMO_STYLE_3.get()
        };

        ctx.batcher.text(UIKeys.GIZMO_STYLE.get(), rightX, ry, UITheme.TEXT_PRIMARY);
        ry += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, rightX, ry, SettingsEngineTabs.COL_W, 16, styles, EditorSettings.INSTANCE.gizmoStyle);
        ry += 26;

        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, UIKeys.GIZMO_KEEP_SCREEN_SIZE.get(), EditorSettings.INSTANCE.gizmoKeepScreenSize);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, UIKeys.GIZMO_FLIP_AXES.get(), EditorSettings.INSTANCE.gizmoFlipAxes);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, UIKeys.GIZMO_FULL_RINGS.get(), EditorSettings.INSTANCE.gizmoFullRotationRings);
        ry += 18;
        SettingsEngineTabs.drawCheckbox(ctx, rightX, ry, SettingsEngineTabs.COL_W, UIKeys.GIZMO_HIDE_INACTIVE.get(), EditorSettings.INSTANCE.gizmoHideInactiveHandles);
        ry += 24;

        boolean hoverReset = ctx.mouseX >= rightX && ctx.mouseX < rightX + 110 && ctx.mouseY >= ry && ctx.mouseY < ry + 16;

        UITheme.drawSurfaceButton(ctx, rightX, ry, 110, 16, UITheme.ACCENT_PRIMARY, false, hoverReset);

        String resetText = UIKeys.GIZMO_RESET.get();
        int tw = CalPlatform.textWidth(resetText);

        ctx.batcher.text(resetText, rightX + (110 - tw) / 2, ry + 4, hoverReset ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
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
            EditorSettings.INSTANCE.gizmoStyle = i;
            EditorSettings.INSTANCE.save();
        }))
        {
            return true;
        }

        ry += 26;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { EditorSettings.INSTANCE.gizmoKeepScreenSize = !EditorSettings.INSTANCE.gizmoKeepScreenSize; EditorSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { EditorSettings.INSTANCE.gizmoFlipAxes = !EditorSettings.INSTANCE.gizmoFlipAxes; EditorSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { EditorSettings.INSTANCE.gizmoFullRotationRings = !EditorSettings.INSTANCE.gizmoFullRotationRings; EditorSettings.INSTANCE.save(); return true; }
        ry += 18;
        if (SettingsEngineTabs.isCheckboxHit(mx, my, rightX, ry, SettingsEngineTabs.COL_W)) { EditorSettings.INSTANCE.gizmoHideInactiveHandles = !EditorSettings.INSTANCE.gizmoHideInactiveHandles; EditorSettings.INSTANCE.save(); return true; }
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
        EditorSettings s = EditorSettings.INSTANCE;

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

    private record TrackpadBinding(UITrackpad trackpad, DoubleSupplier getter)
    {
    }
}
