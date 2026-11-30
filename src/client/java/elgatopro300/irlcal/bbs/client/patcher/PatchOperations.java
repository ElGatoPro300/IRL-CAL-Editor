package elgatopro300.irlcal.bbs.client.patcher;

import elgatopro300.irlcal.core.patcher.IrlPatch;
import elgatopro300.irlcal.core.patcher.IrlPatchApplier;
import elgatopro300.irlcal.core.patcher.IrlPatchParser;
import elgatopro300.irlcal.core.patcher.PatchResult;
import elgatopro300.irlcal.core.patcher.Shaderpacks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Non-UI patch operations; Core retains parsing and patch application semantics. */
public final class PatchOperations
{
    public IrlPatch read(Path patch) throws IOException, IrlPatchParser.ParseException
    {
        return IrlPatchParser.parse(Files.readString(patch, StandardCharsets.UTF_8));
    }

    public PatchResult validate(String pack, IrlPatch patch)
    {
        return IrlPatchApplier.validate(Shaderpacks.packPath(pack), patch);
    }

    public PatchResult apply(String pack, String output, IrlPatch patch)
    {
        return IrlPatchApplier.apply(Shaderpacks.packPath(pack), Shaderpacks.dir().resolve(output), patch);
    }
}
