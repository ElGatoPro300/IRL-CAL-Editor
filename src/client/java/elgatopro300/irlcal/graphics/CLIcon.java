package elgatopro300.irlcal.graphics;

/**
 * Sprite descriptor pointing to a region inside a {@link CLTexture} atlas
 * (or dual static + tinted light textures).
 */
public class CLIcon
{
    public final String id;
    public final CLTexture texture;
    public final CLTexture staticTexture;
    public final CLTexture tintTexture;
    public final int x;
    public final int y;
    public final int w;
    public final int h;

    public CLIcon(CLTexture texture, int x, int y, int w, int h)
    {
        this("", texture, null, null, x, y, w, h);
    }

    public CLIcon(CLTexture texture, String id, int x, int y)
    {
        this(id, texture, null, null, x, y, 16, 16);
    }

    public CLIcon(CLTexture texture, String id, int x, int y, int w, int h)
    {
        this(id, texture, null, null, x, y, w, h);
    }

    public CLIcon(CLTexture staticTexture, CLTexture tintTexture, int x, int y, int w, int h)
    {
        this("", staticTexture, staticTexture, tintTexture, x, y, w, h);
    }

    private CLIcon(String id, CLTexture texture, CLTexture staticTexture, CLTexture tintTexture, int x, int y, int w, int h)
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
