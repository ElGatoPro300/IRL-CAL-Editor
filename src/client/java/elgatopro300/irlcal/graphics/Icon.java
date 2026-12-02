package elgatopro300.irlcal.graphics;

/**
 * Sprite descriptor pointing to a region inside a {@link Texture} atlas
 * (or dual static + tinted light textures).
 */
public class Icon
{
    public final String id;
    public final Texture texture;
    public final Texture staticTexture;
    public final Texture tintTexture;
    public final int x;
    public final int y;
    public final int w;
    public final int h;

    public Icon(Texture texture, int x, int y, int w, int h)
    {
        this("", texture, null, null, x, y, w, h);
    }

    public Icon(Texture texture, String id, int x, int y)
    {
        this(id, texture, null, null, x, y, 16, 16);
    }

    public Icon(Texture texture, String id, int x, int y, int w, int h)
    {
        this(id, texture, null, null, x, y, w, h);
    }

    public Icon(Texture staticTexture, Texture tintTexture, int x, int y, int w, int h)
    {
        this("", staticTexture, staticTexture, tintTexture, x, y, w, h);
    }

    private Icon(String id, Texture texture, Texture staticTexture, Texture tintTexture, int x, int y, int w, int h)
    {
        this.id = id;
        this.texture = texture;
        this.staticTexture = staticTexture;
        this.tintTexture = tintTexture;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }
}
