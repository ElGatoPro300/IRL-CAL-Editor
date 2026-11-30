package elgatopro300.irlcal.bbs.client.light;

import elgatopro300.irlcal.core.light.shadow.CasterRevision;

import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;

/** CML poses are conservatively baked every frame until a revision audit is available. */
public final class BbsModelSilhouette
{
    public static final boolean DEBUG = Boolean.getBoolean("irlite.debugCasterRevisions");

    public void beginFrame()
    {}

    public CasterRevision sample(ModelBlockEntity block, float tickDelta)
    {
        return CasterRevision.UNKNOWN;
    }
}
