package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.animation.TimelineTimeFormatter;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalPlatform;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages keyframe selection, marquee box-select, drag-scrubbing, sorting, and CRUD operations
 * for {@link elgatopro300.irlcal.ui.panels.AnimationEditorPanel}.
 */
public class TimelineDragController
{
    public final Set<LightKeyframe> selectedKeyframes = new HashSet<>();
    private final Set<LightKeyframe> initialSelection = new HashSet<>();
    private final Map<LightKeyframe, Float> dragStartTicks = new HashMap<>();

    public int selectedTrack = -1;
    public int selectedKeyframe = -1;
    public boolean draggingKeyframe;
    public boolean draggingPlayhead;
    public boolean isSelecting;
    public int selectStartX;
    public int selectStartY;
    public int selectEndX;
    public int selectEndY;

    private float dragStartX;
    private boolean hasPushedUndoForDrag;

    public LightAnimationTrack getSelectedTrackObj(LightAnimation anim)
    {
        if (anim == null)
        {
            return null;
        }

        List<LightAnimationTrack> tracks = anim.tracks;

        if (this.selectedTrack < 0 || this.selectedTrack >= tracks.size())
        {
            return null;
        }

        return tracks.get(this.selectedTrack);
    }

    public LightKeyframe getSelectedKeyframe(LightAnimation anim)
    {
        LightAnimationTrack tr = this.getSelectedTrackObj(anim);

        if (tr == null || this.selectedKeyframe < 0 || this.selectedKeyframe >= tr.keyframes.size())
        {
            return null;
        }

        return tr.keyframes.get(this.selectedKeyframe);
    }

    public void selectAndBeginKeyframeDrag(int mx, int trackIdx, int kfIdx, LightKeyframe kf, TimelineEasingOverlay easingOverlay, Runnable onUpdate)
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

