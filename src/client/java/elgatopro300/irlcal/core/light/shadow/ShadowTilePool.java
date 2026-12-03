package elgatopro300.irlcal.core.light.shadow;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import java.util.Arrays;
import java.util.List;

/**
 * Sticky shadow tile / cube-slot ownership, LOD tier allocation with Schmitt hysteresis,
 * per-light dirty-state caches, overlay caches, and per-frame static bake budgets.
 */
final class ShadowTilePool
{
    static final long NO_OWNER = Long.MIN_VALUE;
    static final int STALE_FRAMES = 2;
    static final int TIER_NONE = Integer.MAX_VALUE;
    static final int DEMOTE_MARGIN = 2;
    static final int CONTENTION_HOLD_FRAMES = 8;

    static final int BAKE_DEFERRABLE = 0;
    static final int BAKE_MANDATORY = 1;
    static final int BAKE_FORCED = 2;

    static final boolean NO_OVERLAY_REUSE = Boolean.getBoolean("irlite.noOverlayReuse");

    static final long[] spotTileOwner = new long[SpotlightDepthAtlas.tileCount()];
    static final int[] spotTileActive = new int[SpotlightDepthAtlas.tileCount()];
    static final long[] pointSlotOwner = new long[PointDepthAtlas.blockCount()];
    static final int[] pointSlotActive = new int[PointDepthAtlas.blockCount()];

    static final int[] SPOT_TIER_END = new int[3];
    static final int[] POINT_TIER_END = new int[3];
    static final int[] POINT_TIER_CAP = new int[3];

    static final Long2LongOpenHashMap lastSig = new Long2LongOpenHashMap();
    static final Long2IntOpenHashMap lastTile = new Long2IntOpenHashMap();
    static final Long2ObjectOpenHashMap<List<BlockShadowEntry>> lastBlocks = new Long2ObjectOpenHashMap<>();
    static final LongOpenHashSet wasDynamic = new LongOpenHashSet();

    static final Long2LongOpenHashMap lastStaticSig = new Long2LongOpenHashMap();
    static final Long2IntOpenHashMap lastStaticTile = new Long2IntOpenHashMap();
    static final Long2ObjectOpenHashMap<List<BlockShadowEntry>> lastStaticBlocks = new Long2ObjectOpenHashMap<>();
    static final Long2IntOpenHashMap lastFaceDynamic = new Long2IntOpenHashMap();
    static final Long2LongOpenHashMap lastDynRect = new Long2LongOpenHashMap();
    static final Long2IntOpenHashMap contentionHold = new Long2IntOpenHashMap();

    static final ShadowOverlayCache spotOverlays = new ShadowOverlayCache();
    static final ShadowOverlayCache pointOverlays = new ShadowOverlayCache();

    private static final LongOpenHashSet ownerIdScratch = new LongOpenHashSet();

    static int frameIndex;
    private static int staticBakeBudget;
    private static int mandatoryBakeBudget;

    static
    {
        Arrays.fill(spotTileOwner, NO_OWNER);
        Arrays.fill(pointSlotOwner, NO_OWNER);

        for (int t = 0; t < SPOT_TIER_END.length; t++)
        {
            SPOT_TIER_END[t] = SpotlightDepthAtlas.tierStartTile(t) + SpotlightDepthAtlas.tierTileCount(t);
        }

        for (int t = 0; t < POINT_TIER_END.length; t++)
        {
            POINT_TIER_END[t] = PointDepthAtlas.tierStartBlock(t) + PointDepthAtlas.tierBlockCount(t);
            POINT_TIER_CAP[t] = POINT_TIER_END[t];
        }
    }

    static void refreshPointCaps()
    {
        ShadowVramBudget.updatePointCaps();

        for (int t = 0; t < POINT_TIER_CAP.length; t++)
        {
            POINT_TIER_CAP[t] = PointDepthAtlas.tierStartBlock(t) + ShadowVramBudget.approvedPointBlocks(t);
        }
    }

    static void beginFrame(int budget, boolean cache)
    {
        if (!cache || NO_OVERLAY_REUSE)
        {
            clearOverlays();
        }

        frameIndex++;
        staticBakeBudget = budget <= 0 ? Integer.MAX_VALUE : budget;
        mandatoryBakeBudget = budget <= 0 ? Integer.MAX_VALUE : Math.max(1, budget);
    }

    static void resetMandatoryBudget(int budget)
    {
        mandatoryBakeBudget = budget <= 0 ? Integer.MAX_VALUE : Math.max(1, budget);
    }

