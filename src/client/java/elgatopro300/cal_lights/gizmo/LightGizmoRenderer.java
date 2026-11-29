package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.graphics.CLIcon;
import elgatopro300.cal_lights.graphics.CLTexture;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.manager.LightInstance;
import elgatopro300.cal_lights.manager.LightManager;
import elgatopro300.cal_lights.math.GizmoGeometryMath;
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

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;

import java.util.Collection;

/**
 * Adapter-layer 3D overlay renderer for light billboards, range/cone indicators,
 * and the CML 3.0 depth-occluded gizmo pipeline.
 */
public class LightGizmoRenderer
{
    private final GizmoMeshPrimitives primitives = new GizmoMeshPrimitives();
    private final GizmoRingsPass rings = new GizmoRingsPass(this.primitives);

    /**
     * Renders light billboards, selected range indicators, and the 3D gizmo over the composited world.
     */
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

        state.mode = GizmoMode.fromOrdinal(CalSettings.INSTANCE.gizmoMode);
        state.space = GizmoSpace.fromOrdinal(CalSettings.INSTANCE.gizmoSpace);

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
                    : (0xFF000000 | ((int) (light.r * 255F) << 16) | ((int) (light.g * 255F) << 8) | (int) (light.b * 255F));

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
        GizmoSettingsSnapshot settings = CalSettings.INSTANCE.toGizmoSnapshot();
        Matrix3f basis = state.dragging ? state.dragStartBasis : GizmoGeometryMath.basisForLight(light, state.space);

        state.currentBasis.set(basis);

        stack.push();
        stack.translate(light.x - camPos.x, light.y - camPos.y, light.z - camPos.z);

        stack.push();
        stack.peek().getPositionMatrix().mul(new Matrix4f(basis));
        stack.peek().getNormalMatrix().mul(basis);

        float distanceScale = GizmoGeometryMath.getScale(stack.peek().getPositionMatrix(), state.lastProjectionMatrix, settings);

        state.lastDistanceScale = distanceScale;
        stack.scale(distanceScale, distanceScale, distanceScale);

        this.updateFlipSigns(state, stack, settings);

        GizmoHandle activeHandle = state.dragging ? GizmoHandle.byIndex(state.activeHandle) : null;
        GizmoHandle hoveredHandle = GizmoHandle.byIndex(state.hoveredHandle);
        GizmoHandleLayout.Layout layout = GizmoHandleLayout.layout(
            state.mode,
            activeHandle,
            hoveredHandle,
            settings,
            GizmoGeometryMath.innerScale(state.mode, settings),
            state.lastSx,
            state.lastSy,
            state.lastSz,
            false
        );

        GizmoGeometryPass.drawOccludedGizmo(stack, state, layout, settings, this.rings, this.primitives);
        GizmoGeometryPass.drawDragProgress(stack, state, this.primitives);

        stack.pop();

        GizmoGeometryPass.drawInfiniteLines(stack, state, settings, this.primitives, basis);

        stack.pop();
    }

    private void updateFlipSigns(LightGizmoState state, MatrixStack stack, GizmoSettingsSnapshot settings)
    {
        if (!settings.flipAxes)
        {
            state.lastSx = 1F;
            state.lastSy = 1F;
            state.lastSz = 1F;
            return;
        }

        Matrix4f inv = new Matrix4f(stack.peek().getPositionMatrix());

        if (!Float.isFinite(inv.determinant()) || Math.abs(inv.determinant()) < 1.0E-8F)
        {
            return;
        }

        inv.invert();

        Vector4f localCam = inv.transform(new Vector4f(0F, 0F, 0F, 1F));
        float dist = (float) Math.sqrt(localCam.x * localCam.x + localCam.y * localCam.y + localCam.z * localCam.z);

        if (dist > 1.0E-6F)
        {
            state.lastCamDir.set(localCam.x / dist, localCam.y / dist, localCam.z / dist);
        }

        if (state.dragging)
        {
            return;
        }

        float band = Math.max(0.02F, dist * 0.02F);

        state.lastSx = GizmoGeometryMath.flipSignWithHysteresis(localCam.x, state.lastSx, band);
        state.lastSy = GizmoGeometryMath.flipSignWithHysteresis(localCam.y, state.lastSy, band);
        state.lastSz = GizmoGeometryMath.flipSignWithHysteresis(localCam.z, state.lastSz, band);
    }
}
