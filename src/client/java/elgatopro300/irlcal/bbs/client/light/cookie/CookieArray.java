package elgatopro300.irlcal.bbs.client.light.cookie;

import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.resources.Link;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

/**
 * BBS asset bridge for gobo/cookie masks. Reads textures from {@link BBSMod#getProvider()}
 * and uploads them into the unified {@code elgatopro300.irlcal.light.cookie.CookieArray}
 * {@code GL_TEXTURE_2D_ARRAY} so CAL and BBS spotlights share one sampler binding.
 */
public final class CookieArray
{
    private static final Logger LOG = LoggerFactory.getLogger("irlite");
    private static final Set<String> FAILED = new HashSet<>();

    private CookieArray()
    {}

    /** Returns the shared {@code irl_cookieArray} GL texture handle. */
    public static int getGlTextureId()
    {
        return elgatopro300.irlcal.light.cookie.CookieArray.getGlTextureId();
    }

    /** Resolves a BBS cookie texture {@link Link} into a layer on the shared array texture. */
    public static int resolve(Link link)
    {
        if (link == null)
        {
            return -1;
        }
        String linkKey = link.toString();
        if (linkKey.isEmpty())
        {
            return -1;
        }
        String cacheKey = "bbs:" + linkKey;
        int cached = elgatopro300.irlcal.light.cookie.CookieArray.cachedExternalLayer(cacheKey);
        if (cached >= 0)
        {
            return cached;
        }
        if (FAILED.contains(cacheKey))
        {
            return -1;
        }
        byte[] raw;
        try (InputStream in = BBSMod.getProvider().getAsset(link))
        {
            raw = in.readAllBytes();
        }
        catch (Exception e)
        {
            LOG.warn("Cookie asset read failed: {}", linkKey, e);
            FAILED.add(cacheKey);
            return -1;
        }
        int layer = elgatopro300.irlcal.light.cookie.CookieArray.uploadExternal(cacheKey, raw);
        if (layer < 0)
        {
            FAILED.add(cacheKey);
        }
        return layer;
    }

    /** Clears BBS asset failure cache and reloads the shared array texture. */
    public static void reload()
    {
        FAILED.clear();
        elgatopro300.irlcal.light.cookie.CookieArray.reload();
    }

    /** Deletes the shared array texture and clears failure cache. */
    public static void delete()
    {
        FAILED.clear();
        elgatopro300.irlcal.light.cookie.CookieArray.delete();
    }
}
