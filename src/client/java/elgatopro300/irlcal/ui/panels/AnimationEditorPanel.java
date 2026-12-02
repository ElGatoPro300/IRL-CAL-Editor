package elgatopro300.irlcal.ui.panels;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.animation.TimelineClipboard;
import elgatopro300.irlcal.animation.TimelineTimeFormatter;
import elgatopro300.irlcal.graphics.Batcher2D;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.keys.KeybindRegistry;
import elgatopro300.irlcal.ui.panels.timeline.TimelineCurveGraph;
import elgatopro300.irlcal.ui.panels.timeline.TimelineEasingOverlay;
import elgatopro300.irlcal.ui.panels.timeline.TimelineInspectorColumn;
import elgatopro300.irlcal.ui.panels.timeline.TimelineTrackCatalog;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Timeline animation editor orchestrator: track list (Col 1), keyframe grid (Col 2),
 * and inspector/easing collaborators (Col 3).
 */
public class AnimationEditorPanel extends UIElement
{
    private static final int COL1_W = 150;
    private static final int COL3_W = 180;
    private static final int ROW_H = 18;

    private final LightInstance light;
    private final Runnable onUpdate;
    private final Set<LightKeyframe> selectedKeyframes = new HashSet<>();
    private final Set<LightKeyframe> initialSelection = new HashSet<>();
    private final Map<LightKeyframe, Float> dragStartTicks = new HashMap<>();
    private final TimelineEasingOverlay easingOverlay = new TimelineEasingOverlay();
    private final TimelineCurveGraph curveGraph = new TimelineCurveGraph();
    private final TimelineInspectorColumn inspectorColumn;

    private boolean curveMode;
    private float viewZoom = 1F;
    private float viewPan = 0F;
    private int selectedTrack = -1;
    private int selectedKeyframe = -1;
    private boolean draggingKeyframe;
    private boolean draggingPlayhead;
    private int timelineScrollY;

    private boolean isSelecting;
    private int selectStartX;
    private int selectStartY;
    private int selectEndX;
    private int selectEndY;
    private float dragStartX;
    private boolean hasPushedUndoForDrag;

    public AnimationEditorPanel(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;
        this.inspectorColumn = new TimelineInspectorColumn(
            this::getSelectedKeyframe,
            this::getSelectedTrackObj,
            this::sortKeyframesOfSelectedTrack,
            onUpdate
        );
    }

    public boolean isShowEasingDropdown()
    {
        return this.easingOverlay.isVisible();
    }

