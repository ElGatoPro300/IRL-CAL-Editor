package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles right-click viewport raycasting and context menu actions (add/delete light).
 */
public class ViewportContextMenu
{
    private static final int POPUP_WIDTH = 120;
    private static final int ITEM_HEIGHT = 18;

    private final Runnable onLightChanged;

    private boolean visible;
    private int popupX;
    private int popupY;
    private Vec3d worldPos;
    private boolean clickingLight;

    public ViewportContextMenu(Runnable onLightChanged)
    {
        this.onLightChanged = onLightChanged;
    }

    public boolean isVisible()
    {
        return this.visible;
    }

    public void render(CLUIContext ctx, int screenW, int screenH)
    {
        if (!this.visible)
        {
            return;
        }

        int popH = ITEM_HEIGHT * (this.clickingLight ? 1 : 2);
        int popX = this.clampX(this.popupX, screenW);
        int popY = this.clampY(this.popupY, popH, screenH);

        ctx.batcher.box(popX + 2, popY + 2, popX + POPUP_WIDTH + 2, popY + popH + 2, 0x66000000);
        ctx.batcher.box(popX, popY, popX + POPUP_WIDTH, popY + popH, CALTheme.SURFACE_BASE);
        ctx.batcher.outline(popX, popY, popX + POPUP_WIDTH, popY + popH, CALTheme.OUTLINE_RAISED, 1);

        if (this.clickingLight)
        {
            boolean hover1 = ctx.mouseX >= popX && ctx.mouseX < popX + POPUP_WIDTH && ctx.mouseY >= popY && ctx.mouseY < popY + popH;

            ctx.batcher.box(popX + 1, popY + 1, popX + POPUP_WIDTH - 1, popY + popH - 1, hover1 ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_BASE);

            if (hover1)
            {
                ctx.batcher.box(popX + 1, popY + 2, popX + 3, popY + popH - 2, CALTheme.ACCENT_RED);
            }

            ctx.batcher.icon(CalLightsIcons.TRASH, popX + 4, popY + 1, hover1 ? CALTheme.ACCENT_RED : CALTheme.TEXT_SECONDARY);
            ctx.batcher.text(CALKeys.DELETE_LIGHT.get(), popX + 22, popY + 5, hover1 ? CALTheme.ACCENT_RED : CALTheme.TEXT_PRIMARY);
        }
        else
        {
            boolean hover1 = ctx.mouseX >= popX && ctx.mouseX < popX + POPUP_WIDTH && ctx.mouseY >= popY && ctx.mouseY < popY + ITEM_HEIGHT;

            ctx.batcher.box(popX + 1, popY + 1, popX + POPUP_WIDTH - 1, popY + ITEM_HEIGHT - 1, hover1 ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_BASE);

            if (hover1)
            {
                ctx.batcher.box(popX + 1, popY + 2, popX + 3, popY + ITEM_HEIGHT - 2, CALTheme.ACCENT_PRIMARY);
            }

            ctx.batcher.icon(CalLightsIcons.POINT_LIGHT, popX + 4, popY + 1, hover1 ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY);
            ctx.batcher.text(CALKeys.ADD_POINT.get(), popX + 22, popY + 5, hover1 ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);

            boolean hover2 = ctx.mouseX >= popX && ctx.mouseX < popX + POPUP_WIDTH && ctx.mouseY >= popY + ITEM_HEIGHT && ctx.mouseY < popY + popH;

            ctx.batcher.box(popX + 1, popY + ITEM_HEIGHT + 1, popX + POPUP_WIDTH - 1, popY + popH - 1, hover2 ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_BASE);

            if (hover2)
            {
                ctx.batcher.box(popX + 1, popY + ITEM_HEIGHT + 2, popX + 3, popY + popH - 2, CALTheme.ACCENT_PRIMARY);
            }

            ctx.batcher.icon(CalLightsIcons.SPOT_LIGHT, popX + 4, popY + ITEM_HEIGHT + 1, hover2 ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY);
            ctx.batcher.text(CALKeys.ADD_SPOT.get(), popX + 22, popY + ITEM_HEIGHT + 5, hover2 ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
        }
    }

    public boolean handlePopupClick(int mx, int my, int screenW, int screenH)
    {
        if (!this.visible)
        {
            return false;
        }

        int popH = ITEM_HEIGHT * (this.clickingLight ? 1 : 2);
        int popX = this.clampX(this.popupX, screenW);
        int popY = this.clampY(this.popupY, popH, screenH);

        if (mx >= popX && mx < popX + POPUP_WIDTH && my >= popY && my < popY + popH)
        {
            int clickedIdx = (my - popY) / ITEM_HEIGHT;

            this.executeAction(clickedIdx);
            this.close();
            return true;
        }

        this.close();
        return false;
    }

    public boolean tryOpenAtViewport(int mx, int my)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            return false;
        }

