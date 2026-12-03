package elgatopro300.irlcal.ui.panels;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.animation.TimelineClipboard;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.keys.KeybindRegistry;
import elgatopro300.irlcal.ui.panels.timeline.TimelineCurveGraph;
import elgatopro300.irlcal.ui.panels.timeline.TimelineDragController;
import elgatopro300.irlcal.ui.panels.timeline.TimelineEasingOverlay;
import elgatopro300.irlcal.ui.panels.timeline.TimelineInspectorColumn;
import elgatopro300.irlcal.ui.panels.timeline.TimelineTrackRenderer;

/**
 * Timeline animation editor orchestrator: track list (Col 1), keyframe grid (Col 2),
 * and inspector/easing collaborators (Col 3).
 */
public class AnimationEditorPanel extends UIElement
{
    private final LightInstance light;
    private final Runnable onUpdate;
    private final TimelineDragController dragController = new TimelineDragController();
    private final TimelineEasingOverlay easingOverlay = new TimelineEasingOverlay();
    private final TimelineCurveGraph curveGraph = new TimelineCurveGraph();
    private final TimelineInspectorColumn inspectorColumn;

    private boolean curveMode;
    private float viewZoom = 1F;
    private float viewPan = 0F;
    private int timelineScrollY;

    public AnimationEditorPanel(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;
        this.inspectorColumn = new TimelineInspectorColumn(
            this::getSelectedKeyframe,
            this::getSelectedTrackObj,
            () -> this.dragController.sortKeyframesOfSelectedTrack(this.getOrCreateAnimation()),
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

        int col2W = this.w - TimelineTrackRenderer.COL1_W - TimelineTrackRenderer.COL3_W;
        int xC2 = this.x + TimelineTrackRenderer.COL1_W;
        int xC3 = this.x + this.w - TimelineTrackRenderer.COL3_W;

        TimelineTrackRenderer.renderTrackColumn(
            ctx,
            anim,
            this.x,
            this.y,
            this.h,
            this.dragController.selectedTrack,
            this.timelineScrollY,
            this.curveMode,
            !this.dragController.selectedKeyframes.isEmpty()
        );
        TimelineTrackRenderer.renderGridColumn(
            ctx,
            anim,
            this.curveGraph,
            this.getSelectedTrackObj(),
            this.dragController.selectedKeyframes,
            xC2,
            this.y,
            col2W,
            this.h,
            this.dragController.selectedTrack,
            this.timelineScrollY,
            this.getTimelineLength(),
            this.curveMode,
            this.viewZoom,
            this.viewPan
        );

        this.inspectorColumn.render(
            ctx,
            this.getSelectedKeyframe(),
            this.getSelectedTrackObj(),
            xC3,
            this.y,
            TimelineTrackRenderer.COL3_W,
            this.h
        );

        this.easingOverlay.render(ctx, this.getSelectedKeyframe(), xC3, this.y, TimelineTrackRenderer.COL3_W);

        if (this.dragController.isSelecting)
        {
            TimelineTrackRenderer.renderSelectionBox(
                ctx,
                this.dragController.selectStartX,
                this.dragController.selectStartY,
                this.dragController.selectEndX,
                this.dragController.selectEndY
            );
        }
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        LightAnimation anim = this.getOrCreateAnimation();
        int col2W = this.w - TimelineTrackRenderer.COL1_W - TimelineTrackRenderer.COL3_W;
        int xC2 = this.x + TimelineTrackRenderer.COL1_W;
        int xC3 = this.x + this.w - TimelineTrackRenderer.COL3_W;

        if (this.easingOverlay.isVisible())
        {
            return this.easingOverlay.mouseClicked(mx, my, this.getSelectedKeyframe(), xC3, this.y, TimelineTrackRenderer.COL3_W, this.onUpdate);
        }

        if (mx >= this.x && mx < xC2)
        {
            return this.handleTrackColumnClick(mx, my, anim);
        }

        if (mx >= xC2 && mx < xC3)
        {
            return this.handleGridColumnClick(mx, my, anim, xC2, col2W);
        }

        if (mx >= xC3 && mx < xC3 + TimelineTrackRenderer.COL3_W)
        {
            this.inspectorColumn.mouseClicked(
                mx,
                my,
                btn,
                this.getSelectedKeyframe(),
                this.getSelectedTrackObj(),
                xC3,
                this.y,
                TimelineTrackRenderer.COL3_W,
                this.easingOverlay
            );
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseReleased(int mx, int my, int btn)
    {
        this.curveGraph.mouseReleased();
        this.dragController.endDragAndSelection(this.getOrCreateAnimation(), this::notifyUpdate);

        return this.inspectorColumn.mouseReleased(mx, my, btn, this.getSelectedKeyframe(), this.getSelectedTrackObj());
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        LightAnimation anim = this.getOrCreateAnimation();
        int col2W = this.w - TimelineTrackRenderer.COL1_W - TimelineTrackRenderer.COL3_W;
        int xC2 = this.x + TimelineTrackRenderer.COL1_W;
        float timelineLen = this.getTimelineLength();

        if (this.curveMode && this.curveGraph.isDragging())
        {
            float viewSpan = timelineLen / this.viewZoom;
            float viewStart = this.viewPan * Math.max(0F, timelineLen - viewSpan);

            return this.curveGraph.mouseDragged(mx, my, this.getSelectedTrackObj(), xC2, this.y, col2W, this.h, timelineLen, viewStart, viewSpan, this::notifyUpdate);
        }

        if (this.dragController.draggingPlayhead)
        {
            float localMouseX = (float) (mx - (xC2 + 10));
            float newTime = (localMouseX / (col2W - 20)) * timelineLen;

            anim.playbackTimeMs = (long) Math.max(0F, Math.min(timelineLen, newTime));
            this.notifyUpdate();
            return true;
        }

        if (this.dragController.isSelecting)
        {
            this.dragController.updateSelectionBoxDrag(mx, my, anim, xC2, this.y, col2W, this.h, this.timelineScrollY, timelineLen, this::notifyUpdate);
            return true;
        }

        if (this.dragController.draggingKeyframe)
        {
            this.dragController.updateKeyframeDrag(anim, mx, col2W, timelineLen, this.inspectorColumn, this::notifyUpdate);
            return true;
        }

        return this.inspectorColumn.mouseDragged(mx, my, btn, dx, dy, this.getSelectedKeyframe(), this.getSelectedTrackObj());
    }

    @Override
    public boolean scroll(int mx, int my, double amount)
    {
        int col2W = this.w - TimelineTrackRenderer.COL1_W - TimelineTrackRenderer.COL3_W;

        if (CalPlatform.hasControlDown() && mx >= this.x + TimelineTrackRenderer.COL1_W && mx < this.x + TimelineTrackRenderer.COL1_W + col2W && my >= this.y && my < this.y + this.h)
        {
            this.viewZoom = Math.max(1F, Math.min(8F, this.viewZoom * (amount > 0D ? 1.18F : 0.85F)));
            return true;
        }

        if (CalPlatform.hasShiftDown() && this.viewZoom > 1F && mx >= this.x + TimelineTrackRenderer.COL1_W && mx < this.x + TimelineTrackRenderer.COL1_W + col2W)
        {
            this.viewPan = Math.max(0F, Math.min(1F, this.viewPan - (float) amount * 0.10F));
            return true;
        }

        if (mx >= this.x && mx < this.x + TimelineTrackRenderer.COL1_W + col2W && my >= this.y + 38 && my < this.y + this.h)
        {
            LightAnimation anim = this.getOrCreateAnimation();
            int maxScrollY = Math.max(0, (anim.tracks.size() * TimelineTrackRenderer.ROW_H) - (this.h - 42));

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
            this.dragController.selectAllKeyframes(anim, this::notifyUpdate);
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_C && !this.dragController.selectedKeyframes.isEmpty())
        {
            TimelineClipboard.copy(anim, this.dragController.selectedKeyframes);
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_X && !this.dragController.selectedKeyframes.isEmpty())
        {
            TimelineClipboard.copy(anim, this.dragController.selectedKeyframes);
            this.dragController.deleteSelectedKeyframes(anim, this.easingOverlay, this::notifyUpdate);
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_V && !TimelineClipboard.isEmpty())
        {
            UndoManager.pushState();
            TimelineClipboard.paste(anim, this.dragController.selectedKeyframes);
            this.dragController.syncPrimarySelection(anim);
            this.notifyUpdate();
            return true;
        }

        if (keyCode == CalInputKeys.KEY_DELETE && !this.dragController.selectedKeyframes.isEmpty())
        {
            this.dragController.deleteSelectedKeyframes(anim, this.easingOverlay, this::notifyUpdate);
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

    private boolean handleTrackColumnClick(int mx, int my, LightAnimation anim)
    {
        int tbY = this.y + 18;
        int btnW = 24;
        int playX = this.x + 6;
        int rewindX = playX + btnW + 3;
        int addX = rewindX + btnW + 3;
        int delX = addX + btnW + 3;

        if (TimelineTrackRenderer.hitRect(mx, my, playX, tbY, btnW, 16))
        {
            anim.isPlaying = !anim.isPlaying;
            this.notifyUpdate();
            return true;
        }

        if (TimelineTrackRenderer.hitRect(mx, my, rewindX, tbY, btnW, 16))
        {
            anim.isPlaying = false;
            anim.playbackTimeMs = 0L;
            this.notifyUpdate();
            return true;
        }

        if (TimelineTrackRenderer.hitRect(mx, my, addX, tbY, btnW, 16))
        {
            LightAnimationTrack tr = this.getSelectedTrackObj();

            if (tr == null && !anim.tracks.isEmpty())
            {
                this.dragController.selectedTrack = 0;
                tr = anim.tracks.get(0);
            }

            if (tr != null)
            {
                float timelineLen = this.getTimelineLength();
                float tick = TimelineTrackRenderer.snapTick(anim.playbackTimeMs % Math.max(timelineLen, 1F), timelineLen);

                UndoManager.pushState();
                LightKeyframe kf = new LightKeyframe(tick, tr.evaluate((long) tick, 0F));
                tr.keyframes.add(kf);
                this.dragController.sortKeyframesOfSelectedTrack(anim);
                this.dragController.selectedKeyframes.clear();
                this.dragController.selectedKeyframes.add(kf);
                this.dragController.selectedKeyframe = tr.keyframes.indexOf(kf);
                this.notifyUpdate();
            }

            return true;
        }

        if (TimelineTrackRenderer.hitRect(mx, my, delX, tbY, btnW, 16))
        {
            this.dragController.deleteSelectedKeyframes(anim, this.easingOverlay, this::notifyUpdate);
            return true;
        }

        int curveX = delX + btnW + 3;

        if (TimelineTrackRenderer.hitRect(mx, my, curveX, tbY, btnW, 16))
        {
            this.curveMode = !this.curveMode;
            return true;
        }

        int listStartY = this.y + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int rowY = listStartY + i * TimelineTrackRenderer.ROW_H - this.timelineScrollY;

            if (rowY + TimelineTrackRenderer.ROW_H > this.y + this.h)
            {
                break;
            }

            if (mx >= this.x + 6 && mx < this.x + TimelineTrackRenderer.COL1_W - 6 && my >= rowY && my < rowY + TimelineTrackRenderer.ROW_H - 2)
            {
                this.dragController.selectedTrack = i;
                this.dragController.selectedKeyframe = -1;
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
            this.dragController.draggingPlayhead = true;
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
                this.dragController.selectedTrack = 0;
                selTrack = anim.tracks.get(0);
            }

            if (this.curveGraph.mouseClicked(mx, my, selTrack, this.dragController.selectedKeyframes, xC2, this.y, col2W, this.h, viewStart, viewSpan))
            {
                this.dragController.syncPrimarySelection(anim);
                return true;
            }

            return true;
        }

        int listStartY = this.y + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            LightAnimationTrack tr = anim.tracks.get(i);
            int yCenter = listStartY + i * TimelineTrackRenderer.ROW_H - this.timelineScrollY + (TimelineTrackRenderer.ROW_H - 2) / 2;

            for (int k = 0; k < tr.keyframes.size(); k++)
            {
                LightKeyframe kf = tr.keyframes.get(k);
                int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

                if (Math.abs(mx - kfX) <= 6 && Math.abs(my - yCenter) <= 6)
                {
                    this.dragController.selectAndBeginKeyframeDrag(mx, i, k, kf, this.easingOverlay, this::notifyUpdate);
                    return true;
                }
            }
        }

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int rowY = listStartY + i * TimelineTrackRenderer.ROW_H - this.timelineScrollY;

            if (my >= rowY && my < rowY + TimelineTrackRenderer.ROW_H)
            {
                if (CalPlatform.hasControlDown())
                {
                    this.dragController.insertKeyframeAt(anim, mx, anim.tracks.get(i), i, xC2, col2W, timelineLen, this::notifyUpdate);
                }
                else
                {
                    this.dragController.beginBoxSelect(mx, my, i, this.easingOverlay, this::notifyUpdate);
                }

                return true;
            }
        }

        return true;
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
        return this.dragController.getSelectedTrackObj(this.light.animation);
    }

    private LightKeyframe getSelectedKeyframe()
    {
        return this.dragController.getSelectedKeyframe(this.light.animation);
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }
}
