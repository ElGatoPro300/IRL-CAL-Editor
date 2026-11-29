package elgatopro300.cal_lights.gizmo;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

import org.joml.Matrix4f;

/**
 * Low-level 3D mesh primitive builder (cones, spheres, torus arcs, boxes, quads) for the gizmo renderer.
 */
public final class GizmoMeshPrimitives
{
    private final float[] scratchCosU = new float[65];
    private final float[] scratchSinU = new float[65];
    private final float[] scratchCosV = new float[25];
    private final float[] scratchSinV = new float[25];

    public void cone(
        BufferBuilder builder,
        MatrixStack stack,
        float apexX,
        float apexY,
        float apexZ,
        float baseX,
        float baseY,
        float baseZ,
        float radius,
        int segments,
        float r,
        float g,
        float b,
        float a
    )
    {
        Matrix4f mat = stack.peek().getPositionMatrix();
        float dx = baseX - apexX;
        float dy = baseY - apexY;
        float dz = baseZ - apexZ;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (len < 1.0E-6F)
        {
            return;
        }

        dx /= len;
        dy /= len;
        dz /= len;

        float upx = 0F;
        float upy = 1F;
        float upz = 0F;

        if (Math.abs(dy) > 0.99F)
        {
            upx = 1F;
            upy = 0F;
        }

        float rx = dy * upz - dz * upy;
        float ry = dz * upx - dx * upz;
        float rz = dx * upy - dy * upx;
        float rl = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);

        rx /= rl;
        ry /= rl;
        rz /= rl;

        float ux = ry * dz - rz * dy;
        float uy = rz * dx - rx * dz;
        float uz = rx * dy - ry * dx;

        for (int i = 0; i < segments; i++)
        {
            double ang = Math.PI * 2D * i / segments;

            this.scratchCosU[i] = (float) Math.cos(ang);
            this.scratchSinU[i] = (float) Math.sin(ang);
        }

