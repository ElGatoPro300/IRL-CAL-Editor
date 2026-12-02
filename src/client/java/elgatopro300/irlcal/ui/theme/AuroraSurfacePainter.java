package elgatopro300.irlcal.ui.theme;

import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UITheme;

/**
 * Renders the BBS CML 3.0 frosted Aurora glass surface when {@link EditorSettings#surfaceBlur}
 * is enabled: dark translucent obsidian base with soft animated primary/secondary light pockets
 * and subtle cursor-proximity illumination, 100% compatible across all Minecraft versions.
 */
public final class AuroraSurfacePainter
{
    private static final int GRID_X = 12;
    private static final int GRID_Y = 8;

    private final int[][] primaryAlphas = new int[GRID_Y + 1][GRID_X + 1];
    private final int[][] secondaryAlphas = new int[GRID_Y + 1][GRID_X + 1];

    public void render(UIContext ctx, int x, int y, int w, int h)
    {
        if (w <= 0 || h <= 0)
        {
            return;
        }

        /* Translucent dark frosted glass base */
        ctx.batcher.box(x, y, x + w, y + h, 0xD20B0E14);

        boolean animated = !EditorSettings.INSTANCE.simplifyAnimations;
        double time = animated ? (System.currentTimeMillis() * 0.00045D) : 0D;
        int primaryRgb = EditorSettings.INSTANCE.primaryColor & 0x00FFFFFF;
        int secondaryRgb = EditorSettings.INSTANCE.secondaryColor & 0x00FFFFFF;
        float cellW = (float) w / (float) GRID_X;
        float cellH = (float) h / (float) GRID_Y;

        for (int gy = 0; gy <= GRID_Y; gy++)
        {
            float py = y + gy * cellH;
            double ny = (double) gy / (double) GRID_Y;

            for (int gx = 0; gx <= GRID_X; gx++)
            {
                float px = x + gx * cellW;
                double nx = (double) gx / (double) GRID_X;
                double mouseBoost = this.computeMouseGlow(px, py, ctx.mouseX, ctx.mouseY);

                double wave1 = Math.sin(nx * 3.1D + time) * Math.cos(ny * 2.4D - time * 0.7D);
                double wave2 = Math.cos((nx - ny) * 2.6D + time * 0.85D);
                double pVal = Math.max(0D, (wave1 * 0.55D + 0.45D) * 0.30D + mouseBoost * 0.24D - 0.14D);
                double sVal = Math.max(0D, (wave2 * 0.55D + 0.45D) * 0.26D + mouseBoost * 0.16D - 0.16D);

                this.primaryAlphas[gy][gx] = Math.min(82, (int) (pVal * 255D));
                this.secondaryAlphas[gy][gx] = Math.min(72, (int) (sVal * 255D));
            }
        }

        for (int gy = 0; gy < GRID_Y; gy++)
        {
            float cy = y + gy * cellH;

            for (int gx = 0; gx < GRID_X; gx++)
            {
                float cx = x + gx * cellW;

                this.drawCell(ctx, cx, cy, cellW, cellH, primaryRgb, this.primaryAlphas, gx, gy);
                this.drawCell(ctx, cx, cy, cellW, cellH, secondaryRgb, this.secondaryAlphas, gx, gy);
            }
        }

        /* Subtle top-to-bottom glass sheen */
        ctx.batcher.gradientV(x, y, x + w, y + Math.min(28, h), 0x16FFFFFF, 0x00FFFFFF);
        ctx.batcher.outline(x, y, x + w, y + h, UITheme.glassOutline(), 1);
    }

    private void drawCell(
        UIContext ctx,
        float cx,
        float cy,
        float cw,
        float ch,
        int rgb,
        int[][] alphas,
        int gx,
        int gy
    )
    {
        int a00 = alphas[gy][gx];
        int a10 = alphas[gy][gx + 1];
        int a01 = alphas[gy + 1][gx];
        int a11 = alphas[gy + 1][gx + 1];

        if ((a00 | a10 | a01 | a11) == 0)
        {
            return;
        }

        ctx.batcher.box(
            cx,
            cy,
            cw,
            ch,
            (a00 << 24) | rgb,
            (a10 << 24) | rgb,
            (a01 << 24) | rgb,
            (a11 << 24) | rgb
        );
    }

    private double computeMouseGlow(float px, float py, int mouseX, int mouseY)
    {
        float dx = px - mouseX;
        float dy = py - mouseY;
        float distSq = dx * dx + dy * dy;
        float radius = 96F;

        if (distSq >= radius * radius)
        {
            return 0D;
        }

        double norm = Math.sqrt(distSq) / radius;
        double f = 1D - norm;

        return f * f * (3D - 2D * f);
    }
}
