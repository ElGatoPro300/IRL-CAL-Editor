package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.graphics.CLIcon;
import elgatopro300.cal_lights.graphics.CLTexture;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.manager.LightInstance;
import elgatopro300.cal_lights.manager.LightManager;
import elgatopro300.cal_lights.ui.CALEditorScreen;
import elgatopro300.cal_lights.ui.CalSettings;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;

import java.util.Collection;

/**
 * Adapter-layer 3D overlay renderer for light billboards, range/cone indicators, and gizmo handles.
 */
public class LightGizmoRenderer
{
    private final GizmoMeshPrimitives primitives = new GizmoMeshPrimitives();

    public void renderOverlay(LightGizmoState state)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || !state.captured)
        {
            return;
        }

        if (!(client.currentScreen instanceof CALEditorScreen))
        {
            return;
        }

        if (CalSettings.INSTANCE.gizmoMode >= 0 && CalSettings.INSTANCE.gizmoMode < LightGizmo.Mode.values().length)
        {
            state.mode = LightGizmo.Mode.values()[CalSettings.INSTANCE.gizmoMode];
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPos = camera.getPos();

        Matrix4f prevProjection = RenderSystem.getProjectionMatrix();
        VertexSorter prevSorter = RenderSystem.getVertexSorting();

        RenderSystem.setProjectionMatrix(state.lastProjectionMatrix, VertexSorter.BY_DISTANCE);

        Matrix4fStack mvStack = RenderSystem.getModelViewStack();

        mvStack.pushMatrix();
        mvStack.set(state.capturedModelView);
        RenderSystem.applyModelViewMatrix();

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        MatrixStack stack = new MatrixStack();

        this.drawBillboards(state, stack, camPos, camera.getRotation(), LightManager.INSTANCE.getPointLights(), false);
        this.drawBillboards(state, stack, camPos, camera.getRotation(), LightManager.INSTANCE.getSpotLights(), true);

        if (state.selectedLight != null)
        {
            this.drawLightIndicators(stack, camPos, state.selectedLight);
            this.drawGizmo3D(state, stack, camPos, state.selectedLight);
        }

        RenderSystem.enableDepthTest();

        mvStack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(prevProjection, prevSorter);
    }

    private void drawBillboards(
        LightGizmoState state,
        MatrixStack stack,
        Vec3d camPos,
        Quaternionf camRot,
        Collection<LightInstance> lights,
        boolean isSpot
    )
    {
        CLIcon icon = isSpot ? CalLightsIcons.SPOT_LIGHT : CalLightsIcons.POINT_LIGHT;

        if (icon == null)
        {
            return;
        }

        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        for (LightInstance light : lights)
        {
            if (!state.renderLightIcons && light != state.selectedLight)
            {
                continue;
            }

            stack.push();
            stack.translate(light.x - camPos.x, light.y - camPos.y, light.z - camPos.z);
            stack.multiply(camRot);

            double dist = camPos.distanceTo(new Vec3d(light.x, light.y, light.z));
            float size = (float) ((light == state.selectedLight ? 0.4F : 0.3F) * Math.max(1D, dist * 0.15D));

            if (icon.staticTexture != null && icon.tintTexture != null)
            {
                int tintColor = light == state.selectedLight
                    ? 0xFFFFAA00
                    : (0xFF000000 | ((int) (light.r * 255) << 16) | ((int) (light.g * 255) << 8) | (int) (light.b * 255));

                icon.tintTexture.bind();
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                this.drawBillboardQuad(stack, size, icon.tintTexture, icon.x, icon.y, icon.w, icon.h, tintColor);

                icon.staticTexture.bind();
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                this.drawBillboardQuad(stack, size, icon.staticTexture, icon.x, icon.y, icon.w, icon.h, 0xFFFFFFFF);
            }
            else if (icon.texture != null)
            {
                icon.texture.bind();
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                int color = light == state.selectedLight ? 0xFFFFAA00 : 0xFFFFFFFF;
                this.drawBillboardQuad(stack, size, icon.texture, icon.x, icon.y, icon.w, icon.h, color);
            }

            stack.pop();
        }

        RenderSystem.enableCull();
    }

    private void drawBillboardQuad(
        MatrixStack stack,
        float size,
        CLTexture texture,
        int texX,
        int texY,
        int texW,
        int texH,
        int color
    )
    {
        Matrix4f matrix = stack.peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        float u1 = texX / (float) texture.width;
        float v1 = texY / (float) texture.height;
        float u2 = (texX + texW) / (float) texture.width;
        float v2 = (texY + texH) / (float) texture.height;

        builder.vertex(matrix, -size, -size, 0F).texture(u1, v2).color(color);
        builder.vertex(matrix, size, -size, 0F).texture(u2, v2).color(color);
        builder.vertex(matrix, size, size, 0F).texture(u2, v1).color(color);
        builder.vertex(matrix, -size, size, 0F).texture(u1, v1).color(color);

        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    private void drawLightIndicators(MatrixStack stack, Vec3d camPos, LightInstance light)
    {
        stack.push();
        stack.translate(light.x - camPos.x, light.y - camPos.y, light.z - camPos.z);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        float r = light.r;
        float g = light.g;
        float b = light.b;

        if (Math.max(r, Math.max(g, b)) < 0.2F)
        {
            r = 1F;
            g = 0.66F;
            b = 0F;
        }

        if (light.isSpot)
        {
            this.drawSpotIndicator(builder, stack, light, r, g, b, 0.65F);
        }
        else
        {
            this.drawPointIndicator(builder, stack, light.radius, r, g, b, 0.65F);
        }

        BufferRenderer.drawWithGlobalProgram(builder.end());
        RenderSystem.enableCull();
        stack.pop();
    }

    private void drawPointIndicator(
        BufferBuilder builder,
        MatrixStack stack,
        float radius,
        float r,
        float g,
        float b,
        float a
    )
    {
        int segments = 64;
        Matrix4f matrix = stack.peek().getPositionMatrix();

        for (int plane = 0; plane < 3; plane++)
        {
            for (int i = 0; i < segments; i++)
            {
                float angle1 = (float) (2D * Math.PI * i / segments);
                float angle2 = (float) (2D * Math.PI * (i + 1) / segments);
                float c1 = radius * (float) Math.cos(angle1);
                float s1 = radius * (float) Math.sin(angle1);
                float c2 = radius * (float) Math.cos(angle2);
                float s2 = radius * (float) Math.sin(angle2);

                if (plane == 0)
                {
                    builder.vertex(matrix, c1, 0F, s1).color(r, g, b, a);
                    builder.vertex(matrix, c2, 0F, s2).color(r, g, b, a);
                }
                else if (plane == 1)
                {
                    builder.vertex(matrix, c1, s1, 0F).color(r, g, b, a);
                    builder.vertex(matrix, c2, s2, 0F).color(r, g, b, a);
                }
                else
                {
                    builder.vertex(matrix, 0F, c1, s1).color(r, g, b, a);
                    builder.vertex(matrix, 0F, c2, s2).color(r, g, b, a);
                }
            }
        }
    }

    private void drawSpotIndicator(
        BufferBuilder builder,
        MatrixStack stack,
        LightInstance light,
        float r,
        float g,
        float b,
        float a
    )
    {
        float dx = light.dx;
        float dy = light.dy;
        float dz = light.dz;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (len < 0.0001F)
        {
            dx = 0F;
            dy = -1F;
            dz = 0F;
            len = 1F;
        }

        float ndx = dx / len;
        float ndy = dy / len;
        float ndz = dz / len;
        float wx = Math.abs(ndx) > 0.9F ? 0F : 1F;
        float wy = Math.abs(ndx) > 0.9F ? 1F : 0F;
        float ux = ndy * 0F - ndz * wy;
        float uy = ndz * wx - ndx * 0F;
        float uz = ndx * wy - ndy * wx;
        float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);

        if (uLen > 0.0001F)
        {
            ux /= uLen;
            uy /= uLen;
            uz /= uLen;
        }

        float vx = ndy * uz - ndz * uy;
        float vy = ndz * ux - ndx * uz;
        float vz = ndx * uy - ndy * ux;

        float dist = light.distance;
        float outerRad = (float) (dist * Math.tan(Math.toRadians(light.getOuterAngleDeg() * 0.5F)));
        float innerRad = (float) (dist * Math.tan(Math.toRadians(light.getInnerAngleDeg() * 0.5F)));
        float cx = ndx * dist;
        float cy = ndy * dist;
        float cz = ndz * dist;
        Matrix4f matrix = stack.peek().getPositionMatrix();

        this.drawSpotConeRing(builder, matrix, cx, cy, cz, ux, uy, uz, vx, vy, vz, outerRad, r, g, b, a);

        if (light.soft > 0.1F)
        {
            this.drawSpotConeRing(builder, matrix, cx, cy, cz, ux, uy, uz, vx, vy, vz, innerRad, r, g, b, a * 0.4F);
        }

        float[] angles = { 0F, (float) (Math.PI / 2D), (float) Math.PI, (float) (3D * Math.PI / 2D) };

        for (float angle : angles)
        {
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            float px = cx + outerRad * (cos * ux + sin * vx);
            float py = cy + outerRad * (cos * uy + sin * vy);
            float pz = cz + outerRad * (cos * uz + sin * vz);

            builder.vertex(matrix, 0F, 0F, 0F).color(r, g, b, a);
            builder.vertex(matrix, px, py, pz).color(r, g, b, a);
        }
    }

    private void drawSpotConeRing(
        BufferBuilder builder,
        Matrix4f matrix,
        float cx,
        float cy,
        float cz,
        float ux,
        float uy,
        float uz,
        float vx,
        float vy,
        float vz,
        float rad,
        float r,
        float g,
        float b,
        float a
    )
    {
        int segments = 64;

        for (int i = 0; i < segments; i++)
        {
            float angle1 = (float) (2D * Math.PI * i / segments);
            float angle2 = (float) (2D * Math.PI * (i + 1) / segments);
            float cos1 = (float) Math.cos(angle1);
            float sin1 = (float) Math.sin(angle1);
            float cos2 = (float) Math.cos(angle2);
            float sin2 = (float) Math.sin(angle2);

            float p1x = cx + rad * (cos1 * ux + sin1 * vx);
            float p1y = cy + rad * (cos1 * uy + sin1 * vy);
            float p1z = cz + rad * (cos1 * uz + sin1 * vz);
            float p2x = cx + rad * (cos2 * ux + sin2 * vx);
            float p2y = cy + rad * (cos2 * uy + sin2 * vy);
            float p2z = cz + rad * (cos2 * uz + sin2 * vz);

            builder.vertex(matrix, p1x, p1y, p1z).color(r, g, b, a);
            builder.vertex(matrix, p2x, p2y, p2z).color(r, g, b, a);
        }
    }

    private void drawGizmo3D(LightGizmoState state, MatrixStack stack, Vec3d camPos, LightInstance light)
    {
        stack.push();
        stack.translate(light.x - camPos.x, light.y - camPos.y, light.z - camPos.z);

        double dist = camPos.distanceTo(new Vec3d(light.x, light.y, light.z));
        float distanceFactor = (float) (dist * 0.12D);
        float scale = 1.4F * Math.max(0.5F, distanceFactor) * (CalSettings.INSTANCE.gizmoSize / 10F);

        this.updateFlipSigns(state, camPos, light);

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        if (state.mode == LightGizmo.Mode.ROTATE)
        {
            this.drawRotate(state, builder, stack, scale);
        }
        else if (state.mode == LightGizmo.Mode.COMBINED)
        {
            this.drawCombined(state, builder, stack, scale);
        }
        else if (state.mode == LightGizmo.Mode.TOP)
        {
            this.drawTop(state, builder, stack, scale);
        }
        else
        {
            this.drawTranslate(state, builder, stack, scale);
        }

        this.drawActiveGuide(state, builder, stack, scale);
        this.drawDragProgress(state, builder, stack, scale);

        try
        {
            BufferRenderer.drawWithGlobalProgram(builder.end());
        }
        catch (IllegalStateException ignored)
        {
        }

        RenderSystem.enableCull();
        stack.pop();
    }

    private void updateFlipSigns(LightGizmoState state, Vec3d camPos, LightInstance light)
    {
        if (state.dragging)
        {
            return;
        }

        double dx = camPos.x - light.x;
        double dy = camPos.y - light.y;
        double dz = camPos.z - light.z;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);

        state.lastSx = dx >= 0D ? 1F : -1F;
        state.lastSy = dy >= 0D ? 1F : -1F;
        state.lastSz = dz >= 0D ? 1F : -1F;

        if (len > 1.0E-6D)
        {
            state.lastCamDir.set((float) (dx / len), (float) (dy / len), (float) (dz / len));
        }
    }

    private void drawTranslate(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        float moveScale = scale * GizmoConstants.COMBINED_MOVE_SCALE;
        float axisSize = 0.22F * GizmoConstants.COMBINED_ROTATE_SCALE * scale * 0.50F;
        float axisOffset = 0.0075F * moveScale;
        float planeInner = 0.08F * moveScale;
        float planeOuter = 0.18F * moveScale;
        float offset = 0.001F * moveScale;

        this.drawMoveBars(state, builder, stack, axisSize, axisOffset);
        this.drawMovePlanes(state, builder, stack, planeInner, planeOuter, offset);
        this.drawScreenCube(state, builder, stack, axisOffset);
    }

    private void drawMoveBars(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float axisSize, float axisOffset)
    {
        float[] xCol = state.pickColor(GizmoConstants.STENCIL_X, GizmoConstants.COLOR_X_IDLE, GizmoConstants.COLOR_X_HOVER);
        float[] yCol = state.pickColor(GizmoConstants.STENCIL_Y, GizmoConstants.COLOR_Y_IDLE, GizmoConstants.COLOR_Y_HOVER);
        float[] zCol = state.pickColor(GizmoConstants.STENCIL_Z, GizmoConstants.COLOR_Z_IDLE, GizmoConstants.COLOR_Z_HOVER);

        float tipLength = Math.abs(axisSize) * 0.35F;
        float tipRadius = axisOffset * 2.4F;
        int coneSegments = 10;

        if (state.showHandle(GizmoConstants.STENCIL_X))
        {
            this.primitives.fillBox(builder, stack, 0F, -axisOffset, -axisOffset, axisSize * state.lastSx, axisOffset, axisOffset, xCol[0], xCol[1], xCol[2], 1F);
            this.primitives.cone(builder, stack, (axisSize + tipLength) * state.lastSx, 0F, 0F, axisSize * state.lastSx, 0F, 0F, tipRadius, coneSegments, xCol[0], xCol[1], xCol[2], 1F);
        }

        if (state.showHandle(GizmoConstants.STENCIL_Y))
        {
            this.primitives.fillBox(builder, stack, -axisOffset, 0F, -axisOffset, axisOffset, axisSize * state.lastSy, axisOffset, yCol[0], yCol[1], yCol[2], 1F);
            this.primitives.cone(builder, stack, 0F, (axisSize + tipLength) * state.lastSy, 0F, 0F, axisSize * state.lastSy, 0F, tipRadius, coneSegments, yCol[0], yCol[1], yCol[2], 1F);
        }

        if (state.showHandle(GizmoConstants.STENCIL_Z))
        {
            this.primitives.fillBox(builder, stack, -axisOffset, -axisOffset, 0F, axisOffset, axisOffset, axisSize * state.lastSz, zCol[0], zCol[1], zCol[2], 1F);
            this.primitives.cone(builder, stack, 0F, 0F, (axisSize + tipLength) * state.lastSz, 0F, 0F, axisSize * state.lastSz, tipRadius, coneSegments, zCol[0], zCol[1], zCol[2], 1F);
        }
    }

    private void drawMovePlanes(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float planeInner, float planeOuter, float offset)
    {
        float xzAlpha = state.pickPlaneAlpha(GizmoConstants.STENCIL_XZ);
        float xyAlpha = state.pickPlaneAlpha(GizmoConstants.STENCIL_XY);
        float zyAlpha = state.pickPlaneAlpha(GizmoConstants.STENCIL_ZY);

        float[] xzCol = state.pickColor(GizmoConstants.STENCIL_XZ, GizmoConstants.COLOR_XZ_IDLE, GizmoConstants.COLOR_XZ_HOVER);
        float[] xyCol = state.pickColor(GizmoConstants.STENCIL_XY, GizmoConstants.COLOR_XY_IDLE, GizmoConstants.COLOR_XY_HOVER);
        float[] zyCol = state.pickColor(GizmoConstants.STENCIL_ZY, GizmoConstants.COLOR_ZY_IDLE, GizmoConstants.COLOR_ZY_HOVER);

        if (state.showHandle(GizmoConstants.STENCIL_XZ))
        {
            this.primitives.fillBox(builder, stack, planeInner * state.lastSx, -offset, planeInner * state.lastSz, planeOuter * state.lastSx, offset, planeOuter * state.lastSz, xzCol[0], xzCol[1], xzCol[2], xzAlpha);
        }

        if (state.showHandle(GizmoConstants.STENCIL_XY))
        {
            this.primitives.fillBox(builder, stack, planeInner * state.lastSx, planeInner * state.lastSy, -offset, planeOuter * state.lastSx, planeOuter * state.lastSy, offset, xyCol[0], xyCol[1], xyCol[2], xyAlpha);
        }

        if (state.showHandle(GizmoConstants.STENCIL_ZY))
        {
            this.primitives.fillBox(builder, stack, -offset, planeInner * state.lastSy, planeInner * state.lastSz, offset, planeOuter * state.lastSy, planeOuter * state.lastSz, zyCol[0], zyCol[1], zyCol[2], zyAlpha);
        }
    }

    private void drawScreenCube(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float axisOffset)
    {
        if (!state.showHandle(GizmoConstants.STENCIL_FREE))
        {
            return;
        }

        float[] color = state.pickColor(GizmoConstants.STENCIL_FREE, GizmoConstants.COLOR_FREE_IDLE, GizmoConstants.COLOR_FREE_IDLE);

        this.primitives.fillBox(builder, stack, -axisOffset, -axisOffset, -axisOffset, axisOffset, axisOffset, axisOffset, color[0], color[1], color[2], 1F);
    }

    private void drawTop(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        float radius = 0.22F * scale;
        float topRadius = radius * 1.85F * 0.5F;
        float sa = state.activeHandle == GizmoConstants.STENCIL_TRACKBALL ? 0.32F : 0.16F;

        this.primitives.sphere(builder, stack, topRadius, 16, 24, 0.92F, 0.92F, 0.92F, sa);
    }

    private void drawRotate(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        float rotateRadius = 0.22F * scale * GizmoConstants.COMBINED_ROTATE_SCALE;
        float ringThickness = 0.010F * scale;

        this.drawTrackball(state, builder, stack, rotateRadius * 1.85F * 0.5F);
        this.drawRings(state, builder, stack, rotateRadius, ringThickness);
        this.drawViewRing(state, builder, stack, rotateRadius * GizmoConstants.VIEW_RING_SCALE, ringThickness);
    }

    private void drawRings(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float radius, float ringThickness)
    {
        int idX = GizmoConstants.STENCIL_ROTATE_X;
        int idY = GizmoConstants.STENCIL_ROTATE_Y;
        int idZ = GizmoConstants.STENCIL_ROTATE_Z;

        float[] xCol = state.pickColor(idX, GizmoConstants.COLOR_X_IDLE, GizmoConstants.COLOR_X_HOVER);
        float[] yCol = state.pickColor(idY, GizmoConstants.COLOR_Y_IDLE, GizmoConstants.COLOR_Y_HOVER);
        float[] zCol = state.pickColor(idZ, GizmoConstants.COLOR_Z_IDLE, GizmoConstants.COLOR_Z_HOVER);

        if (state.showHandle(idZ))
        {
            this.primitives.arc3D(builder, stack, LightGizmo.Axis.Z, radius, ringThickness, zCol[0], zCol[1], zCol[2], 0F, 360F);
        }

        if (state.showHandle(idX))
        {
            this.primitives.arc3D(builder, stack, LightGizmo.Axis.X, radius, ringThickness, xCol[0], xCol[1], xCol[2], 0F, 360F);
        }

        if (state.showHandle(idY))
        {
            this.primitives.arc3D(builder, stack, LightGizmo.Axis.Y, radius, ringThickness, yCol[0], yCol[1], yCol[2], 0F, 360F);
        }

        if (state.arcActive && !state.arcView && (state.activeHandle == idX || state.activeHandle == idY || state.activeHandle == idZ))
        {
            this.drawRotationSweepArc(state, builder, stack, state.arcAxis, radius * 0.85F, ringThickness * 1.5F, false);
        }
    }

    private void drawTrackball(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float radius)
    {
        if (!state.showHandle(GizmoConstants.STENCIL_TRACKBALL))
        {
            return;
        }

        float alpha = state.activeHandle == GizmoConstants.STENCIL_TRACKBALL ? 0.28F : 0.14F;

        this.primitives.sphere(builder, stack, radius, 16, 24, 0.92F, 0.92F, 0.92F, alpha);
    }

    private void drawViewRing(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float radius, float ringThickness)
    {
        if (!state.showHandle(GizmoConstants.STENCIL_VIEW))
        {
            return;
        }

        float[] color = state.pickColor(GizmoConstants.STENCIL_VIEW, GizmoConstants.COLOR_VIEW_IDLE, GizmoConstants.COLOR_VIEW_HOVER);

        stack.push();
        stack.multiply(new Quaternionf().rotationTo(0F, 1F, 0F, state.lastCamDir.x, state.lastCamDir.y, state.lastCamDir.z));
        this.primitives.arc3D(builder, stack, LightGizmo.Axis.Y, radius, ringThickness, color[0], color[1], color[2], 0F, 360F);

        if (state.arcActive && state.arcView && state.activeHandle == GizmoConstants.STENCIL_VIEW)
        {
            this.drawRotationSweepArc(state, builder, stack, LightGizmo.Axis.Y, radius * 0.9F, ringThickness * 1.5F, true);
        }

        stack.pop();
    }

    private void drawRotationSweepArc(
        LightGizmoState state,
        BufferBuilder builder,
        MatrixStack stack,
        LightGizmo.Axis axis,
        float radius,
        float thickness,
        boolean viewRing
    )
    {
        if (Math.abs(state.arcSweep) <= 0.01F)
        {
            return;
        }

        float[] color = viewRing
            ? GizmoConstants.COLOR_ACTIVE
            : (axis == LightGizmo.Axis.X ? GizmoConstants.COLOR_X_HOVER : axis == LightGizmo.Axis.Y ? GizmoConstants.COLOR_Y_HOVER : GizmoConstants.COLOR_Z_HOVER);

        this.primitives.arc3D(builder, stack, axis, radius, thickness, color[0], color[1], color[2], state.arcStartU, state.arcSweep);
    }

    private void drawCombined(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        float moveScale = scale * GizmoConstants.COMBINED_MOVE_SCALE;
        float rotateRadius = 0.22F * scale * GizmoConstants.COMBINED_ROTATE_SCALE;
        float axisSize = rotateRadius * 0.50F;
        float axisOffset = 0.0075F * moveScale;
        float planeInner = 0.08F * moveScale;
        float planeOuter = 0.18F * moveScale;
        float offset = 0.001F * moveScale;
        float ringThickness = 0.010F * scale;

        this.drawTrackball(state, builder, stack, rotateRadius * 1.85F * 0.5F);
        this.drawMoveBars(state, builder, stack, axisSize, axisOffset);
        this.drawMovePlanes(state, builder, stack, planeInner, planeOuter, offset);
        this.drawScreenCube(state, builder, stack, axisOffset);
        this.drawRings(state, builder, stack, rotateRadius, ringThickness);
        this.drawViewRing(state, builder, stack, rotateRadius * GizmoConstants.VIEW_RING_SCALE, ringThickness);
    }

    private void drawActiveGuide(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        if (state.activeHandle == GizmoConstants.STENCIL_XY)
        {
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.X, GizmoConstants.COLOR_X_HOVER);
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.Y, GizmoConstants.COLOR_Y_HOVER);
            return;
        }

        if (state.activeHandle == GizmoConstants.STENCIL_XZ)
        {
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.X, GizmoConstants.COLOR_X_HOVER);
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.Z, GizmoConstants.COLOR_Z_HOVER);
            return;
        }

        if (state.activeHandle == GizmoConstants.STENCIL_ZY)
        {
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.Z, GizmoConstants.COLOR_Z_HOVER);
            this.drawGuideLine(builder, stack, scale, LightGizmo.Axis.Y, GizmoConstants.COLOR_Y_HOVER);
            return;
        }

        LightGizmo.Axis axis = null;
        float[] color = null;

        if (state.activeHandle == GizmoConstants.STENCIL_X || state.activeHandle == GizmoConstants.STENCIL_SCALE_X || state.activeHandle == GizmoConstants.STENCIL_ROTATE_X)
        {
            axis = LightGizmo.Axis.X;
            color = GizmoConstants.COLOR_X_HOVER;
        }
        else if (state.activeHandle == GizmoConstants.STENCIL_Y || state.activeHandle == GizmoConstants.STENCIL_SCALE_Y || state.activeHandle == GizmoConstants.STENCIL_ROTATE_Y)
        {
            axis = LightGizmo.Axis.Y;
            color = GizmoConstants.COLOR_Y_HOVER;
        }
        else if (state.activeHandle == GizmoConstants.STENCIL_Z || state.activeHandle == GizmoConstants.STENCIL_SCALE_Z || state.activeHandle == GizmoConstants.STENCIL_ROTATE_Z)
        {
            axis = LightGizmo.Axis.Z;
            color = GizmoConstants.COLOR_Z_HOVER;
        }

        if (axis != null)
        {
            this.drawGuideLine(builder, stack, scale, axis, color);
        }
    }

    private void drawGuideLine(BufferBuilder builder, MatrixStack stack, float scale, LightGizmo.Axis axis, float[] color)
    {
        float length = 10F * scale * 2F;
        float t = 0.0025F * scale * 2F;

        if (axis == LightGizmo.Axis.X)
        {
            this.primitives.fillBox(builder, stack, -length, -t, -t, length, t, t, color[0], color[1], color[2], 0.35F);
        }
        else if (axis == LightGizmo.Axis.Y)
        {
            this.primitives.fillBox(builder, stack, -t, -length, -t, t, length, t, color[0], color[1], color[2], 0.35F);
        }
        else
        {
            this.primitives.fillBox(builder, stack, -t, -t, -length, t, t, length, color[0], color[1], color[2], 0.35F);
        }
    }

    private void drawDragProgress(LightGizmoState state, BufferBuilder builder, MatrixStack stack, float scale)
    {
        if (!state.dragProgressActive)
        {
            return;
        }

        float dx = state.dragProgressEnd.x - state.dragProgressStart.x;
        float dy = state.dragProgressEnd.y - state.dragProgressStart.y;
        float dz = state.dragProgressEnd.z - state.dragProgressStart.z;

        if (dx * dx + dy * dy + dz * dz < 1.0E-10F)
        {
            return;
        }

        float t = 0.006F * scale * 2F;

        this.primitives.fillBoxTo(
            builder,
            stack,
            state.dragProgressStart.x,
            state.dragProgressStart.y,
            state.dragProgressStart.z,
            state.dragProgressEnd.x,
            state.dragProgressEnd.y,
            state.dragProgressEnd.z,
            t,
            GizmoConstants.COLOR_ACTIVE[0],
            GizmoConstants.COLOR_ACTIVE[1],
            GizmoConstants.COLOR_ACTIVE[2],
            0.9F
        );
    }
}
