package elgatopro300.irlcal.graphics;

import elgatopro300.irlcal.platform.CalPlatform;

/**
 * Platform-neutral 2D editor batcher delegating drawing primitives to {@link CalPlatform}.
 */
public class CLBatcher
{
    private final Object ctx;

    public CLBatcher(Object ctx)
    {
        this.ctx = ctx;
    }

    public Object getCtx()
    {
        return this.ctx;
    }

    public void pushScaleCentered(float cx, float cy, float scale)
    {
        CalPlatform.pushScaleCentered(this.ctx, cx, cy, scale);
    }

    public void popTransform()
    {
        CalPlatform.popTransform(this.ctx);
    }

    public void box(float x1, float y1, float x2, float y2, int color)
    {
        this.box(x1, y1, x2 - x1, y2 - y1, color, color, color, color);
    }

    public void box(float x, float y, float w, float h, int color1, int color2, int color3, int color4)
    {
        CalPlatform.box(this.ctx, x, y, w, h, color1, color2, color3, color4);
    }

    public void gradientV(float x1, float y1, float x2, float y2, int topColor, int bottomColor)
    {
        this.box(x1, y1, x2 - x1, y2 - y1, topColor, topColor, bottomColor, bottomColor);
    }

    public void gradientH(float x1, float y1, float x2, float y2, int leftColor, int rightColor)
    {
        this.box(x1, y1, x2 - x1, y2 - y1, leftColor, rightColor, leftColor, rightColor);
    }

    public void outline(float x1, float y1, float x2, float y2, int color, int border)
    {
        this.box(x1, y1, x1 + border, y2, color);
        this.box(x2 - border, y1, x2, y2, color);
        this.box(x1 + border, y1, x2 - border, y1 + border, color);
        this.box(x1 + border, y2 - border, x2 - border, y2, color);
    }

    public void icon(CLIcon icon, float x, float y, int color)
    {
        if (icon == null)
        {
            return;
        }
        if (icon.staticTexture != null && icon.tintTexture != null)
        {
            this.drawSingleLayer(icon.tintTexture, icon.x, icon.y, icon.w, icon.h, x, y, color);
            this.drawSingleLayer(icon.staticTexture, icon.x, icon.y, icon.w, icon.h, x, y, 0xFFFFFFFF);
        }
        else if (icon.texture != null)
        {
            this.drawSingleLayer(icon.texture, icon.x, icon.y, icon.w, icon.h, x, y, color);
        }
    }

    private void drawSingleLayer(CLTexture texture, int texX, int texY, int texW, int texH, float x, float y, int color)
    {
        CalPlatform.texturedRect(
            this.ctx,
            texture.handle,
            texture.key,
            texture.id,
            texture.width,
            texture.height,
            texture.nearest,
            texX,
            texY,
            texW,
            texH,
            x,
            y,
            color
        );
    }

    public void text(String s, float x, float y, int color)
    {
        CalPlatform.text(this.ctx, s, x, y, color, false);
    }

    public void textShadow(String s, float x, float y, int color)
    {
        CalPlatform.text(this.ctx, s, x, y, color, true);
    }

    public void clip(int x, int y, int w, int h)
    {
        CalPlatform.clip(this.ctx, x, y, w, h);
    }

    public void unclip()
    {
        CalPlatform.unclip(this.ctx);
    }
}
