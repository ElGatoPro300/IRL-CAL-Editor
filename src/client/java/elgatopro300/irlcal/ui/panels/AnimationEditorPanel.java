package elgatopro300.irlcal.ui.panels;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.animation.TimelineClipboard;
import elgatopro300.irlcal.animation.TimelineTimeFormatter;
import elgatopro300.irlcal.graphics.CLBatcher;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CLUIElement;
import elgatopro300.irlcal.ui.CalSettings;
import elgatopro300.irlcal.ui.elements.CLUITrackpad;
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
public class AnimationEditorPanel extends CLUIElement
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
    private final TimelineInspectorColumn inspectorColumn;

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
    public void render(CLUIContext ctx)
    {
        LightAnimation anim = this.getOrCreateAnimation();

        anim.synchronizeTracks(this.light.isSpot, this.light.getProfile());

        ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + this.h, CALTheme.surfaceBase());
        ctx.batcher.outline(this.x, this.y, this.x + this.w, this.y + this.h, CALTheme.OUTLINE_SUBTLE, 1);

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

            ctx.batcher.box(x1, y1, x2, y2, CALTheme.withAlpha(CALTheme.ACCENT_PRIMARY, 0.22F));
            ctx.batcher.outline(x1, y1, x2, y2, CALTheme.ACCENT_PRIMARY, 1);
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

        if (mx >= this.x && mx < this.x + COL1_W + col2W && my >= this.y + 56 && my < this.y + this.h)
        {
            LightAnimation anim = this.getOrCreateAnimation();
            int maxScrollY = Math.max(0, (anim.tracks.size() * ROW_H) - (this.h - 58));

            this.timelineScrollY = Math.max(0, Math.min(maxScrollY, this.timelineScrollY - (int) (amount * 18D)));
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (CLUITrackpad.activeEditingTrackpad != null && CLUITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, scanCode, modifiers))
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

        if (keyCode == CalSettings.INSTANCE.keyPlayPause)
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
            CALUndoManager.pushState();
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
        if (CLUITrackpad.activeEditingTrackpad != null && CLUITrackpad.activeEditingTrackpad.handleCharTyped(chr, modifiers))
        {
            return true;
        }

        LightKeyframe kf = this.getSelectedKeyframe();
        LightAnimationTrack tr = this.getSelectedTrackObj();

        return kf != null && tr != null && tr.property.equals("color") && this.inspectorColumn.kfColorPicker.charTyped(chr, modifiers);
    }

    private void renderTrackColumn(CLUIContext ctx, LightAnimation anim)
    {
        ctx.batcher.box(this.x, this.y, this.x + COL1_W, this.y + this.h, CALTheme.SURFACE_DARK);
        ctx.batcher.outline(this.x, this.y, this.x + COL1_W, this.y + this.h, CALTheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.icon(CalLightsIcons.FILM, this.x + 8, this.y + 3, CALTheme.ACCENT_PRIMARY);
        ctx.batcher.text(CALKeys.ANIMATIONS.get(), this.x + 26, this.y + 6, CALTheme.TEXT_PRIMARY);

        boolean hoverPlay = ctx.mouseX >= this.x + 8 && ctx.mouseX < this.x + COL1_W - 8 && ctx.mouseY >= this.y + 18 && ctx.mouseY < this.y + 34;

        CALTheme.drawSurfaceButton(
            ctx,
            this.x + 8,
            this.y + 18,
            COL1_W - 16,
            16,
            anim.isPlaying ? CALTheme.ACCENT_RED : CALTheme.ACCENT_PRIMARY,
            anim.isPlaying,
            hoverPlay
        );
        ctx.batcher.icon(anim.isPlaying ? CalLightsIcons.PAUSE : CalLightsIcons.PLAY, this.x + 12, this.y + 18, CALTheme.TEXT_ACTIVE);
        ctx.batcher.text(anim.isPlaying ? CALKeys.PAUSE.get() : CALKeys.PLAY.get(), this.x + 32, this.y + 22, CALTheme.TEXT_ACTIVE);

        List<LightAnimationTrack> tracks = anim.tracks;
        int listStartY = this.y + 38;

        ctx.batcher.clip(this.x + 6, this.y + 38, COL1_W - 12, this.h - 40);

        for (int i = 0; i < tracks.size(); i++)
        {
            LightAnimationTrack tr = tracks.get(i);
            int rowY = listStartY + i * ROW_H - this.timelineScrollY;
            boolean isSel = i == this.selectedTrack;
            boolean hoverRow = ctx.mouseX >= this.x + 6 && ctx.mouseX < this.x + COL1_W - 6
                && ctx.mouseY >= rowY && ctx.mouseY < rowY + ROW_H - 2
                && ctx.mouseY >= this.y + 38 && ctx.mouseY < this.y + this.h;
            int rowBg = isSel ? CALTheme.surfaceLight() : (hoverRow ? CALTheme.surfaceRaised() : CALTheme.surfaceRecessed());
            CLIcon tIcon = TimelineTrackCatalog.getTrackIcon(tr.property);
            int tColor = TimelineTrackCatalog.getTrackColor(tr.property);

            ctx.batcher.box(this.x + 6, rowY, this.x + COL1_W - 6, rowY + ROW_H - 2, rowBg);
            ctx.batcher.gradientH(
                this.x + 6,
                rowY,
                this.x + COL1_W - 6,
                rowY + ROW_H - 2,
                CALTheme.withAlpha(tColor, isSel ? 0.24F : 0.10F),
                CALTheme.withAlpha(tColor, 0.02F)
            );
            ctx.batcher.outline(this.x + 6, rowY, this.x + COL1_W - 6, rowY + ROW_H - 2, isSel ? CALTheme.outlineRaised() : CALTheme.outlineControl(), 1);

            if (isSel)
            {
                ctx.batcher.box(this.x + 6, rowY + 1, this.x + 8, rowY + ROW_H - 3, tColor);
            }

            ctx.batcher.icon(tIcon, this.x + 11, rowY - 1, tColor);
            ctx.batcher.text(TimelineTrackCatalog.getPropertyLabel(tr.property), this.x + 29, rowY + 3, isSel ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
        }

        ctx.batcher.unclip();
    }

    private void renderGridColumn(CLUIContext ctx, LightAnimation anim, int xC2, int col2W)
    {
        ctx.batcher.box(xC2, this.y, xC2 + col2W, this.y + this.h, CALTheme.surfaceRecessed());
        ctx.batcher.outline(xC2, this.y, xC2 + col2W, this.y + this.h, CALTheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.box(xC2, this.y, xC2 + col2W, this.y + 16, CALTheme.surfaceDarkest());
        CALTheme.drawDividerH(ctx, xC2, this.y + 16, col2W);

        float timelineLen = this.getTimelineLength();
        boolean ticksMode = TimelineInspectorColumn.isTicksMode();

        for (int t = 0; t < 5; t++)
        {
            float tVal = (timelineLen / 4F) * t;
            int tickX = xC2 + 10 + (int) ((tVal / timelineLen) * (col2W - 20));

            ctx.batcher.box(tickX, this.y + 10, tickX + 1, this.y + 16, CALTheme.outlineRaised());
            ctx.batcher.text(TimelineTimeFormatter.formatTime(tVal, ticksMode), tickX - 10, this.y + 3, CALTheme.TEXT_SECONDARY);

            if (t > 0 && t < 4)
            {
                ctx.batcher.box(tickX, this.y + 16, tickX + 1, this.y + this.h, CALTheme.OUTLINE_SUBTLE);
            }
        }

        ctx.batcher.clip(xC2, this.y + 16, col2W, this.h - 18);

        int listStartY = this.y + 38;
        boolean ctrlDown = CalPlatform.hasControlDown();

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            LightAnimationTrack tr = anim.tracks.get(i);
            int rowY = listStartY + i * ROW_H - this.timelineScrollY;
            int yCenter = rowY + (ROW_H - 2) / 2;
            int trackCol = TimelineTrackCatalog.getTrackColor(tr.property);

            if (i == this.selectedTrack)
            {
                ctx.batcher.box(xC2 + 2, rowY, xC2 + col2W - 2, rowY + ROW_H - 2, CALTheme.withAlpha(trackCol, 0.14F));
            }

            ctx.batcher.box(xC2 + 6, yCenter, xC2 + col2W - 6, yCenter + 1, CALTheme.withAlpha(trackCol, 0.45F));

            for (LightKeyframe kf : tr.keyframes)
            {
                if (kf.tick > timelineLen)
                {
                    continue;
                }

                int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));
                boolean isKfSel = this.selectedKeyframes.contains(kf);
                boolean hoverKf = ctx.mouseX >= kfX - 4 && ctx.mouseX <= kfX + 4
                    && ctx.mouseY >= yCenter - 4 && ctx.mouseY <= yCenter + 4
                    && ctx.mouseY >= this.y + 16 && ctx.mouseY < this.y + this.h;
                int kfCol = isKfSel ? CALTheme.TEXT_ACTIVE : (hoverKf ? (ctrlDown ? CALTheme.ACCENT_RED : CALTheme.primaryColor()) : trackCol);

                drawDiamond(ctx.batcher, kfX, yCenter, kfCol);
            }
        }

        this.renderCtrlHoverGhost(ctx, anim, xC2, col2W, listStartY, timelineLen, ctrlDown);

        float playheadTime = anim.playbackTimeMs % Math.max(timelineLen, 1F);
        int playheadX = xC2 + 10 + (int) ((playheadTime / timelineLen) * (col2W - 20));

        if (playheadX >= xC2 + 10 && playheadX <= xC2 + col2W - 10)
        {
            ctx.batcher.box(playheadX, this.y + 16, playheadX + 1, this.y + this.h, CALTheme.ACCENT_GREEN);
            ctx.batcher.box(playheadX - 3, this.y + 11, playheadX + 4, this.y + 16, CALTheme.ACCENT_GREEN);

            String badge = TimelineTimeFormatter.formatTime(playheadTime, ticksMode) + "/" + TimelineTimeFormatter.formatTime(timelineLen, ticksMode);
            int badgeW = CalPlatform.textWidth(badge) + 8;
            int badgeX = Math.max(xC2 + 2, Math.min(xC2 + col2W - badgeW - 2, playheadX));
            int badgeY = this.y + this.h - 14;

            ctx.batcher.box(badgeX, badgeY, badgeX + badgeW, badgeY + 12, CALTheme.ACCENT_GREEN);
            ctx.batcher.text(badge, badgeX + 4, badgeY + 2, 0xFF0E140E);
        }

        ctx.batcher.unclip();
    }

    private void renderCtrlHoverGhost(
        CLUIContext ctx,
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
        if (mx >= this.x + 8 && mx < this.x + COL1_W - 8 && my >= this.y + 18 && my < this.y + 34)
        {
            anim.isPlaying = !anim.isPlaying;
            this.notifyUpdate();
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
        CALUndoManager.pushState();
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
            CALUndoManager.pushState();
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

        CALUndoManager.pushState();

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

    private static void drawDiamond(CLBatcher batcher, int cx, int cy, int color)
    {
        batcher.box(cx - 3, cy, cx + 4, cy + 1, color);
        batcher.box(cx, cy - 3, cx + 1, cy + 4, color);
        batcher.box(cx - 2, cy - 1, cx + 3, cy + 2, color);
        batcher.box(cx - 1, cy - 2, cx + 2, cy + 3, color);
    }
}
