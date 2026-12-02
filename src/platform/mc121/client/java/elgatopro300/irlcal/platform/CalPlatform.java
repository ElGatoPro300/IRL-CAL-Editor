package elgatopro300.irlcal.platform;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Minecraft 1.21.1 client UI, texture, input, and lifecycle adapter for CAL.
 */
public final class CalPlatform
{
    private CalPlatform()
    {}

    public static KeyBinding registerKeyBinding(String translationKey, int glfwKey, String legacyCategory, String modernCatPath)
    {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(translationKey, InputUtil.Type.KEYSYM, glfwKey, legacyCategory));
    }

    public static boolean isOpaqueFullCube(BlockState state, ClientWorld world, BlockPos pos)
    {
        return state.isOpaqueFullCube(world, pos);
    }

    public static List<Block> dyedCandles()
    {
        return List.of(
            Blocks.WHITE_CANDLE, Blocks.ORANGE_CANDLE, Blocks.MAGENTA_CANDLE, Blocks.LIGHT_BLUE_CANDLE,
            Blocks.YELLOW_CANDLE, Blocks.LIME_CANDLE, Blocks.PINK_CANDLE, Blocks.GRAY_CANDLE,
            Blocks.LIGHT_GRAY_CANDLE, Blocks.CYAN_CANDLE, Blocks.PURPLE_CANDLE, Blocks.BLUE_CANDLE,
            Blocks.BROWN_CANDLE, Blocks.GREEN_CANDLE, Blocks.RED_CANDLE, Blocks.BLACK_CANDLE
        );
    }

    public static int redstonePower(BlockState state)
    {
        return state.isOf(Blocks.REDSTONE_WIRE) ? state.get(RedstoneWireBlock.POWER) : -1;
    }

    public static String localizedKeyName(int key)
    {
        try
        {
            String name = InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
            if (name != null && !name.isEmpty() && !name.contains("key.keyboard"))
            {
                return name;
            }
        }
        catch (Throwable ignored)
        {}
        try
        {
            String glfwName = GLFW.glfwGetKeyName(key, 0);
            if (glfwName != null && !glfwName.isEmpty())
            {
                return glfwName.toUpperCase();
            }
        }
        catch (Throwable ignored)
        {}
        return null;
    }

    public static float lastFrameDuration()
    {
        return MinecraftClient.getInstance().getRenderTickCounter().getLastFrameDuration();
    }

    public static boolean hasControlDown()
    {
        return Screen.hasControlDown();
    }

    public static boolean hasShiftDown()
    {
        return Screen.hasShiftDown();
    }

    public static int scaledWidth()
    {
        return MinecraftClient.getInstance().getWindow().getScaledWidth();
    }

    public static int scaledHeight()
    {
        return MinecraftClient.getInstance().getWindow().getScaledHeight();
    }

    public static double scaleFactor()
    {
        return MinecraftClient.getInstance().getWindow().getScaleFactor();
    }

    public static long windowHandle()
    {
        return MinecraftClient.getInstance().getWindow().getHandle();
    }

    public static double mouseY()
    {
        return MinecraftClient.getInstance().mouse.getY();
    }

    public static void setCursorPos(double x, double y)
    {
        GLFW.glfwSetCursorPos(windowHandle(), x, y);
    }

    public static int textWidth(String s)
    {
        return MinecraftClient.getInstance().textRenderer.getWidth(s);
    }

    public static int fontHeight()
    {
        return MinecraftClient.getInstance().textRenderer.fontHeight;
    }

    public static void openFile(File file)
    {
        Util.getOperatingSystem().open(file);
    }

    public static void setScreen(Screen screen)
    {
        MinecraftClient.getInstance().setScreen(screen);
    }

    public static void closeCurrentScreen()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen != null)
        {
            mc.currentScreen.close();
        }
    }

    public static void clearScreen()
    {
        MinecraftClient.getInstance().setScreen(null);
    }

    public static void applyGuiScale(int scale)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.options.getGuiScale().setValue(scale);
        mc.onResolutionChanged();
    }

    public static void actionBarTranslatable(String key, Object... args)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null)
        {
            mc.player.sendMessage(Text.translatable(key, args), true);
        }
    }

    /** Creates an engine-backed UI/billboard texture: [handle, glId, width, height, key]. */
    public static Object[] createTexture(InputStream png, boolean nearest)
    {
        RenderSystem.assertOnRenderThread();
        try
        {
            NativeImage image = NativeImage.read(png);
            int w = image.getWidth();
            int h = image.getHeight();
            NativeImageBackedTexture tex = new NativeImageBackedTexture(image);
            int id = tex.getGlId();
            return new Object[] { tex, id, w, h, null };
        }
        catch (IOException e)
        {
            throw new RuntimeException("Failed to read texture stream", e);
        }
    }

    public static void bindTextureId(int id, boolean nearest)
    {
        RenderSystem.setShaderTexture(0, id);
        int filter = nearest ? GL11.GL_NEAREST : GL11.GL_LINEAR;
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
    }

    public static void deleteTexture(Object handle, Object key)
    {
        RenderSystem.assertOnRenderThread();
        if (handle instanceof NativeImageBackedTexture tex)
        {
            tex.close();
        }
    }

    public static void box(Object ctxObj, float x, float y, float w, float h, int color1, int color2, int color3, int color4)
    {
        DrawContext ctx = (DrawContext) ctxObj;
        Matrix4f matrix4f = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        builder.vertex(matrix4f, x, y, 0).color(color1);
        builder.vertex(matrix4f, x, y + h, 0).color(color3);
        builder.vertex(matrix4f, x + w, y + h, 0).color(color4);
        builder.vertex(matrix4f, x + w, y, 0).color(color2);

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    public static void texturedRect(Object ctxObj, Object texHandle, Object texKey, int glId, int texWidth, int texHeight, boolean nearest, int texX, int texY, int texW, int texH, float x, float y, int color)
    {
        DrawContext ctx = (DrawContext) ctxObj;
        bindTextureId(glId, nearest);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_TEXTURE_COLOR);

        float u1 = texX / (float) texWidth;
        float v1 = texY / (float) texHeight;
        float u2 = (texX + texW) / (float) texWidth;
        float v2 = (texY + texH) / (float) texHeight;
        float x2 = x + texW;
        float y2 = y + texH;

        builder.vertex(matrix, x, y2, 0).texture(u1, v2).color(color);
        builder.vertex(matrix, x2, y2, 0).texture(u2, v2).color(color);
        builder.vertex(matrix, x2, y, 0).texture(u2, v1).color(color);
        builder.vertex(matrix, x, y2, 0).texture(u1, v2).color(color);
        builder.vertex(matrix, x2, y, 0).texture(u2, v1).color(color);
        builder.vertex(matrix, x, y, 0).texture(u1, v1).color(color);

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    public static void text(Object ctxObj, String s, float x, float y, int color, boolean shadow)
    {
        DrawContext ctx = (DrawContext) ctxObj;
        ctx.drawText(MinecraftClient.getInstance().textRenderer, s, (int) x, (int) y, color, shadow);
    }

    public static void clip(Object ctxObj, int x, int y, int w, int h)
    {
        ((DrawContext) ctxObj).enableScissor(x, y, x + w, y + h);
    }

    public static void unclip(Object ctxObj)
    {
        ((DrawContext) ctxObj).disableScissor();
    }

    public static void pushScaleCentered(Object ctxObj, float cx, float cy, float scale)
    {
        DrawContext ctx = (DrawContext) ctxObj;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy, 0F);
        ctx.getMatrices().scale(scale, scale, 1F);
        ctx.getMatrices().translate(-cx, -cy, 0F);
    }

    public static void popTransform(Object ctxObj)
    {
        ((DrawContext) ctxObj).getMatrices().pop();
    }

    /** Captures and restores editor camera/player/HUD options cleanly across MC versions. */
    public static EditorSessionBackup enterEditorSession(int configuredGuiScale)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        EditorSessionBackup backup = new EditorSessionBackup();

        if (mc.player != null)
        {
            backup.noClip = mc.player.noClip;
            backup.x = mc.player.getX();
            backup.y = mc.player.getY();
            backup.z = mc.player.getZ();
            backup.yaw = mc.player.getYaw();
            backup.pitch = mc.player.getPitch();
        }

        backup.perspective = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.FIRST_PERSON);
        backup.hudHidden = mc.options.hudHidden;
        mc.options.hudHidden = true;
        backup.guiScale = mc.options.getGuiScale().getValue();

        if (backup.guiScale != configuredGuiScale)
        {
            mc.options.getGuiScale().setValue(configuredGuiScale);
            mc.onResolutionChanged();
        }
        return backup;
    }

    public static int leaveEditorSession(EditorSessionBackup backup)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            mc.player.noClip = backup.noClip;
            mc.player.setYaw(backup.yaw);
            mc.player.setPitch(backup.pitch);
            mc.player.headYaw = backup.yaw;
            mc.player.bodyYaw = backup.yaw;
            mc.player.setPosition(backup.x, backup.y, backup.z);
            mc.player.setVelocity(0D, 0D, 0D);
        }

        mc.options.hudHidden = backup.hudHidden;

        if (backup.perspective != null)
        {
            mc.options.setPerspective((Perspective) backup.perspective);
        }

        int currentGuiScale = mc.options.getGuiScale().getValue();

        if (currentGuiScale != backup.guiScale)
        {
            mc.options.getGuiScale().setValue(backup.guiScale);
            mc.onResolutionChanged();
        }
        return currentGuiScale;
    }

    public static final class EditorSessionBackup
    {
        boolean noClip;
        boolean hudHidden;
        int guiScale;
        Object perspective;
        double x;
        double y;
        double z;
        float yaw;
        float pitch;
    }
}
