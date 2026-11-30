package elgatopro300.irlcal.graphics;

import org.joml.Matrix4f;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.util.Arrays;

/**
 * Version-independent OpenGL 3.3 Core renderer for 3D gizmo passes and wire light guides.
 * Isolates all 3D editor geometry from Minecraft's shifting BufferBuilder/ShaderProgram APIs.
 */
public final class CalGlDraw
{
    private static final String COLOR_VERT = """
        #version 330 core
        layout(location = 0) in vec3 aPos;
        layout(location = 1) in vec4 aColor;
        uniform mat4 uMvp;
        out vec4 vColor;
        void main()
        {
            vColor = aColor;
            gl_Position = uMvp * vec4(aPos, 1.0);
        }
        """;

    private static final String COLOR_FRAG = """
        #version 330 core
        in vec4 vColor;
        uniform vec4 uTint;
        out vec4 fragColor;
        void main()
        {
            fragColor = vColor * uTint;
        }
        """;

    private static final String TEX_VERT = """
        #version 330 core
        layout(location = 0) in vec3 aPos;
        layout(location = 1) in vec2 aUv;
        layout(location = 2) in vec4 aColor;
        uniform mat4 uMvp;
        out vec2 vUv;
        out vec4 vColor;
        void main()
        {
            vUv = aUv;
            vColor = aColor;
            gl_Position = uMvp * vec4(aPos, 1.0);
        }
        """;

    private static final String TEX_FRAG = """
        #version 330 core
        in vec2 vUv;
        in vec4 vColor;
        uniform sampler2D uTex;
        out vec4 fragColor;
        void main()
        {
            fragColor = texture(uTex, vUv) * vColor;
        }
        """;

    private static boolean initialized;
    private static int colorProgram;
    private static int colorMvpLoc;
    private static int colorTintLoc;
    private static int texProgram;
    private static int texMvpLoc;
    private static int texSamplerLoc;
    private static int streamVao;
    private static int streamVbo;
    private static final float[] MVP_BUF = new float[16];

    private CalGlDraw()
    {}

    /** Starts an expandable immediate buffer for position+color vertices. */
    public static ColorBuffer beginColor()
    {
        return new ColorBuffer();
    }

    /** Starts an expandable immediate buffer for position+uv+color vertices. */
    public static TexBuffer beginTextured()
    {
        return new TexBuffer();
    }

    private static void ensureInit()
    {
        if (initialized)
        {
            return;
        }

        colorProgram = compileProgram(COLOR_VERT, COLOR_FRAG);
        colorMvpLoc = GL20.glGetUniformLocation(colorProgram, "uMvp");
        colorTintLoc = GL20.glGetUniformLocation(colorProgram, "uTint");

        texProgram = compileProgram(TEX_VERT, TEX_FRAG);
        texMvpLoc = GL20.glGetUniformLocation(texProgram, "uMvp");
        texSamplerLoc = GL20.glGetUniformLocation(texProgram, "uTex");

        streamVao = GL30.glGenVertexArrays();
        streamVbo = GL15.glGenBuffers();
        initialized = true;
    }

    private static int compileProgram(String vertSrc, String fragSrc)
    {
        int vert = compileShader(GL20.GL_VERTEX_SHADER, vertSrc);
        int frag = compileShader(GL20.GL_FRAGMENT_SHADER, fragSrc);
        int prog = GL20.glCreateProgram();

        GL20.glAttachShader(prog, vert);
        GL20.glAttachShader(prog, frag);
        GL20.glLinkProgram(prog);
        GL20.glDeleteShader(vert);
        GL20.glDeleteShader(frag);

        if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL11.GL_FALSE)
        {
            String log = GL20.glGetProgramInfoLog(prog);
            GL20.glDeleteProgram(prog);
            throw new IllegalStateException("CalGlDraw shader link failed: " + log);
        }