    static int holdCap(long id)
    {
        return CONTENTION_HOLD_FRAMES + (int) (id & 3L);
    }

    static int ownedPointBlocks(int t)
    {
        int start = PointDepthAtlas.tierStartBlock(t);

        for (int b = POINT_TIER_END[t] - 1; b >= start; b--)
        {
            if (pointSlotOwner[b] != NO_OWNER)
            {
                return b - start + 1;
            }
        }

        return 0;
    }

    static int tierForIndex(int index, int[] tierEnd)
    {
        for (int t = 0; t < tierEnd.length; t++)
        {
            if (index < tierEnd[t])
            {
                return t;
            }
        }

        return TIER_NONE;
    }

    static int ownedPrevTile(long[] owner, long id)
    {
        int p = ownedTileFrom(lastTile, owner, id);

        return p >= 0 ? p : ownedTileFrom(lastStaticTile, owner, id);
    }

    private static int ownedTileFrom(Long2IntOpenHashMap map, long[] owner, long id)
    {
        if (!map.containsKey(id))
        {
            return -1;
        }

        int p = map.get(id);

        return p >= 0 && p < owner.length && owner[p] == id ? p : -1;
    }

    static int desiredTier(int rank, int lastTier, int[] tierEnd)
    {
        int raw = tierForIndex(rank, tierEnd);

        if (lastTier == TIER_NONE || raw <= lastTier)
        {
            return raw;
        }

        return rank >= tierEnd[lastTier] + DEMOTE_MARGIN ? raw : lastTier;
    }

    static int acquireTileTiered(long[] owner, int[] active, long id, int desired, int[] tierEnd, int[] tierCap)
    {
        for (int t = desired; t < tierEnd.length; t++)
        {
            int tile = acquireTile(owner, active, id, t == 0 ? 0 : tierEnd[t - 1], tierEnd[t], tierCap[t]);

            if (tile >= 0)
            {
                return tile;
            }
        }

        return -1;
    }

    private static int acquireTile(long[] owner, int[] active, long id, int from, int to, int capTo)
    {
        int free = -1;
        int stale = -1;
        int staleAge = Integer.MAX_VALUE;

        for (int t = from; t < to; t++)
        {
            if (owner[t] == id)
            {
                active[t] = frameIndex;
                return t;
            }

            if (t >= capTo)
            {
                continue;
            }

            if (owner[t] == NO_OWNER)
            {
                if (free < 0)
                {
                    free = t;
                }
            }
            else if (frameIndex - active[t] >= STALE_FRAMES && active[t] < staleAge)
            {
                stale = t;
                staleAge = active[t];
            }
        }

        int take = free >= 0 ? free : stale;

        if (take < 0)
        {
            return -1;
        }

        if (free < 0)
        {
            purgeDirtyState(owner[take]);
        }

        owner[take] = id;
        active[take] = frameIndex;
        return take;
    }

    static int acquireSpareTile(long[] owner, int[] active, long id, int[] tierEnd, int[] tierCap)
    {
        int last = tierEnd[tierEnd.length - 1];

        for (int t = 0; t < last; t++)
        {
            if (owner[t] == id)
            {
                active[t] = frameIndex - 1;
                return t;
            }
        }

        int free = -1;
        int dead = -1;
        int deadAge = Integer.MAX_VALUE;

        for (int tier = tierEnd.length - 1; tier >= 0; tier--)
        {
            int from = tier == 0 ? 0 : tierEnd[tier - 1];
            int to = Math.min(tierEnd[tier], tierCap[tier]);

            for (int t = from; t < to; t++)
            {
                if (owner[t] == NO_OWNER)
                {
                    if (free < 0)
                    {
                        free = t;
                    }
                }
                else if (frameIndex - active[t] > STALE_FRAMES && active[t] < deadAge)
                {
                    dead = t;
                    deadAge = active[t];
                }
            }
        }

        int take = free >= 0 ? free : dead;

        if (take < 0)
        {
            return -1;
        }

        if (free < 0)
        {
            purgeDirtyState(owner[take]);
        }

        owner[take] = id;
        active[take] = frameIndex - 1;
        return take;
    }