        easingOverlay.setVisible(false);
        onUpdate.run();
    }

    public void insertKeyframeAt(LightAnimation anim, int mx, LightAnimationTrack tr, int trackIdx, int xC2, int col2W, float timelineLen, Runnable onUpdate)
    {
        UndoManager.pushState();
        float clickTime = TimelineTrackRenderer.snapTick(((float) (mx - (xC2 + 10)) / (col2W - 20)) * timelineLen, timelineLen);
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
        this.sortKeyframesOfSelectedTrack(anim);
        onUpdate.run();
    }

    public void beginBoxSelect(int mx, int my, int trackIdx, TimelineEasingOverlay easingOverlay, Runnable onUpdate)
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

        easingOverlay.setVisible(false);
        onUpdate.run();
    }

    public void updateSelectionBoxDrag(
        double mx,
        double my,
        LightAnimation anim,
        int xC2,
        int panelY,
        int col2W,
        int panelH,
        int timelineScrollY,
        float timelineLen,
        Runnable onUpdate
    )
    {
        this.selectEndX = (int) mx;
        this.selectEndY = (int) my;
        this.selectedKeyframes.clear();
        this.selectedKeyframes.addAll(this.initialSelection);

        int x1 = Math.min(this.selectStartX, this.selectEndX);
        int x2 = Math.max(this.selectStartX, this.selectEndX);
        int y1 = Math.min(this.selectStartY, this.selectEndY);
        int y2 = Math.max(this.selectStartY, this.selectEndY);
        int listStartY = panelY + 38;

        for (int i = 0; i < anim.tracks.size(); i++)
        {
            int yCenter = listStartY + i * TimelineTrackRenderer.ROW_H - timelineScrollY + (TimelineTrackRenderer.ROW_H - 2) / 2;

            for (LightKeyframe kf : anim.tracks.get(i).keyframes)
            {
                int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

                if (kfX >= xC2 && kfX <= xC2 + col2W && yCenter >= panelY + 16 && yCenter < panelY + panelH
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
            LightKeyframe current = this.getSelectedKeyframe(anim);

            if (current == null || !this.selectedKeyframes.contains(current))
            {
                this.syncPrimarySelection(anim);
            }
        }
        else
        {
            this.selectedKeyframe = -1;
        }

        onUpdate.run();
    }

    public void updateKeyframeDrag(
        LightAnimation anim,
        double mx,
        int col2W,
        float timelineLen,
        TimelineInspectorColumn inspectorColumn,
        Runnable onUpdate
    )
    {
        float deltaTicks = ((float) (mx - this.dragStartX) / (col2W - 20)) * timelineLen;

        if (!this.hasPushedUndoForDrag)
        {
            UndoManager.pushState();
            this.hasPushedUndoForDrag = true;
        }

        for (LightKeyframe kf : this.selectedKeyframes)
        {
            LightAnimationTrack tr = this.findTrackForKeyframe(anim, kf);

            if (tr != null)
            {
                float origTick = this.dragStartTicks.getOrDefault(kf, kf.tick);

                kf.tick = TimelineTrackRenderer.snapTick(origTick + deltaTicks, tr.duration);
            }
        }

        LightKeyframe primaryKf = this.getSelectedKeyframe(anim);

        if (primaryKf != null)
        {
            inspectorColumn.kfTickPad.setValue(TimelineTimeFormatter.msToVisual(primaryKf.tick, TimelineInspectorColumn.isTicksMode()));
        }

        onUpdate.run();
    }

    public void endDragAndSelection(LightAnimation anim, Runnable onUpdate)
    {
        if (this.isSelecting)
        {
            this.isSelecting = false;
            onUpdate.run();
        }

        this.draggingKeyframe = false;
        this.draggingPlayhead = false;
        this.sortModifiedTracks(anim);
        this.dragStartTicks.clear();
    }

    public void sortKeyframesOfSelectedTrack(LightAnimation anim)
    {
        LightAnimationTrack tr = this.getSelectedTrackObj(anim);

        if (tr == null)
        {
            return;
        }

        LightKeyframe currentSel = this.getSelectedKeyframe(anim);

        tr.keyframes.sort((a, b) -> Float.compare(a.tick, b.tick));

        if (currentSel != null)
        {
            this.selectedKeyframe = tr.keyframes.indexOf(currentSel);
        }
    }

    public void deleteSelectedKeyframes(LightAnimation anim, TimelineEasingOverlay easingOverlay, Runnable onUpdate)
    {
        if (this.selectedKeyframes.isEmpty())
        {
            return;
        }

        UndoManager.pushState();

        for (LightAnimationTrack tr : anim.tracks)
        {
            tr.keyframes.removeAll(this.selectedKeyframes);
        }

        this.selectedKeyframes.clear();
        this.selectedKeyframe = -1;
        easingOverlay.setVisible(false);
        onUpdate.run();
    }

    public void selectAllKeyframes(LightAnimation anim, Runnable onUpdate)
    {
        this.selectedKeyframes.clear();

        for (LightAnimationTrack tr : anim.tracks)
        {
            this.selectedKeyframes.addAll(tr.keyframes);
        }

        if (!this.selectedKeyframes.isEmpty())
        {
            this.selectedTrack = 0;
            this.selectedKeyframe = 0;
        }

        onUpdate.run();
    }

    public void syncPrimarySelection(LightAnimation anim)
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

    private LightAnimationTrack findTrackForKeyframe(LightAnimation anim, LightKeyframe kf)
    {
        for (LightAnimationTrack tr : anim.tracks)
        {
            if (tr.keyframes.contains(kf))
            {
                return tr;
            }
        }

        return null;
    }

    private void sortModifiedTracks(LightAnimation anim)
    {
        LightKeyframe primarySel = this.getSelectedKeyframe(anim);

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
            LightAnimationTrack tr = this.getSelectedTrackObj(anim);

            if (tr != null)
            {
                this.selectedKeyframe = tr.keyframes.indexOf(primarySel);
            }
        }
    }
}
