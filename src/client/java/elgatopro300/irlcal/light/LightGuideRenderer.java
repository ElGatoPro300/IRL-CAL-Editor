package elgatopro300.irlcal.light;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.gizmo.LightGizmoState;
import elgatopro300.irlcal.graphics.CalGlDraw;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.ui.CALEditorScreen;

import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import org.lwjgl.opengl.GL11;

/**
 * Renders wireframe range spheres and spotlight cones when {@link LightConfig#showGuides}
 * is enabled and the full editor screen is not open. Uses version-independent {@link CalGlDraw}.
 */
public final class LightGuideRenderer
{
    private static final int CONE_SEGMENTS = 20;
    private static final int CONE_SPOKES = 4;
    private static final float POINT_CROSS = 0.4F;
    private static final float MAX_CONE_LEN = 16F;

    private LightGuideRenderer()
    {}

    /** Kept for client init symmetry; rendering is driven cleanly from {@link CalFramePipeline}. */
    public static void register()
    {}

    /** Renders in-world light wireframe guides outside the editor overlay. */
    public static void renderIfOutsideEditor()
    {
        if (!LightConfig.showGuides || (LightManager.INSTANCE.getPointLights().isEmpty() && LightManager.INSTANCE.getSpotLights().isEmpty()))
        {
            return;
        }

        if (RenderApi.screen() instanceof CALEditorScreen)
        {
            return;
        }

        LightGizmoState gizmoState = LightGizmo.INSTANCE.getState();
        if (!gizmoState.captured)
        {
            return;
        }

        Camera cam = RenderApi.camera();
        if (cam == null)
        {
            return;
        }

        Vec3d c = RenderApi.cameraPosition(cam);
        Matrix4f m = gizmoState.capturedModelView;
        Matrix4f proj = gizmoState.lastProjectionMatrix;

        boolean prevDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);

        try
        {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glLineWidth(2F);

            CalGlDraw.ColorBuffer buf = CalGlDraw.beginColor();

            for (LightInstance l : LightManager.INSTANCE.getPointLights())
            {
                if (l == null || !l.visible)
                {
                    continue;
                }
                float r = vis(l.r), g = vis(l.g), b = vis(l.b);
                float lx = (float) (l.x - c.x);
                float ly = (float) (l.y - c.y);
                float lz = (float) (l.z - c.z);
                drawPoint(buf, m, lx, ly, lz, r, g, b);
            }

            for (LightInstance l : LightManager.INSTANCE.getSpotLights())
            {
                if (l == null || !l.visible)
                {
                    continue;
                }
                float r = vis(l.r), g = vis(l.g), b = vis(l.b);
                float lx = (float) (l.x - c.x);
                float ly = (float) (l.y - c.y);
                float lz = (float) (l.z - c.z);
                drawSpot(buf, m, lx, ly, lz, l, r, g, b);
            }

            buf.draw(GL11.GL_LINES, proj, 1F, 1F, 1F, 1F);
        }
        finally
        {
            GL11.glLineWidth(1F);
            if (prevCull) GL11.glEnable(GL11.GL_CULL_FACE); else GL11.glDisable(GL11.GL_CULL_FACE);
            if (prevDepth) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
            if (prevBlend) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
        }
    }

    private static void drawPoint(CalGlDraw.ColorBuffer buf, Matrix4f m, float x, float y, float z, float r, float g, float b)
    {
        line(buf, m, x - POINT_CROSS, y, z, x + POINT_CROSS, y, z, r, g, b);
        line(buf, m, x, y - POINT_CROSS, z, x, y + POINT_CROSS, z, r, g, b);
        line(buf, m, x, y, z - POINT_CROSS, x, y, z + POINT_CROSS, r, g, b);
    }

    private static void drawSpot(CalGlDraw.ColorBuffer buf, Matrix4f m, float x, float y, float z, LightInstance l, float r, float g, float b)
    {
        float dx = l.dx, dy = l.dy, dz = l.dz;
        float dlen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dlen > 0.0001F)
        {
            dx /= dlen;
            dy /= dlen;
            dz /= dlen;
        }
        else
        {
            dx = 0F;
            dy = -1F;
            dz = 0F;
        }

        float len = Math.max(1F, Math.min(l.distance, MAX_CONE_LEN));
        float radius = (float) (len * Math.tan(Math.toRadians(l.angle * 0.5F)));
        float ex = x + dx * len, ey = y + dy * len, ez = z + dz * len;

        float rx, ry, rz;
        if (Math.abs(dy) < 0.99F)
        {
            rx = 0F;
            ry = 1F;
            rz = 0F;
        }
        else
        {
            rx = 1F;
            ry = 0F;
            rz = 0F;
        }
        float ux = dy * rz - dz * ry, uy = dz * rx - dx * rz, uz = dx * ry - dy * rx;
        float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul > 0.0001F)
        {
            ux /= ul;
            uy /= ul;
            uz /= ul;
        }
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        float vl = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vl > 0.0001F)
        {
            vx /= vl;
            vy /= vl;
            vz /= vl;
        }

        line(buf, m, x, y, z, ex, ey, ez, r, g, b);

        float px = 0F, py = 0F, pz = 0F;
        for (int i = 0; i <= CONE_SEGMENTS; i++)
        {
            double a = (Math.PI * 2D) * i / CONE_SEGMENTS;
            float cos = (float) Math.cos(a), sin = (float) Math.sin(a);
            float qx = ex + (ux * cos + vx * sin) * radius;
            float qy = ey + (uy * cos + vy * sin) * radius;
            float qz = ez + (uz * cos + vz * sin) * radius;

            if (i > 0)
            {
                line(buf, m, px, py, pz, qx, qy, qz, r, g, b);
            }
            if (i % (CONE_SEGMENTS / CONE_SPOKES) == 0)
            {
                line(buf, m, x, y, z, qx, qy, qz, r, g, b);
            }
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    private static void line(CalGlDraw.ColorBuffer buf, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b)
    {
        buf.vertex(m, x1, y1, z1, r, g, b, 1F);
        buf.vertex(m, x2, y2, z2, r, g, b, 1F);
    }

    private static float vis(float v)
    {
        float c = v < 0F ? 0F : Math.min(v, 1F);
        return Math.max(c, 0.25F);
    }
}