        return prog;
    }

    private static int compileShader(int type, String src)
    {
        int shader = GL20.glCreateShader(type);

        GL20.glShaderSource(shader, src);
        GL20.glCompileShader(shader);

        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE)
        {
            String log = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException("CalGlDraw shader compile failed: " + log);
        }

        return shader;
    }

    private static void uploadMvp(int loc, Matrix4f modelView, Matrix4f projection)
    {
        Matrix4f mvp = new Matrix4f(projection).mul(modelView);
        mvp.get(MVP_BUF);
        GL20.glUniformMatrix4fv(loc, false, MVP_BUF);
    }

    private static void setupColorLayout()
    {
        int stride = 7 * Float.BYTES;
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, stride, 0L);
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(1, 4, GL11.GL_FLOAT, false, stride, 3L * Float.BYTES);
    }

    private static void setupTexLayout()
    {
        int stride = 9 * Float.BYTES;
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, stride, 0L);
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, stride, 3L * Float.BYTES);
        GL20.glEnableVertexAttribArray(2);
        GL20.glVertexAttribPointer(2, 4, GL11.GL_FLOAT, false, stride, 5L * Float.BYTES);
    }

    /** Dynamic CPU vertex buffer for colored 3D primitives (7 floats per vertex: xyz + rgba). */
    public static final class ColorBuffer
    {
        private float[] data = new float[256 * 7];
        private int count;

        /** Appends a transformed position + RGBA vertex. */
        public void vertex(Matrix4f mat, float x, float y, float z, float r, float g, float b, float a)
        {
            float tx = mat.m00() * x + mat.m10() * y + mat.m20() * z + mat.m30();
            float ty = mat.m01() * x + mat.m11() * y + mat.m21() * z + mat.m31();
            float tz = mat.m02() * x + mat.m12() * y + mat.m22() * z + mat.m32();
            int needed = (this.count + 1) * 7;

            if (needed > this.data.length)
            {
                this.data = Arrays.copyOf(this.data, Math.max(needed, this.data.length * 2));
            }

            int off = this.count * 7;
            this.data[off] = tx;
            this.data[off + 1] = ty;
            this.data[off + 2] = tz;
            this.data[off + 3] = r;
            this.data[off + 4] = g;
            this.data[off + 5] = b;
            this.data[off + 6] = a;
            this.count++;
        }

        public boolean isEmpty()
        {
            return this.count == 0;
        }

        /** Draws immediately with a unit modelView (vertices already transformed) and tint. */
        public void draw(int glMode, Matrix4f projection, float tr, float tg, float tb, float ta)
        {
            if (this.count == 0)
            {
                return;
            }

            ensureInit();
            int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
            int prevVbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);

            GL20.glUseProgram(colorProgram);
            projection.get(MVP_BUF);
            GL20.glUniformMatrix4fv(colorMvpLoc, false, MVP_BUF);
            GL20.glUniform4f(colorTintLoc, tr, tg, tb, ta);

            GL30.glBindVertexArray(streamVao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, streamVbo);

            try (MemoryStack stack = MemoryStack.stackPush())
            {
                int floats = this.count * 7;
                if (floats * Float.BYTES <= 65536)
                {
                    FloatBuffer fb = stack.mallocFloat(floats);
                    fb.put(this.data, 0, floats).flip();
                    GL15.glBufferData(GL15.GL_ARRAY_BUFFER, fb, GL15.GL_STREAM_DRAW);
                }
                else
                {
                    float[] slice = Arrays.copyOf(this.data, floats);
                    GL15.glBufferData(GL15.GL_ARRAY_BUFFER, slice, GL15.GL_STREAM_DRAW);
                }
            }

            setupColorLayout();
            GL11.glDrawArrays(glMode, 0, this.count);

            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, prevVbo);
            GL30.glBindVertexArray(prevVao);
            GL20.glUseProgram(prevProg);
        }

        /** Uploads all buffered vertices into a persistent VBO mesh. */
        public Mesh toMesh(int glMode)
        {
            ensureInit();
            int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
            int prevVbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);

            int vao = GL30.glGenVertexArrays();
            int vbo = GL15.glGenBuffers();

            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
            float[] slice = Arrays.copyOf(this.data, this.count * 7);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, slice, GL15.GL_STATIC_DRAW);
            setupColorLayout();

            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, prevVbo);
            GL30.glBindVertexArray(prevVao);

            return new Mesh(vao, vbo, glMode, this.count);
        }
    }

    /** Dynamic CPU vertex buffer for textured 3D quads (9 floats per vertex: xyz + uv + rgba). */
    public static final class TexBuffer
    {
        private float[] data = new float[64 * 9];
        private int count;

        /** Appends a transformed position + UV + packed ARGB color vertex. */
        public void vertex(Matrix4f mat, float x, float y, float z, float u, float v, int argb)
        {
            float a = ((argb >>> 24) & 0xFF) / 255F;
            float r = ((argb >>> 16) & 0xFF) / 255F;
            float g = ((argb >>> 8) & 0xFF) / 255F;
            float b = (argb & 0xFF) / 255F;
            this.vertex(mat, x, y, z, u, v, r, g, b, a);
        }

        /** Appends a transformed position + UV + RGBA vertex. */
        public void vertex(Matrix4f mat, float x, float y, float z, float u, float v, float r, float g, float b, float a)
        {
            float tx = mat.m00() * x + mat.m10() * y + mat.m20() * z + mat.m30();
            float ty = mat.m01() * x + mat.m11() * y + mat.m21() * z + mat.m31();
            float tz = mat.m02() * x + mat.m12() * y + mat.m22() * z + mat.m32();
            int needed = (this.count + 1) * 9;

            if (needed > this.data.length)
            {
                this.data = Arrays.copyOf(this.data, Math.max(needed, this.data.length * 2));
            }

            int off = this.count * 9;
            this.data[off] = tx;
            this.data[off + 1] = ty;
            this.data[off + 2] = tz;
            this.data[off + 3] = u;
            this.data[off + 4] = v;
            this.data[off + 5] = r;
            this.data[off + 6] = g;
            this.data[off + 7] = b;
            this.data[off + 8] = a;
            this.count++;
        }

        /** Draws immediately with a 2D texture bound on unit 0. */
        public void draw(int glMode, Matrix4f projection, int textureId)
        {
            if (this.count == 0)
            {
                return;
            }

            ensureInit();
            int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
            int prevVbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
            int prevActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);

            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

            GL20.glUseProgram(texProgram);
            projection.get(MVP_BUF);
            GL20.glUniformMatrix4fv(texMvpLoc, false, MVP_BUF);
            GL20.glUniform1i(texSamplerLoc, 0);

            GL30.glBindVertexArray(streamVao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, streamVbo);
            float[] slice = Arrays.copyOf(this.data, this.count * 9);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, slice, GL15.GL_STREAM_DRAW);
            setupTexLayout();
            GL11.glDrawArrays(glMode, 0, this.count);

            GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
            GL13.glActiveTexture(prevActive);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, prevVbo);
            GL30.glBindVertexArray(prevVao);
            GL20.glUseProgram(prevProg);
        }
    }

    /** Cached GPU VBO mesh for static or infrequently updated gizmo geometry. */
    public static final class Mesh implements AutoCloseable
    {
        private int vao;
        private int vbo;
        private final int glMode;
        private final int vertexCount;

        private Mesh(int vao, int vbo, int glMode, int vertexCount)
        {
            this.vao = vao;
            this.vbo = vbo;
            this.glMode = glMode;
            this.vertexCount = vertexCount;
        }

        /** Draws the cached mesh with explicit model-view, projection, and RGBA tint. */
        public void draw(Matrix4f modelView, Matrix4f projection, float tr, float tg, float tb, float ta)
        {
            if (this.vao == 0 || this.vertexCount == 0)
            {
                return;
            }

            ensureInit();
            int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            int prevVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);

            GL20.glUseProgram(colorProgram);
            uploadMvp(colorMvpLoc, modelView, projection);
            GL20.glUniform4f(colorTintLoc, tr, tg, tb, ta);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawArrays(this.glMode, 0, this.vertexCount);

            GL30.glBindVertexArray(prevVao);
            GL20.glUseProgram(prevProg);
        }

        @Override
        public void close()
        {
            if (this.vao != 0)
            {
                GL30.glDeleteVertexArrays(this.vao);
                this.vao = 0;
            }
            if (this.vbo != 0)
            {
                GL15.glDeleteBuffers(this.vbo);
                this.vbo = 0;
            }
        }
    }
}