        for (int i = 0; i < segments; i++)
        {
            int i2 = (i + 1) % segments;
            float c1 = this.scratchCosU[i];
            float s1 = this.scratchSinU[i];
            float c2 = this.scratchCosU[i2];
            float s2 = this.scratchSinU[i2];

            float x1 = baseX + (rx * c1 + ux * s1) * radius;
            float y1 = baseY + (ry * c1 + uy * s1) * radius;
            float z1 = baseZ + (rz * c1 + uz * s1) * radius;
            float x2 = baseX + (rx * c2 + ux * s2) * radius;
            float y2 = baseY + (ry * c2 + uy * s2) * radius;
            float z2 = baseZ + (rz * c2 + uz * s2) * radius;

            builder.vertex(mat, apexX, apexY, apexZ).color(r, g, b, a);
            builder.vertex(mat, x1, y1, z1).color(r, g, b, a);
            builder.vertex(mat, x2, y2, z2).color(r, g, b, a);

            builder.vertex(mat, x1, y1, z1).color(r, g, b, a);
            builder.vertex(mat, baseX, baseY, baseZ).color(r, g, b, a);
            builder.vertex(mat, x2, y2, z2).color(r, g, b, a);
        }
    }

    public void sphere(
        BufferBuilder builder,
        MatrixStack stack,
        float radius,
        int rings,
        int sectors,
        float r,
        float g,
        float b,
        float a
    )
    {
        Matrix4f mat = stack.peek().getPositionMatrix();

        for (int i = 0; i <= rings; i++)
        {
            double v = Math.PI * i / rings;

            this.scratchSinV[i] = (float) Math.sin(v);
            this.scratchCosV[i] = (float) Math.cos(v);
        }

        for (int j = 0; j <= sectors; j++)
        {
            double u = Math.PI * 2D * j / sectors;

            this.scratchSinU[j] = (float) Math.sin(u);
            this.scratchCosU[j] = (float) Math.cos(u);
        }

        for (int i = 0; i < rings; i++)
        {
            float sv1 = this.scratchSinV[i];
            float cv1 = this.scratchCosV[i];
            float sv2 = this.scratchSinV[i + 1];
            float cv2 = this.scratchCosV[i + 1];

            for (int j = 0; j < sectors; j++)
            {
                float cu1 = this.scratchCosU[j];
                float su1 = this.scratchSinU[j];
                float cu2 = this.scratchCosU[j + 1];
                float su2 = this.scratchSinU[j + 1];

                float x11 = sv1 * cu1 * radius;
                float y11 = cv1 * radius;
                float z11 = sv1 * su1 * radius;
                float x12 = sv2 * cu1 * radius;
                float y12 = cv2 * radius;
                float z12 = sv2 * su1 * radius;
                float x21 = sv1 * cu2 * radius;
                float z21 = sv1 * su2 * radius;
                float x22 = sv2 * cu2 * radius;
                float z22 = sv2 * su2 * radius;

                builder.vertex(mat, x11, y11, z11).color(r, g, b, a);
                builder.vertex(mat, x12, y12, z12).color(r, g, b, a);
                builder.vertex(mat, x22, y12, z22).color(r, g, b, a);

                builder.vertex(mat, x11, y11, z11).color(r, g, b, a);
                builder.vertex(mat, x22, y12, z22).color(r, g, b, a);
                builder.vertex(mat, x21, y11, z21).color(r, g, b, a);
            }
        }
    }

    public void arc3D(
        BufferBuilder builder,
        MatrixStack stack,
        LightGizmo.Axis axis,
        float radius,
        float thickness,
        float r,
        float g,
        float b,
        float startDeg,
        float sweepDeg
    )
    {
        float absSweep = Math.abs(sweepDeg);

        if (absSweep < 0.01F || thickness <= 0F || radius <= 0F)
        {
            return;
        }

        int segU = Math.min(Math.max(12, Math.round(64F * absSweep / 360F)), this.scratchCosU.length - 1);
        int segV = Math.min(10, this.scratchCosV.length - 1);
        double u0 = Math.toRadians(startDeg);
        double uStep = Math.toRadians(sweepDeg / (double) segU);
        double vStep = Math.PI * 2D / (double) segV;

        stack.push();

        if (axis == LightGizmo.Axis.X)
        {
            stack.multiply(RotationAxis.POSITIVE_Z.rotation((float) (Math.PI / 2F)));
        }

        if (axis == LightGizmo.Axis.Z)
        {
            stack.multiply(RotationAxis.NEGATIVE_X.rotation((float) (Math.PI / 2F)));
        }

        float tubeR = thickness * 0.5F;
        Matrix4f mat = stack.peek().getPositionMatrix();

        for (int iv = 0; iv <= segV; iv++)
        {
            double v = vStep * iv;

            this.scratchCosV[iv] = (float) Math.cos(v);
            this.scratchSinV[iv] = (float) Math.sin(v);
        }

        for (int iu = 0; iu <= segU; iu++)
        {
            double u = u0 + uStep * iu;

            this.scratchCosU[iu] = (float) Math.cos(u);
            this.scratchSinU[iu] = (float) Math.sin(u);
        }

        for (int iu = 0; iu < segU; iu++)
        {
            float cu1 = this.scratchCosU[iu];
            float su1 = this.scratchSinU[iu];
            float cu2 = this.scratchCosU[iu + 1];
            float su2 = this.scratchSinU[iu + 1];

            for (int iv = 0; iv < segV; iv++)
            {
                float ring1 = radius + tubeR * this.scratchCosV[iv];
                float ring2 = radius + tubeR * this.scratchCosV[iv + 1];
                float y1 = tubeR * this.scratchSinV[iv];
                float y2 = tubeR * this.scratchSinV[iv + 1];

                float x11 = ring1 * cu1;
                float z11 = ring1 * su1;
                float x12 = ring2 * cu1;
                float z12 = ring2 * su1;
                float x21 = ring1 * cu2;
                float z21 = ring1 * su2;
                float x22 = ring2 * cu2;
                float z22 = ring2 * su2;

                builder.vertex(mat, x11, y1, z11).color(r, g, b, 1F);
                builder.vertex(mat, x12, y2, z12).color(r, g, b, 1F);
                builder.vertex(mat, x22, y2, z22).color(r, g, b, 1F);

                builder.vertex(mat, x11, y1, z11).color(r, g, b, 1F);
                builder.vertex(mat, x22, y2, z22).color(r, g, b, 1F);
                builder.vertex(mat, x21, y1, z21).color(r, g, b, 1F);
            }
        }

        stack.pop();
    }

    public void fillBoxTo(
        BufferBuilder builder,
        MatrixStack stack,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float thickness,
        float r,
        float g,
        float b,
        float a
    )
    {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float pitch = (float) Math.toDegrees(Math.asin(-dy / Math.max(0.0001D, distance)));
        float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));

        stack.push();
        stack.translate(x1, y1, z1);
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));

        this.fillBox(builder, stack, -thickness / 2F, -thickness / 2F, 0F, thickness / 2F, thickness / 2F, (float) distance, r, g, b, a);
        stack.pop();
    }

    public void fillBox(
        BufferBuilder builder,
        MatrixStack stack,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float r,
        float g,
        float b,
        float a
    )
    {
        this.fillQuad(builder, stack, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, r, g, b, a);
        this.fillQuad(builder, stack, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, r, g, b, a);
        this.fillQuad(builder, stack, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
        this.fillQuad(builder, stack, x2, y2, z1, x1, y2, z1, x1, y2, z2, x2, y2, z2, r, g, b, a);
        this.fillQuad(builder, stack, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a);
        this.fillQuad(builder, stack, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
    }

    public void fillQuad(
        BufferBuilder builder,
        MatrixStack stack,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float x3,
        float y3,
        float z3,
        float x4,
        float y4,
        float z4,
        float r,
        float g,
        float b,
        float a
    )
    {
        Matrix4f matrix4f = stack.peek().getPositionMatrix();

        builder.vertex(matrix4f, x1, y1, z1).color(r, g, b, a);
        builder.vertex(matrix4f, x2, y2, z2).color(r, g, b, a);
        builder.vertex(matrix4f, x3, y3, z3).color(r, g, b, a);
        builder.vertex(matrix4f, x1, y1, z1).color(r, g, b, a);
        builder.vertex(matrix4f, x3, y3, z3).color(r, g, b, a);
        builder.vertex(matrix4f, x4, y4, z4).color(r, g, b, a);
    }
}