        Vec3d rayDir = LightGizmo.INSTANCE.getRayDirection(mx, my);
        Camera camera = RenderApi.camera();
        Vec3d rayStart = RenderApi.cameraPosition(camera);
        LightInstance clickedLight = LightGizmo.INSTANCE.checkBillboardClickExternal(rayStart, rayDir);

        if (clickedLight != null)
        {
            LightGizmo.INSTANCE.setSelectedLight(clickedLight);
            this.onLightChanged.run();
            this.clickingLight = true;
            this.worldPos = new Vec3d(clickedLight.x, clickedLight.y, clickedLight.z);
        }
        else
        {
            this.clickingLight = false;
            Vec3d rayEnd = rayStart.add(rayDir.multiply(100D));
            BlockHitResult hit = client.world.raycast(new RaycastContext(
                rayStart,
                rayEnd,
                RaycastContext.ShapeType.OUTLINE,
                RaycastContext.FluidHandling.NONE,
                client.player
            ));

            if (hit != null && hit.getType() == HitResult.Type.BLOCK)
            {
                this.worldPos = hit.getPos().add(Vec3d.of(hit.getSide().getVector()).multiply(0.2D));
            }
            else
            {
                this.worldPos = rayStart.add(rayDir.multiply(8D));
            }
        }

        this.visible = true;
        this.popupX = mx;
        this.popupY = my;
        return true;
    }

    private void executeAction(int clickedIdx)
    {
        if (this.clickingLight)
        {
            if (clickedIdx == 0)
            {
                CALUndoManager.pushState();
                LightInstance selected = LightGizmo.INSTANCE.getSelectedLight();

                if (selected != null)
                {
                    if (selected.isSpot)
                    {
                        LightManager.INSTANCE.removeSpot(selected.id);
                    }
                    else
                    {
                        LightManager.INSTANCE.removePoint(selected.id);
                    }

                    LightGizmo.INSTANCE.setSelectedLight(null);
                    this.onLightChanged.run();
                }
            }

            return;
        }

        if (this.worldPos == null)
        {
            return;
        }

        if (clickedIdx == 0)
        {
            CALUndoManager.pushState();
            int id = ThreadLocalRandom.current().nextInt(100000, 999999);
            LightInstance light = LightManager.INSTANCE.updatePoint(
                id,
                (float) this.worldPos.x,
                (float) this.worldPos.y,
                (float) this.worldPos.z,
                1F,
                1F,
                1F,
                1F,
                6F
            );

            light.persistent = true;
            LightGizmo.INSTANCE.setSelectedLight(light);
            this.onLightChanged.run();
        }
        else if (clickedIdx == 1)
        {
            CALUndoManager.pushState();
            int id = ThreadLocalRandom.current().nextInt(100000, 999999);
            LightInstance light = LightManager.INSTANCE.updateSpot(
                id,
                (float) this.worldPos.x,
                (float) this.worldPos.y,
                (float) this.worldPos.z,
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
            LightGizmo.INSTANCE.setSelectedLight(light);
            this.onLightChanged.run();
        }
    }

    private void close()
    {
        this.visible = false;
        this.clickingLight = false;
    }

    private int clampX(int x, int screenW)
    {
        return x + POPUP_WIDTH > screenW ? screenW - POPUP_WIDTH - 4 : x;
    }

    private int clampY(int y, int popH, int screenH)
    {
        return y + popH > screenH ? screenH - popH - 4 : y;
    }
}
