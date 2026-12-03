package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.manager.LightDtoMapper;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightInstanceDto;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.state.EditorSessionState;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles light clipboard and deletion keyboard shortcuts for the root editor panel.
 */
public final class EditorLightShortcuts
{
    private EditorLightShortcuts()
    {
    }

    public static boolean handleLightClipboardKeys(EditorSessionState session, boolean ctrl, int keyCode, boolean searchFocused, Runnable onRebuild)
    {
        if (ctrl && keyCode == CalInputKeys.KEY_C)
        {
            LightInstance selected = LightGizmo.INSTANCE.getSelectedLight();

            if (selected != null)
            {
                session.copiedLight = new LightInstanceDto(selected);
                return true;
            }
        }

        if (ctrl && keyCode == CalInputKeys.KEY_V && session.copiedLight != null)
        {
            UndoManager.pushState();
            int newId = ThreadLocalRandom.current().nextInt(100000, 999999);
            String copiedName = (session.copiedLight.name == null ? "" : session.copiedLight.name) + " (Copy)";
            LightInstance newLight = LightDtoMapper.duplicateIntoManager(
                LightManager.INSTANCE,
                session.copiedLight,
                newId,
                session.copiedLight.x + 1D,
                session.copiedLight.y,
                session.copiedLight.z + 1D,
                copiedName
            );

            LightGizmo.INSTANCE.setSelectedLight(newLight);
            onRebuild.run();
            return true;
        }

        if (keyCode == CalInputKeys.KEY_DELETE && !searchFocused && UITrackpad.activeEditingTrackpad == null)
        {
            LightInstance selected = LightGizmo.INSTANCE.getSelectedLight();

            if (selected != null)
            {
                UndoManager.pushState();

                if (selected.isSpot)
                {
                    LightManager.INSTANCE.removeSpot(selected.id);
                }
                else
                {
                    LightManager.INSTANCE.removePoint(selected.id);
                }

                LightGizmo.INSTANCE.setSelectedLight(null);
                onRebuild.run();
                return true;
            }
        }

        return false;
    }
}