    static void releaseOldTile(long[] owner, long id, int myTile)
    {
        for (int t = 0; t < owner.length; t++)
        {
            if (owner[t] == id && t != myTile)
            {
                owner[t] = NO_OWNER;

                if (lastStaticTile.containsKey(id) && lastStaticTile.get(id) == t)
                {
                    lastStaticSig.remove(id);
                    lastStaticTile.remove(id);
                    lastStaticBlocks.remove(id);
                }
            }
        }
    }

    static boolean allowStaticBake(int kind)
    {
        if (kind == BAKE_MANDATORY && mandatoryBakeBudget <= 0)
        {
            return false;
        }

        if (kind == BAKE_DEFERRABLE && staticBakeBudget <= 0)
        {
            return false;
        }

        staticBakeBudget--;

        if (kind != BAKE_DEFERRABLE)
        {
            mandatoryBakeBudget--;
        }

        return true;
    }

    static void rememberLive(long id, long sig, int tile, List<BlockShadowEntry> blocks, boolean dyn)
    {
        lastSig.put(id, sig);
        lastTile.put(id, tile);
        lastBlocks.put(id, blocks);

        if (dyn)
        {
            wasDynamic.add(id);
        }
        else
        {
            wasDynamic.remove(id);
        }
    }

    static boolean staticBaseCurrent(long id, long sig, int tile, List<BlockShadowEntry> blocks, boolean hasStatic)
    {
        return !hasStatic || (lastStaticTile.containsKey(id) && lastStaticTile.get(id) == tile
            && lastStaticSig.get(id) == sig && lastStaticBlocks.get(id) == blocks);
    }

    static void purgeDirtyState(long id)
    {
        spotOverlays.forget(id);
        pointOverlays.forget(id);
        lastSig.remove(id);
        lastTile.remove(id);
        lastBlocks.remove(id);
        lastStaticSig.remove(id);
        lastStaticTile.remove(id);
        lastStaticBlocks.remove(id);
        lastFaceDynamic.remove(id);
        lastDynRect.remove(id);
        wasDynamic.remove(id);
        contentionHold.remove(id);
    }

    static void resetTileState()
    {
        clearOverlays();
        ShadowCasterCollector.clearRefs();
        Arrays.fill(spotTileOwner, NO_OWNER);
        Arrays.fill(pointSlotOwner, NO_OWNER);
        lastSig.clear();
        lastTile.clear();
        lastBlocks.clear();
        lastStaticSig.clear();
        lastStaticTile.clear();
        lastStaticBlocks.clear();
        lastFaceDynamic.clear();
        lastDynRect.clear();
        wasDynamic.clear();
        contentionHold.clear();
    }

    static void sweepDirtyState()
    {
        ownerIdScratch.clear();

        for (int t = 0; t < spotTileOwner.length; t++)
        {
            if (spotTileOwner[t] != NO_OWNER)
            {
                ownerIdScratch.add(spotTileOwner[t]);
            }
        }

        for (int t = 0; t < pointSlotOwner.length; t++)
        {
            if (pointSlotOwner[t] != NO_OWNER)
            {
                ownerIdScratch.add(pointSlotOwner[t]);
            }
        }

        retainDirtyState(ownerIdScratch);
    }

    static void clearOverlays()
    {
        spotOverlays.clear();
        pointOverlays.clear();
    }

    private static void retainDirtyState(LongSet keep)
    {
        spotOverlays.retain(keep::contains);
        pointOverlays.retain(keep::contains);

        if (!lastSig.isEmpty())
        {
            lastSig.keySet().retainAll(keep);
        }

        if (!lastTile.isEmpty())
        {
            lastTile.keySet().retainAll(keep);
        }

        if (!lastBlocks.isEmpty())
        {
            lastBlocks.keySet().retainAll(keep);
        }

        if (!lastStaticSig.isEmpty())
        {
            lastStaticSig.keySet().retainAll(keep);
        }

        if (!lastStaticTile.isEmpty())
        {
            lastStaticTile.keySet().retainAll(keep);
        }

        if (!lastStaticBlocks.isEmpty())
        {
            lastStaticBlocks.keySet().retainAll(keep);
        }

        if (!lastFaceDynamic.isEmpty())
        {
            lastFaceDynamic.keySet().retainAll(keep);
        }

        if (!lastDynRect.isEmpty())
        {
            lastDynRect.keySet().retainAll(keep);
        }

        if (!wasDynamic.isEmpty())
        {
            wasDynamic.retainAll(keep);
        }

        if (!contentionHold.isEmpty())
        {
            contentionHold.keySet().retainAll(keep);
        }
    }

    private ShadowTilePool()
    {
    }
}