    @Override
    public void render(UIContext ctx)
    {
        LightAnimation anim = this.getOrCreateAnimation();

        anim.synchronizeTracks(this.light.isSpot, this.light.getProfile());

        UITheme.drawSurfacePanel(ctx, this.x, this.y, this.w, this.h);

        int col2W = this.w - COL1_W - COL3_W;
        int xC2 = this.x + COL1_W;
        int xC3 = this.x + this.w - COL3_W;

        this.renderTrackColumn(ctx, anim);
        this.renderGridColumn(ctx, anim, xC2, col2W);

        this.inspectorColumn.render(
            ctx,
            this.getSelectedKeyframe(),
            this.getSelectedTrackObj(),
            xC3,
            this.y,
            COL3_W,
            this.h
        );

        this.easingOverlay.render(ctx, this.getSelectedKeyframe(), xC3, this.y, COL3_W);

        if (this.isSelecting)
        {
            int x1 = Math.min(this.selectStartX, this.selectEndX);
            int x2 = Math.max(this.selectStartX, this.selectEndX);
            int y1 = Math.min(this.selectStartY, this.selectEndY);
            int y2 = Math.max(this.selectStartY, this.selectEndY);

            ctx.batcher.box(x1, y1, x2, y2, UITheme.withAlpha(UITheme.ACCENT_PRIMARY, 0.22F));
            ctx.batcher.outline(x1, y1, x2, y2, UITheme.ACCENT_PRIMARY, 1);
        }
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        LightAnimation anim = this.getOrCreateAnimation();
        int col2W = this.w - COL1_W - COL3_W;
        int xC2 = this.x + COL1_W;
        int xC3 = this.x + this.w - COL3_W;

        if (this.easingOverlay.isVisible())
        {
            return this.easingOverlay.mouseClicked(mx, my, this.getSelectedKeyframe(), xC3, this.y, COL3_W, this.onUpdate);
        }

        if (mx >= this.x && mx < xC2)
        {
            return this.handleTrackColumnClick(mx, my, anim);
        }

        if (mx >= xC2 && mx < xC3)
        {
            return this.handleGridColumnClick(mx, my, anim, xC2, col2W);
        }

        if (mx >= xC3 && mx < xC3 + COL3_W)
        {
            this.inspectorColumn.mouseClicked(
                mx,
                my,
                btn,
                this.getSelectedKeyframe(),
                this.getSelectedTrackObj(),
                xC3,
                this.y,
                COL3_W,
                this.easingOverlay
            );
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int btn)
    {
        if (this.isSelecting)
        {
            this.isSelecting = false;
            this.notifyUpdate();
        }

        this.draggingKeyframe = false;
        this.draggingPlayhead = false;
        this.curveGraph.mouseReleased();
        this.sortModifiedTracks();
        this.dragStartTicks.clear();

        return this.inspectorColumn.mouseReleased(mx, my, btn, this.getSelectedKeyframe(), this.getSelectedTrackObj());
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        LightAnimation anim = this.getOrCreateAnimation();
        int col2W = this.w - COL1_W - COL3_W;
        int xC2 = this.x + COL1_W;
        float timelineLen = this.getTimelineLength();

        if (this.curveMode && this.curveGraph.isDragging())
        {
            float viewSpan = timelineLen / this.viewZoom;
            float viewStart = this.viewPan * Math.max(0F, timelineLen - viewSpan);

            return this.curveGraph.mouseDragged(mx, my, this.getSelectedTrackObj(), xC2, this.y, col2W, this.h, timelineLen, viewStart, viewSpan, this::notifyUpdate);
        }

        if (this.draggingPlayhead)
        {
            float localMouseX = (float) (mx - (xC2 + 10));
            float newTime = (localMouseX / (col2W - 20)) * timelineLen;

            anim.playbackTimeMs = (long) Math.max(0F, Math.min(timelineLen, newTime));
            this.notifyUpdate();
            return true;
        }

        if (this.isSelecting)
        {
            this.updateSelectionBoxDrag(mx, my, anim, xC2, col2W, timelineLen);
            return true;
        }

        if (this.draggingKeyframe)
        {
            this.updateKeyframeDrag(mx, col2W, timelineLen);
            return true;
        }

        return this.inspectorColumn.mouseDragged(mx, my, btn, dx, dy, this.getSelectedKeyframe(), this.getSelectedTrackObj());
    }

    @Override
    public boolean scroll(int mx, int my, double amount)
    {
        int col2W = this.w - COL1_W - COL3_W;

        if (CalPlatform.hasControlDown() && mx >= this.x + COL1_W && mx < this.x + COL1_W + col2W && my >= this.y && my < this.y + this.h)
        {
            this.viewZoom = Math.max(1F, Math.min(8F, this.viewZoom * (amount > 0D ? 1.18F : 0.85F)));
            return true;
        }

        if (CalPlatform.hasShiftDown() && this.viewZoom > 1F && mx >= this.x + COL1_W && mx < this.x + COL1_W + col2W)
        {
            this.viewPan = Math.max(0F, Math.min(1F, this.viewPan - (float) amount * 0.10F));
            return true;
        }

        if (mx >= this.x && mx < this.x + COL1_W + col2W && my >= this.y + 38 && my < this.y + this.h)
        {
            LightAnimation anim = this.getOrCreateAnimation();
            int maxScrollY = Math.max(0, (anim.tracks.size() * ROW_H) - (this.h - 42));

            this.timelineScrollY = Math.max(0, Math.min(maxScrollY, this.timelineScrollY - (int) (amount * 18D)));
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        LightKeyframe kf = this.getSelectedKeyframe();
        LightAnimationTrack tr = this.getSelectedTrackObj();

        if (kf != null && tr != null && tr.property.equals("color") && this.inspectorColumn.kfColorPicker.keyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        LightAnimation anim = this.getOrCreateAnimation();

        boolean altDown = (modifiers & 4) != 0;

        if (KeybindRegistry.matches(KeybindRegistry.TOGGLE_CURVE_MODE, keyCode, CalPlatform.hasControlDown(), CalPlatform.hasShiftDown(), altDown))
        {
            this.curveMode = !this.curveMode;
            return true;
        }

        if (keyCode == EditorSettings.INSTANCE.keyPlayPause)
        {
            anim.isPlaying = !anim.isPlaying;
            this.notifyUpdate();
            return true;
        }

        boolean ctrl = CalPlatform.hasControlDown();

        if (ctrl && keyCode == CalInputKeys.KEY_A)
        {
            this.selectAllKeyframes();
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_C && !this.selectedKeyframes.isEmpty())
        {
            TimelineClipboard.copy(anim, this.selectedKeyframes);
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_X && !this.selectedKeyframes.isEmpty())
        {
            TimelineClipboard.copy(anim, this.selectedKeyframes);
            this.deleteSelectedKeyframes();
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_V && !TimelineClipboard.isEmpty())
        {
            UndoManager.pushState();
            TimelineClipboard.paste(anim, this.selectedKeyframes);
            this.syncPrimarySelection(anim);
            this.notifyUpdate();
            return true;
        }

        if (keyCode == CalInputKeys.KEY_DELETE && !this.selectedKeyframes.isEmpty())
        {
            this.deleteSelectedKeyframes();
            return true;
        }

        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleCharTyped(chr, modifiers))
        {
            return true;
        }

        LightKeyframe kf = this.getSelectedKeyframe();
        LightAnimationTrack tr = this.getSelectedTrackObj();

        return kf != null && tr != null && tr.property.equals("color") && this.inspectorColumn.kfColorPicker.charTyped(chr, modifiers);
    }

    private void renderTrackColumn(UIContext ctx, LightAnimation anim)
    {
        ctx.batcher.box(this.x, this.y, this.x + COL1_W, this.y + this.h, UITheme.isSurfaceBlur() ? 0x2A000000 : UITheme.surfaceDark());
        ctx.batcher.outline(this.x, this.y, this.x + COL1_W, this.y + this.h, UITheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.box(this.x, this.y, this.x + COL1_W, this.y + 16, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, this.x, this.y + 16, COL1_W);
        ctx.batcher.icon(Icons.FILM, this.x + 6, this.y, UITheme.primaryColor());
        ctx.batcher.text(UIKeys.ANIMATIONS.get(), this.x + 24, this.y + 4, UITheme.TEXT_ACTIVE);

        /* Compact BBS CML 3.0 timeline toolbar strip */
        int tbY = this.y + 18;
        int btnW = 24;
        int playX = this.x + 6;
        int rewindX = playX + btnW + 3;
        int addX = rewindX + btnW + 3;
        int delX = addX + btnW + 3;
        int curveX = delX + btnW + 3;

        UITheme.drawIconButton(ctx, playX, tbY, btnW, 16, anim.isPlaying ? Icons.PAUSE : Icons.PLAY, anim.isPlaying ? UITheme.TEXT_ACTIVE : UITheme.ACCENT_GREEN, anim.isPlaying, this.hitRect(ctx.mouseX, ctx.mouseY, playX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, rewindX, tbY, btnW, 16, Icons.STOP, UITheme.TEXT_SECONDARY, false, this.hitRect(ctx.mouseX, ctx.mouseY, rewindX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, addX, tbY, btnW, 16, Icons.ADD, UITheme.primaryColor(), false, this.hitRect(ctx.mouseX, ctx.mouseY, addX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, delX, tbY, btnW, 16, Icons.TRASH, this.selectedKeyframes.isEmpty() ? UITheme.TEXT_MUTED : UITheme.ACCENT_RED, false, this.hitRect(ctx.mouseX, ctx.mouseY, delX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, curveX, tbY, btnW, 16, Icons.CURVES, this.curveMode ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY, this.curveMode, this.hitRect(ctx.mouseX, ctx.mouseY, curveX, tbY, btnW, 16));

        List<LightAnimationTrack> tracks = anim.tracks;
        int listStartY = this.y + 38;

        ctx.batcher.clip(this.x + 4, this.y + 38, COL1_W - 8, this.h - 40);

        for (int i = 0; i < tracks.size(); i++)
        {
            LightAnimationTrack tr = tracks.get(i);
            int rowY = listStartY + i * ROW_H - this.timelineScrollY;
            boolean isSel = i == this.selectedTrack;
            boolean hoverRow = ctx.mouseX >= this.x + 4 && ctx.mouseX < this.x + COL1_W - 4
                && ctx.mouseY >= rowY && ctx.mouseY < rowY + ROW_H - 1
                && ctx.mouseY >= this.y + 38 && ctx.mouseY < this.y + this.h;
            int rowBg = UITheme.isSurfaceBlur()
                ? (isSel ? 0x44000000 : (hoverRow ? 0x36000000 : 0x24000000))
                : (isSel ? UITheme.surfaceLight() : (hoverRow ? UITheme.surfaceRaised() : UITheme.surfaceRecessed()));
            Icon tIcon = TimelineTrackCatalog.getTrackIcon(tr.property);
            int tColor = TimelineTrackCatalog.getTrackColor(tr.property);

            ctx.batcher.box(this.x + 4, rowY, this.x + COL1_W - 4, rowY + ROW_H - 1, rowBg);
            ctx.batcher.gradientH(
                this.x + 4,
                rowY,
                this.x + COL1_W - 4,
                rowY + ROW_H - 1,
                UITheme.withAlpha(tColor, isSel ? 0.28F : 0.14F),
                UITheme.withAlpha(tColor, 0.02F)
            );
            ctx.batcher.box(this.x + 4, rowY, this.x + 6, rowY + ROW_H - 1, isSel ? tColor : UITheme.withAlpha(tColor, 0.65F));
            UITheme.drawDividerH(ctx, this.x + 4, rowY + ROW_H - 1, COL1_W - 8);

            String label = UITheme.trimToWidth(TimelineTrackCatalog.getPropertyLabel(tr.property), COL1_W - 34);

            ctx.batcher.text(label, this.x + 11, rowY + 4, isSel ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
            ctx.batcher.icon(tIcon, this.x + COL1_W - 22, rowY, isSel ? UITheme.TEXT_ACTIVE : tColor);
        }

        ctx.batcher.unclip();
    }

    private void renderGridColumn(UIContext ctx, LightAnimation anim, int xC2, int col2W)
    {
        ctx.batcher.box(xC2, this.y, xC2 + col2W, this.y + this.h, UITheme.isSurfaceBlur() ? 0x22000000 : UITheme.surfaceRecessed());
        ctx.batcher.outline(xC2, this.y, xC2 + col2W, this.y + this.h, UITheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.box(xC2, this.y, xC2 + col2W, this.y + 16, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, xC2, this.y + 16, col2W);

        float timelineLen = this.getTimelineLength();
        boolean ticksMode = TimelineInspectorColumn.isTicksMode();
        float playheadTime = anim.playbackTimeMs % Math.max(timelineLen, 1F);
        int playheadX = xC2 + 10 + (int) ((playheadTime / timelineLen) * (col2W - 20));

        /* Subtle BBS CML 3.0 active playback range wash */
        if (playheadX > xC2 + 10)
        {
            ctx.batcher.box(xC2 + 10, this.y + 17, Math.min(xC2 + col2W - 10, playheadX), this.y + this.h - 1, UITheme.withAlpha(UITheme.secondaryColor(), 0.08F));
        }

        for (int t = 0; t <= 8; t++)
        {
            float tVal = (timelineLen / 8F) * t;
            int tickX = xC2 + 10 + (int) ((tVal / timelineLen) * (col2W - 20));
            boolean major = (t % 2 == 0);

            ctx.batcher.box(tickX, this.y + (major ? 9 : 12), tickX + 1, this.y + 16, major ? UITheme.outlineRaised() : UITheme.OUTLINE_SUBTLE);

            if (major)
            {
                ctx.batcher.text(TimelineTimeFormatter.formatTime(tVal, ticksMode), tickX - 10, this.y + 3, UITheme.TEXT_SECONDARY);
            }

            if (t > 0 && t < 8)
            {
                ctx.batcher.box(tickX, this.y + 16, tickX + 1, this.y + this.h, major ? 0x1AFFFFFF : 0x0CFFFFFF);
            }
        }

        ctx.batcher.clip(xC2, this.y + 16, col2W, this.h - 18);

        int listStartY = this.y + 38;
        boolean ctrlDown = CalPlatform.hasControlDown();

        if (this.curveMode)
        {
            float viewSpan = timelineLen / this.viewZoom;
            float viewStart = this.viewPan * Math.max(0F, timelineLen - viewSpan);
            LightAnimationTrack selTrack = this.getSelectedTrackObj();

            if (selTrack == null && !anim.tracks.isEmpty())
            {
                selTrack = anim.tracks.get(0);
            }

            this.curveGraph.render(ctx, anim, selTrack, this.selectedKeyframes, xC2, this.y, col2W, this.h, timelineLen, viewStart, viewSpan);
        }
        else
        {
            for (int i = 0; i < anim.tracks.size(); i++)
            {
                LightAnimationTrack tr = anim.tracks.get(i);
                int rowY = listStartY + i * ROW_H - this.timelineScrollY;
                int yCenter = rowY + (ROW_H - 1) / 2;
                int trackCol = TimelineTrackCatalog.getTrackColor(tr.property);

                if (i == this.selectedTrack)
                {
                    ctx.batcher.box(xC2 + 2, rowY, xC2 + col2W - 2, rowY + ROW_H - 1, UITheme.withAlpha(trackCol, 0.16F));
                }

                UITheme.drawDividerH(ctx, xC2 + 2, rowY + ROW_H - 1, col2W - 4);
                ctx.batcher.box(xC2 + 6, yCenter, xC2 + col2W - 6, yCenter + 1, UITheme.withAlpha(trackCol, 0.50F));

                for (LightKeyframe kf : tr.keyframes)
                {
                    if (kf.tick > timelineLen)
                    {
                        continue;
                    }

                    int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));
                    boolean isKfSel = this.selectedKeyframes.contains(kf);
                    boolean hoverKf = ctx.mouseX >= kfX - 5 && ctx.mouseX <= kfX + 5
                        && ctx.mouseY >= yCenter - 5 && ctx.mouseY <= yCenter + 5
                        && ctx.mouseY >= this.y + 16 && ctx.mouseY < this.y + this.h;
                    int kfCol = hoverKf && ctrlDown ? UITheme.ACCENT_RED : trackCol;

                    drawKeyframeMarker(ctx.batcher, kfX, yCenter, kfCol, isKfSel, hoverKf);
                }
            }

            this.renderCtrlHoverGhost(ctx, anim, xC2, col2W, listStartY, timelineLen, ctrlDown);
        }

        if (playheadX >= xC2 + 10 && playheadX <= xC2 + col2W - 10)
        {
            ctx.batcher.box(playheadX, this.y + 16, playheadX + 1, this.y + this.h, UITheme.ACCENT_GREEN);
            ctx.batcher.box(playheadX - 3, this.y + 11, playheadX + 4, this.y + 16, UITheme.ACCENT_GREEN);

            String badge = TimelineTimeFormatter.formatTime(playheadTime, ticksMode) + "/" + TimelineTimeFormatter.formatTime(timelineLen, ticksMode);
            int badgeW = CalPlatform.textWidth(badge) + 8;
            int badgeX = Math.max(xC2 + 2, Math.min(xC2 + col2W - badgeW - 2, playheadX));
            int badgeY = this.y + this.h - 14;

            ctx.batcher.box(badgeX, badgeY, badgeX + badgeW, badgeY + 12, UITheme.ACCENT_GREEN);
            ctx.batcher.text(badge, badgeX + 4, badgeY + 2, 0xFF0E140E);
        }

        ctx.batcher.unclip();
    }

    private void renderCtrlHoverGhost(
        UIContext ctx,
        LightAnimation anim,
        int xC2,
        int col2W,
        int listStartY,
        float timelineLen,
        boolean ctrlDown
    )
    {
        if (!ctrlDown || ctx.mouseX < xC2 + 10 || ctx.mouseX > xC2 + col2W - 10 || ctx.mouseY < this.y + 16 || ctx.mouseY >= this.y + this.h)
        {
            return;
        }

        int hoveredTrackIdx = (ctx.mouseY - listStartY + this.timelineScrollY) / ROW_H;

        if (hoveredTrackIdx < 0 || hoveredTrackIdx >= anim.tracks.size())
        {
            return;
        }

        float hoverTime = this.snapTick(((float) (ctx.mouseX - (xC2 + 10)) / (col2W - 20)) * timelineLen, timelineLen);
        LightAnimationTrack tr = anim.tracks.get(hoveredTrackIdx);
        int kfX = xC2 + 10 + (int) ((hoverTime / timelineLen) * (col2W - 20));
        int yCenter = listStartY + hoveredTrackIdx * ROW_H - this.timelineScrollY + (ROW_H - 2) / 2;

        for (LightKeyframe kf : tr.keyframes)
        {
            int exKfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

            if (Math.abs(ctx.mouseX - exKfX) <= 6 && Math.abs(ctx.mouseY - yCenter) <= 6)
            {
                return;
            }
        }

        float alpha = (float) Math.sin(ctx.tick / 2D) * 0.15F + 0.6F;

        drawDiamond(ctx.batcher, kfX, yCenter, ((int) (alpha * 255F) << 24) | 0xFFFFFF);
    }

    private boolean handleTrackColumnClick(int mx, int my, LightAnimation anim)
    {
        int tbY = this.y + 18;
        int btnW = 24;
        int playX = this.x + 6;
        int rewindX = playX + btnW + 3;
        int addX = rewindX + btnW + 3;
        int delX = addX + btnW + 3;

        if (this.hitRect(mx, my, playX, tbY, btnW, 16))
        {
            anim.isPlaying = !anim.isPlaying;
            this.notifyUpdate();
            return true;
        }

        if (this.hitRect(mx, my, rewindX, tbY, btnW, 16))
        {
            anim.isPlaying = false;
            anim.playbackTimeMs = 0L;
            this.notifyUpdate();
            return true;
        }

        if (this.hitRect(mx, my, addX, tbY, btnW, 16))
        {
            LightAnimationTrack tr = this.getSelectedTrackObj();

            if (tr == null && !anim.tracks.isEmpty())
            {
                this.selectedTrack = 0;
                tr = anim.tracks.get(0);
            }

            if (tr != null)
            {
                float timelineLen = this.getTimelineLength();
                float tick = this.snapTick(anim.playbackTimeMs % Math.max(timelineLen, 1F), timelineLen);

                UndoManager.pushState();
                LightKeyframe kf = new LightKeyframe(tick, tr.evaluate((long) tick, 0F));
                tr.keyframes.add(kf);
                this.sortKeyframesOfSelectedTrack();
                this.selectedKeyframes.clear();
                this.selectedKeyframes.add(kf);
                this.selectedKeyframe = tr.keyframes.indexOf(kf);
                this.notifyUpdate();
            }

            return true;
        }

        if (this.hitRect(mx, my, delX, tbY, btnW, 16))
        {
            this.deleteSelectedKeyframes();
            return true;
        }

        int curveX = delX + btnW + 3;

        if (this.hitRect(mx, my, curveX, tbY, btnW, 16))
        {
            this.curveMode = !this.curveMode;
            return true;
        }

        int listStartY = this.y + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int rowY = listStartY + i * ROW_H - this.timelineScrollY;

            if (rowY + ROW_H > this.y + this.h)
            {
                break;
            }

            if (mx >= this.x + 6 && mx < this.x + COL1_W - 6 && my >= rowY && my < rowY + ROW_H - 2)
            {
                this.selectedTrack = i;
                this.selectedKeyframe = -1;
                this.easingOverlay.setVisible(false);
                return true;
            }
        }

        return true;
    }

    private boolean handleGridColumnClick(int mx, int my, LightAnimation anim, int xC2, int col2W)
    {
        float timelineLen = this.getTimelineLength();

        if (my >= this.y && my < this.y + 16)
        {
            float clickTime = ((float) (mx - (xC2 + 10)) / (col2W - 20)) * timelineLen;

            anim.playbackTimeMs = (long) Math.max(0F, Math.min(timelineLen, clickTime));
            this.draggingPlayhead = true;
            this.easingOverlay.setVisible(false);
            this.notifyUpdate();
            return true;
        }

        if (this.curveMode)
        {
            float viewSpan = timelineLen / this.viewZoom;
            float viewStart = this.viewPan * Math.max(0F, timelineLen - viewSpan);
            LightAnimationTrack selTrack = this.getSelectedTrackObj();

            if (selTrack == null && !anim.tracks.isEmpty())
            {
                this.selectedTrack = 0;
                selTrack = anim.tracks.get(0);
            }

            if (this.curveGraph.mouseClicked(mx, my, selTrack, this.selectedKeyframes, xC2, this.y, col2W, this.h, viewStart, viewSpan))
            {
                this.syncPrimarySelection(anim);
                return true;
            }

            return true;
        }

        int listStartY = this.y + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            LightAnimationTrack tr = anim.tracks.get(i);
            int yCenter = listStartY + i * ROW_H - this.timelineScrollY + (ROW_H - 2) / 2;

            for (int k = 0; k < tr.keyframes.size(); k++)
            {
                LightKeyframe kf = tr.keyframes.get(k);
                int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

                if (Math.abs(mx - kfX) <= 6 && Math.abs(my - yCenter) <= 6)
                {
                    this.selectAndBeginKeyframeDrag(mx, i, k, kf);
                    return true;
                }
            }
        }

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int rowY = listStartY + i * ROW_H - this.timelineScrollY;

            if (my >= rowY && my < rowY + ROW_H)
            {
                if (CalPlatform.hasControlDown())
                {
                    this.insertKeyframeAt(mx, anim.tracks.get(i), i, xC2, col2W, timelineLen);
                }
                else
                {
                    this.beginBoxSelect(mx, my, i);
                }

                return true;
            }
        }

        return true;
    }

    private void selectAndBeginKeyframeDrag(int mx, int trackIdx, int kfIdx, LightKeyframe kf)
    {
        if (CalPlatform.hasShiftDown() || CalPlatform.hasControlDown())
        {
            if (this.selectedKeyframes.contains(kf))
            {
                this.selectedKeyframes.remove(kf);
            }
            else
            {
                this.selectedKeyframes.add(kf);
            }
        }
        else if (!this.selectedKeyframes.contains(kf))
        {
            this.selectedKeyframes.clear();
            this.selectedKeyframes.add(kf);
        }

        this.selectedTrack = trackIdx;
        this.selectedKeyframe = kfIdx;
        this.draggingKeyframe = true;
        this.hasPushedUndoForDrag = false;
        this.dragStartX = mx;
        this.dragStartTicks.clear();

        for (LightKeyframe sel : this.selectedKeyframes)
        {
            this.dragStartTicks.put(sel, sel.tick);
        }

        this.easingOverlay.setVisible(false);
        this.notifyUpdate();
    }

    private void insertKeyframeAt(int mx, LightAnimationTrack tr, int trackIdx, int xC2, int col2W, float timelineLen)
    {
        UndoManager.pushState();
        float clickTime = this.snapTick(((float) (mx - (xC2 + 10)) / (col2W - 20)) * timelineLen, timelineLen);
        LightKeyframe newKf = new LightKeyframe(clickTime, 0F);

        if (tr.property.equals("transform") || tr.property.equals("rotation") || tr.property.equals("color"))
        {
            newKf.vecY = 0F;
            newKf.vecZ = 0F;

            if (tr.property.equals("color"))
            {
                newKf.value = 1F;
                newKf.vecY = 1F;
                newKf.vecZ = 1F;
            }
        }

        tr.keyframes.add(newKf);
        this.selectedTrack = trackIdx;
        this.selectedKeyframe = tr.keyframes.size() - 1;
        this.selectedKeyframes.clear();
        this.selectedKeyframes.add(newKf);
        this.sortKeyframesOfSelectedTrack();
        this.notifyUpdate();
    }

    private void beginBoxSelect(int mx, int my, int trackIdx)
    {
        this.selectedTrack = trackIdx;
        this.selectedKeyframe = -1;
        this.isSelecting = true;
        this.selectStartX = mx;
        this.selectStartY = my;
        this.selectEndX = mx;
        this.selectEndY = my;
        this.initialSelection.clear();

        if (CalPlatform.hasShiftDown() || CalPlatform.hasControlDown())
        {
            this.initialSelection.addAll(this.selectedKeyframes);
        }
        else
        {
            this.selectedKeyframes.clear();
        }

        this.easingOverlay.setVisible(false);
        this.notifyUpdate();
    }

    private void updateSelectionBoxDrag(double mx, double my, LightAnimation anim, int xC2, int col2W, float timelineLen)
    {
        this.selectEndX = (int) mx;
        this.selectEndY = (int) my;
        this.selectedKeyframes.clear();
        this.selectedKeyframes.addAll(this.initialSelection);

        int x1 = Math.min(this.selectStartX, this.selectEndX);
        int x2 = Math.max(this.selectStartX, this.selectEndX);
        int y1 = Math.min(this.selectStartY, this.selectEndY);
        int y2 = Math.max(this.selectStartY, this.selectEndY);
        int listStartY = this.y + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int yCenter = listStartY + i * ROW_H - this.timelineScrollY + (ROW_H - 2) / 2;

            for (LightKeyframe kf : anim.tracks.get(i).keyframes)
            {
                int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

                if (kfX >= xC2 && kfX <= xC2 + col2W && yCenter >= this.y + 16 && yCenter < this.y + this.h
                    && kfX >= x1 && kfX <= x2 && yCenter >= y1 && yCenter <= y2)
                {
                    if (CalPlatform.hasControlDown() || CalPlatform.hasShiftDown())
                    {
                        if (this.initialSelection.contains(kf))
                        {
                            this.selectedKeyframes.remove(kf);
                        }
                        else
                        {
                            this.selectedKeyframes.add(kf);
                        }
                    }
                    else
                    {
                        this.selectedKeyframes.add(kf);
                    }
                }
            }
        }

        if (!this.selectedKeyframes.isEmpty())
        {
            LightKeyframe current = this.getSelectedKeyframe();

            if (current == null || !this.selectedKeyframes.contains(current))
            {
                this.syncPrimarySelection(anim);
            }
        }
        else
        {
            this.selectedKeyframe = -1;
        }

        this.notifyUpdate();
    }

    private void updateKeyframeDrag(double mx, int col2W, float timelineLen)
    {
        float deltaTicks = ((float) (mx - this.dragStartX) / (col2W - 20)) * timelineLen;

        if (!this.hasPushedUndoForDrag)
        {
            UndoManager.pushState();
            this.hasPushedUndoForDrag = true;
        }

        for (LightKeyframe kf : this.selectedKeyframes)
        {
            LightAnimationTrack tr = this.findTrackForKeyframe(kf);

            if (tr != null)
            {
                float origTick = this.dragStartTicks.getOrDefault(kf, kf.tick);

                kf.tick = this.snapTick(origTick + deltaTicks, tr.duration);
            }
        }

        LightKeyframe primaryKf = this.getSelectedKeyframe();

        if (primaryKf != null)
        {
            this.inspectorColumn.kfTickPad.setValue(TimelineTimeFormatter.msToVisual(primaryKf.tick, TimelineInspectorColumn.isTicksMode()));
        }

        this.notifyUpdate();
    }

    private float snapTick(float tick, float maxDuration)
    {
        float clamped = Math.max(0F, Math.min(maxDuration, tick));

        return CalPlatform.hasShiftDown() ? clamped : Math.round(clamped / 50F) * 50F;
    }

    private float getTimelineLength()
    {
        LightAnimationTrack selected = this.getSelectedTrackObj();

        return selected != null ? selected.duration : 2000F;
    }

    private LightAnimation getOrCreateAnimation()
    {
        if (this.light.animation == null)
        {
            this.light.animation = new LightAnimation();
        }

        return this.light.animation;
    }

    private LightAnimationTrack getSelectedTrackObj()
    {
        if (this.light.animation == null)
        {
            return null;
        }

        List<LightAnimationTrack> tracks = this.light.animation.tracks;

        if (this.selectedTrack < 0 || this.selectedTrack >= tracks.size())
        {
            return null;
        }

        return tracks.get(this.selectedTrack);
    }

    private LightKeyframe getSelectedKeyframe()
    {
        LightAnimationTrack tr = this.getSelectedTrackObj();

        if (tr == null || this.selectedKeyframe < 0 || this.selectedKeyframe >= tr.keyframes.size())
        {
            return null;
        }

        return tr.keyframes.get(this.selectedKeyframe);
    }

    private void sortKeyframesOfSelectedTrack()
    {
        LightAnimationTrack tr = this.getSelectedTrackObj();

        if (tr == null)
        {
            return;
        }

        LightKeyframe currentSel = this.getSelectedKeyframe();

        tr.keyframes.sort((a, b) -> Float.compare(a.tick, b.tick));

        if (currentSel != null)
        {
            this.selectedKeyframe = tr.keyframes.indexOf(currentSel);
        }
    }

    private LightAnimationTrack findTrackForKeyframe(LightKeyframe kf)
    {
        for (LightAnimationTrack tr : this.getOrCreateAnimation().tracks)
        {
            if (tr.keyframes.contains(kf))
            {
                return tr;
            }
        }

        return null;
    }

    private void sortModifiedTracks()
    {
        LightAnimation anim = this.getOrCreateAnimation();
        LightKeyframe primarySel = this.getSelectedKeyframe();

        for (LightAnimationTrack tr : anim.tracks)
        {
            boolean modified = false;

            for (LightKeyframe kf : tr.keyframes)
            {
                if (this.selectedKeyframes.contains(kf))
                {
                    modified = true;
                    break;
                }
            }

            if (modified)
            {
                tr.keyframes.sort((a, b) -> Float.compare(a.tick, b.tick));
            }
        }

        if (primarySel != null)
        {
            LightAnimationTrack tr = this.getSelectedTrackObj();

            if (tr != null)
            {
                this.selectedKeyframe = tr.keyframes.indexOf(primarySel);
            }
        }
    }

    private void deleteSelectedKeyframes()
    {
        if (this.selectedKeyframes.isEmpty())
        {
            return;
        }

        UndoManager.pushState();

        for (LightAnimationTrack tr : this.getOrCreateAnimation().tracks)
        {
            tr.keyframes.removeAll(this.selectedKeyframes);
        }

        this.selectedKeyframes.clear();
        this.selectedKeyframe = -1;
        this.easingOverlay.setVisible(false);
        this.notifyUpdate();
    }

    private void selectAllKeyframes()
    {
        this.selectedKeyframes.clear();

        for (LightAnimationTrack tr : this.getOrCreateAnimation().tracks)
        {
            this.selectedKeyframes.addAll(tr.keyframes);
        }

        if (!this.selectedKeyframes.isEmpty())
        {
            this.selectedTrack = 0;
            this.selectedKeyframe = 0;
        }

        this.notifyUpdate();
    }

    private void syncPrimarySelection(LightAnimation anim)
    {
        if (this.selectedKeyframes.isEmpty())
        {
            return;
        }

        LightKeyframe first = this.selectedKeyframes.iterator().next();

        for (int tIdx = 0; tIdx < anim.tracks.size(); tIdx++)
        {
            int kIdx = anim.tracks.get(tIdx).keyframes.indexOf(first);

            if (kIdx != -1)
            {
                this.selectedTrack = tIdx;
                this.selectedKeyframe = kIdx;
                break;
            }
        }
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }

    private boolean hitRect(int mx, int my, int x, int y, int w, int h)
    {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void drawKeyframeMarker(Batcher2D batcher, int cx, int cy, int color, boolean selected, boolean hover)
    {
        int outer = selected ? 0xFFFFFFFF : (hover ? UITheme.TEXT_PRIMARY : 0xFF0E1218);
        int inner = selected ? UITheme.TEXT_ACTIVE : color;

        batcher.box(cx - 3, cy - 3, cx + 4, cy + 4, outer);
        batcher.box(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF10141C);
        batcher.box(cx - 1, cy - 1, cx + 2, cy + 2, inner);
    }

    private static void drawDiamond(Batcher2D batcher, int cx, int cy, int color)
    {
        batcher.box(cx - 3, cy, cx + 4, cy + 1, color);
        batcher.box(cx, cy - 3, cx + 1, cy + 4, color);
        batcher.box(cx - 2, cy - 1, cx + 3, cy + 2, color);
        batcher.box(cx - 1, cy - 2, cx + 2, cy + 3, color);
    }
}
