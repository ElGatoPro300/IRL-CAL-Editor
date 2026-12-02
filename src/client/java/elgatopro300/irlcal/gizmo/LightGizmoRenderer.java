package elgatopro300.irlcal.gizmo;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.graphics.GlDraw;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.graphics.Texture;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.math.GizmoGeometryMath;
import elgatopro300.irlcal.ui.EditorScreen;
import elgatopro300.irlcal.ui.EditorSettings;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import org.lwjgl.opengl.GL11;

import java.util.Collection;

/**
 * Adapter-layer 3D overlay renderer for light billboards, range/cone indicators,
 * and the CML 3.0 depth-occluded gizmo pipeline. Uses version-independent {@link GlDraw}.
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

        if (!(RenderApi.screen() instanceof EditorScreen))
        {
            return;
        }

        state.mode = GizmoMode.fromOrdinal(EditorSettings.INSTANCE.gizmoMode);
        state.space = GizmoSpace.fromOrdinal(EditorSettings.INSTANCE.gizmoSpace);

        Camera camera = RenderApi.camera();
        Vec3d camPos = RenderApi.cameraPosition(camera);
        Quaternionf camRot = RenderApi.cameraRotation(camera);

        boolean prevDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean prevDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int prevDepthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);

        try
        {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

            Matrix4fStack stack = new Matrix4fStack(12);
            stack.set(state.capturedModelView);

            this.drawBillboards(state, stack, camPos, camRot, LightManager.INSTANCE.getPointLights(), false);
            this.drawBillboards(state, stack, camPos, camRot, LightManager.INSTANCE.getSpotLights(), true);

            if (state.selectedLight != null)
            {
                this.drawLightIndicators(state, stack, camPos, state.selectedLight);
                this.drawGizmo3D(state, stack, camPos, state.selectedLight);
            }
        }
        finally
        {
            GL11.glColorMask(true, true, true, true);
            GL11.glDepthRange(0D, 1D);
            GL11.glDepthMask(prevDepthMask);
            GL11.glDepthFunc(prevDepthFunc);
            if (prevDepth) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
            if (prevBlend) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
            if (prevCull) GL11.glEnable(GL11.GL_CULL_FACE); else GL11.glDisable(GL11.GL_CULL_FACE);
        }
    }

    private void drawBillboards(
        LightGizmoState state,
        Matrix4fStack stack,
        Vec3d camPos,
        Quaternionf camRot,
        Collection<LightInstance> lights,
        boolean isSpot
    )
    {
        Icon icon = isSpot ? Icons.SPOT_LIGHT : Icons.POINT_LIGHT;

        if (icon == null)
        {
            return;
        }

        GL11.glDisable(GL11.GL_CULL_FACE);

        for (LightInstance light : lights)
        {
            if (!state.renderLightIcons && light != state.selectedLight)
            {
                continue;
            }

            stack.pushMatrix();
            stack.translate((float) (light.x - camPos.x), (float) (light.y - camPos.y), (float) (light.z - camPos.z));
            stack.rotate(camRot);

            double dist = camPos.distanceTo(new Vec3d(light.x, light.y, light.z));
            boolean isSelected = light == state.selectedLight;
            float size = (float) ((isSelected ? 0.16F : 0.30F) * Math.max(1D, dist * 0.15D));

            if (icon.staticTexture != null && icon.tintTexture != null)
            {
                int tintColor = isSelected
                    ? 0x60FFAA00
                    : (0xFF000000 | ((int) (light.r * 255F) << 16) | ((int) (light.g * 255F) << 8) | (int) (light.b * 255F));
                int staticColor = isSelected ? 0x68FFFFFF : 0xFFFFFFFF;

                this.drawBillboardQuad(stack, state.lastProjectionMatrix, size, icon.tintTexture, icon.x, icon.y, icon.w, icon.h, tintColor);
                this.drawBillboardQuad(stack, state.lastProjectionMatrix, size, icon.staticTexture, icon.x, icon.y, icon.w, icon.h, staticColor);
            }
            else if (icon.texture != null)
            {
                int color = isSelected ? 0x60FFAA00 : 0xFFFFFFFF;

                this.drawBillboardQuad(stack, state.lastProjectionMatrix, size, icon.texture, icon.x, icon.y, icon.w, icon.h, color);
            }

            stack.popMatrix();
        }

        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    private void drawBillboardQuad(
        Matrix4f mat,
        Matrix4f projection,
        float size,
        Texture texture,
        int texX,
        int texY,
        int texW,
        int texH,
        int color
    )
    {
        GlDraw.TexBuffer builder = GlDraw.beginTextured();

        float u1 = texX / (float) texture.width;
        float v1 = texY / (float) texture.height;
        float u2 = (texX + texW) / (float) texture.width;
        float v2 = (texY + texH) / (float) texture.height;

        builder.vertex(mat, -size, -size, 0F, u1, v2, color);
        builder.vertex(mat, size, -size, 0F, u2, v2, color);
        builder.vertex(mat, size, size, 0F, u2, v1, color);

        builder.vertex(mat, -size, -size, 0F, u1, v2, color);
        builder.vertex(mat, size, size, 0F, u2, v1, color);
        builder.vertex(mat, -size, size, 0F, u1, v1, color);

        builder.draw(GL11.GL_TRIANGLES, projection, texture.id);
    }

    private void drawLightIndicators(LightGizmoState state, Matrix4fStack stack, Vec3d camPos, LightInstance light)
    {
        stack.pushMatrix();
        stack.translate((float) (light.x - camPos.x), (float) (light.y - camPos.y), (float) (light.z - camPos.z));

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_CULL_FACE);

        GlDraw.ColorBuffer builder = GlDraw.beginColor();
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

        builder.draw(GL11.GL_LINES, state.lastProjectionMatrix, 1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        stack.popMatrix();
    }

    private void drawPointIndicator(
        GlDraw.ColorBuffer builder,
        Matrix4f matrix,
        float radius,
        float r,
        float g,
        float b,
        float a
    )
    {
        int segments = 64;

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
                    builder.vertex(matrix, c1, 0F, s1, r, g, b, a);
                    builder.vertex(matrix, c2, 0F, s2, r, g, b, a);
                }
                else if (plane == 1)
                {
                    builder.vertex(matrix, c1, s1, 0F, r, g, b, a);
                    builder.vertex(matrix, c2, s2, 0F, r, g, b, a);
                }
                else
                {
                    builder.vertex(matrix, 0F, c1, s1, r, g, b, a);
                    builder.vertex(matrix, 0F, c2, s2, r, g, b, a);
                }
            }
        }
    }

    private void drawSpotIndicator(
        GlDraw.ColorBuffer builder,
        Matrix4f matrix,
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

            builder.vertex(matrix, 0F, 0F, 0F, r, g, b, a);
            builder.vertex(matrix, px, py, pz, r, g, b, a);
        }
    }

    private void drawSpotConeRing(
        GlDraw.ColorBuffer builder,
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

            builder.vertex(matrix, p1x, p1y, p1z, r, g, b, a);
            builder.vertex(matrix, p2x, p2y, p2z, r, g, b, a);
        }
    }

    private void drawGizmo3D(LightGizmoState state, Matrix4fStack stack, Vec3d camPos, LightInstance light)
    {
        GizmoSettingsSnapshot settings = EditorSettings.INSTANCE.toGizmoSnapshot();
        Matrix3f basis = state.dragging ? state.dragStartBasis : GizmoGeometryMath.basisForLight(light, state.space);

        state.currentBasis.set(basis);

        stack.pushMatrix();
        stack.translate((float) (light.x - camPos.x), (float) (light.y - camPos.y), (float) (light.z - camPos.z));

        stack.pushMatrix();
        stack.mul(new Matrix4f(basis));

        float distanceScale = GizmoGeometryMath.getScale(stack, state.lastProjectionMatrix, settings);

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

        stack.popMatrix();

        GizmoGeometryPass.drawInfiniteLines(stack, state, settings, this.primitives, basis);

        stack.popMatrix();
    }

    private void updateFlipSigns(LightGizmoState state, Matrix4f mat, GizmoSettingsSnapshot settings)
    {
        if (!settings.flipAxes)
        {
            state.lastSx = 1F;
            state.lastSy = 1F;
            state.lastSz = 1F;
            return;
        }

        Matrix4f inv = new Matrix4f(mat);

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
