package elgatopro300.irlcal.graphics;

import elgatopro300.irlcal.platform.CalPlatform;

import java.io.InputStream;

/**
 * Engine-agnostic texture handle backed by {@link CalPlatform}.
 */
public class CLTexture
{
    public final Object handle;
    public final Object key;
    public final int id;
    public final int width;
    public final int height;
    public final boolean nearest;

    public CLTexture(InputStream png, boolean nearest)
    {
        if (png == null)
        {
            throw new IllegalArgumentException("PNG input stream cannot be null");
        }

        Object[] created = CalPlatform.createTexture(png, nearest);
        this.handle = created[0];
        this.id = (Integer) created[1];
        this.width = (Integer) created[2];
        this.height = (Integer) created[3];
        this.key = created.length > 4 ? created[4] : null;
        this.nearest = nearest;
    }

    public CLTexture(InputStream png)
    {
        this(png, false);
    }

    public void bind()
    {
        CalPlatform.bindTextureId(this.id, this.nearest);
    }

    public void delete()
    {
        CalPlatform.deleteTexture(this.handle, this.key);
    }
}
