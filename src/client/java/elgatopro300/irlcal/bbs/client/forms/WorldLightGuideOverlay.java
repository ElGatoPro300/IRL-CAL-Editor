package elgatopro300.irlcal.bbs.client.forms;

import elgatopro300.irlcal.bbs.platform.BbsPickApi;
import elgatopro300.irlcal.bbs.platform.RenderApi;

import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.graphics.RenderPassState;
import mchorse.bbs_mod.utils.colors.Color;

import net.minecraft.client.util.math.MatrixStack;

import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Snapshot world guides before Iris can light, overwrite or discard them. Draw them
 * after renderWorld, while BBS still owns its film/export framebuffer. Preview and
 * picking draws stay immediate, as do guides inside framebuffer forms. */
public final class WorldLightGuideOverlay
{
    private record Guide(Matrix4f pose, Matrix4f modelView, Matrix4f projection,
                         Color color, float range, float outer, float inner, boolean spot)
    {}

    private final List<Guide> pending = new ArrayList<>();

    public WorldLightGuideOverlay()
    {}

    public void beginFrame()
    {
        pending.clear();
    }

    boolean defer(MatrixStack stack, Color color, float range, float outer, float inner, boolean spot)
    {
        // A loaded pack alone is insufficient: nested framebuffer forms and secondary
        // editor views keep their world context type while drawing offscreen.
        if (!BBSRendering.isIrisWorldShadersEnabled() || BBSRendering.isRenderingOffscreen())
        {
            return false;
        }

        pending.add(new Guide(new Matrix4f(stack.peek().getPositionMatrix()),
            new Matrix4f(RenderApi.modelViewMatrix()), new Matrix4f(BbsPickApi.projectionMatrix()),
            color.copy(), range, outer, inner, spot));

        return true;
    }

    public void flush()
    {
        if (this.pending.isEmpty())
        {
            return;
        }

        BbsPickApi.ProjectionState projection = new BbsPickApi.ProjectionState();
        Matrix4f oldModelView = new Matrix4f(RenderApi.modelViewMatrix());
        RenderApi.pushModelView();
        try (RenderPassState state = new RenderPassState(); BbsPickApi.ColorState color = new BbsPickApi.ColorState())
        {
            BbsPickApi.bindMain();
            BbsPickApi.setShaderColor(1F, 1F, 1F, 1F);

            for (Guide guide : this.pending)
            {
                RenderApi.modelView(guide.modelView());
                BbsPickApi.projection(guide.projection());
                MatrixStack stack = new MatrixStack();
                stack.peek().getPositionMatrix().set(guide.pose());

                if (guide.spot())
                {
                    LightGuideRenderer.renderSpotlight(stack, guide.color(), guide.range(), guide.outer(), guide.inner());
                }
                else
                {
                    LightGuideRenderer.renderPointLight(stack, guide.color(), guide.range());
                }
            }
        }
        finally
        {
            pending.clear();
            RenderApi.popModelView();
            // The applied matrix can differ from the stack top (BBS's UI does this).
            RenderApi.pushModelView();
            RenderApi.modelView(oldModelView);
            RenderApi.popModelView();
            projection.close();

        }
    }
}
