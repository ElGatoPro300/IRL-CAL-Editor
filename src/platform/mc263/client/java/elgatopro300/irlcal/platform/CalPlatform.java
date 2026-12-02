package elgatopro300.irlcal.platform;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.backend.opengl.GlTexture;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.sdl.SDLMouse;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Minecraft 26.3 client UI, texture, input, and lifecycle adapter for CAL.
 */
public final class CalPlatform
{
    private static final AtomicInteger TEXTURE_SEQ = new AtomicInteger();
    private static final Map<String, KeyMapping.Category> CATEGORIES = new HashMap<>();

    private CalPlatform()
    {}

    public static KeyMapping registerKeyBinding(String translationKey, int glfwKey, String legacyCategory, String modernCatPath)
    {
        KeyMapping.Category category = CATEGORIES.computeIfAbsent(modernCatPath, path ->
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("cal", path)));
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(translationKey, InputConstants.Type.KEYBOARD, glfwKey, category));
    }

    public static boolean isOpaqueFullCube(BlockState state, ClientLevel world, BlockPos pos)
    {
        return state.isSolidRender();
    }

    public static List<Block> dyedCandles()
    {
        return Blocks.DYED_CANDLE.asList();
    }

    public static int redstonePower(BlockState state)
    {
        return state.is(Blocks.REDSTONE_WIRE) ? state.getValue(RedstoneWireBlock.POWER) : -1;
    }

    public static String localizedKeyName(int key)
    {
        try
        {
            String name = InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();
            if (name != null && !name.isEmpty() && !name.contains("key.keyboard"))
            {
                return name;
            }
        }
        catch (Throwable ignored)
        {}
        return null;
    }

    public static float lastFrameDuration()
    {
        return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaTicks();
    }

    public static boolean hasControlDown()
    {
        return Minecraft.getInstance().hasControlDown();
    }

    public static boolean hasShiftDown()
    {
        return Minecraft.getInstance().hasShiftDown();
    }

    public static int scaledWidth()
    {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int scaledHeight()
    {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public static double scaleFactor()
    {
        return Minecraft.getInstance().getWindow().getGuiScale();
    }

    public static long windowHandle()
    {
        return Minecraft.getInstance().getWindow().handle();
    }

    public static double mouseY()
    {
        return Minecraft.getInstance().mouseHandler.ypos();
    }

    public static void setCursorPos(double x, double y)
    {
        SDLMouse.SDL_WarpMouseInWindow(windowHandle(), (float) x, (float) y);
    }

    public static int textWidth(String s)
    {
        return Minecraft.getInstance().font.width(s);
    }

    public static int fontHeight()
    {
        return Minecraft.getInstance().font.lineHeight;
    }

    public static void openFile(File file)
    {
        if (file == null)
        {
            return;
        }
        try
        {
            String path = file.getAbsolutePath();
            Util.OS os = Util.getPlatform();
            if (os == Util.OS.WINDOWS)
            {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", path).start();
            }
            else if (os == Util.OS.OSX)
            {
                new ProcessBuilder("open", path).start();
            }
            else
            {
                new ProcessBuilder("xdg-open", path).start();
            }
        }
        catch (IOException ignored)
        {}
    }

    public static void setScreen(Screen screen)
    {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    public static void closeCurrentScreen()
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() != null)
        {
            mc.gui.screen().onClose();
        }
    }

    public static void clearScreen()
    {
        Minecraft.getInstance().gui.setScreen(null);
    }

    public static void applyGuiScale(int scale)
    {
        Minecraft mc = Minecraft.getInstance();
        mc.options.guiScale().set(scale);
        mc.resizeGui();
    }

    public static void actionBarTranslatable(String key, Object... args)
    {
        Minecraft.getInstance().gui.chatListener().handleOverlay(Component.translatable(key, args));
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
            DynamicTexture tex = new DynamicTexture(() -> "cal_dynamic", image);
            Identifier id = Identifier.fromNamespaceAndPath("cal", "dyn_" + TEXTURE_SEQ.incrementAndGet());
            Minecraft.getInstance().getTextureManager().register(id, tex);
            int glId = ((GlTexture) tex.getTexture()).glId();
            return new Object[] { tex, glId, w, h, id };
        }
        catch (IOException e)
        {
            throw new RuntimeException("Failed to read texture stream", e);
        }
    }

    public static void bindTextureId(int id, boolean nearest)
    {
        GlStateManager._activeTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        int filter = nearest ? GL11.GL_NEAREST : GL11.GL_LINEAR;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
    }

    public static void deleteTexture(Object handle, Object key)
    {
        RenderSystem.assertOnRenderThread();
        if (key instanceof Identifier id)
        {
            Minecraft.getInstance().getTextureManager().release(id);
        }
        else if (handle instanceof DynamicTexture tex)
        {
            tex.close();
        }
    }

    public static void box(Object ctxObj, float x, float y, float w, float h, int color1, int color2, int color3, int color4)
    {
        GuiGraphicsExtractor ctx = (GuiGraphicsExtractor) ctxObj;
        int x1 = Math.round(x);
        int y1 = Math.round(y);
        int x2 = Math.round(x + w);
        int y2 = Math.round(y + h);
        if (x2 <= x1 || y2 <= y1)
        {
            return;
        }
        if (color1 == color2 && color2 == color3 && color3 == color4)
        {
            ctx.fill(x1, y1, x2, y2, color1);
            return;
        }
        if (color1 == color2 && color3 == color4)
        {
            ctx.fillGradient(x1, y1, x2, y2, color1, color3);
            return;
        }
        int span = x2 - x1;
        for (int i = 0; i < span; i++)
        {
            float t = span == 1 ? 0F : (float) i / (span - 1);
            int top = lerpArgb(color1, color2, t);
            int bottom = lerpArgb(color3, color4, t);
            ctx.fillGradient(x1 + i, y1, x1 + i + 1, y2, top, bottom);
        }
    }

    public static void texturedRect(Object ctxObj, Object texHandle, Object texKey, int glId, int texWidth, int texHeight, boolean nearest, int texX, int texY, int texW, int texH, float x, float y, int color)
    {
        if (!(texKey instanceof Identifier id))
        {
            return;
        }
        bindTextureId(glId, nearest);
        GuiGraphicsExtractor ctx = (GuiGraphicsExtractor) ctxObj;
        ctx.blit(RenderPipelines.GUI_TEXTURED, id, Math.round(x), Math.round(y), (float) texX, (float) texY, texW, texH, texWidth, texHeight, color);
    }

    public static void text(Object ctxObj, String s, float x, float y, int color, boolean shadow)
    {
        GuiGraphicsExtractor ctx = (GuiGraphicsExtractor) ctxObj;
        ctx.text(Minecraft.getInstance().font, s, (int) x, (int) y, color, shadow);
    }

    public static void clip(Object ctxObj, int x, int y, int w, int h)
    {
        ((GuiGraphicsExtractor) ctxObj).enableScissor(x, y, x + w, y + h);
    }

    public static void unclip(Object ctxObj)
    {
        ((GuiGraphicsExtractor) ctxObj).disableScissor();
    }

    public static void pushScaleCentered(Object ctxObj, float cx, float cy, float scale)
    {
        GuiGraphicsExtractor ctx = (GuiGraphicsExtractor) ctxObj;
        ctx.pose().pushMatrix();
        ctx.pose().translate(cx, cy);
        ctx.pose().scale(scale, scale);
        ctx.pose().translate(-cx, -cy);
    }

    public static void popTransform(Object ctxObj)
    {
        ((GuiGraphicsExtractor) ctxObj).pose().popMatrix();
    }

    /** Captures and restores editor camera/player/HUD options cleanly across MC versions. */
    public static EditorSessionBackup enterEditorSession(int configuredGuiScale)
    {
        Minecraft mc = Minecraft.getInstance();
        EditorSessionBackup backup = new EditorSessionBackup();

        if (mc.player != null)
        {
            backup.noClip = mc.player.noPhysics;
            backup.x = mc.player.getX();
            backup.y = mc.player.getY();
            backup.z = mc.player.getZ();
            backup.yaw = mc.player.getYRot();
            backup.pitch = mc.player.getXRot();
        }

        backup.perspective = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        backup.hudHidden = mc.gui.hud.isHidden();
        if (!backup.hudHidden)
        {
            mc.gui.hud.toggle();
        }
        backup.guiScale = mc.options.guiScale().get();

        if (backup.guiScale != configuredGuiScale)
        {
            mc.options.guiScale().set(configuredGuiScale);
            mc.resizeGui();
        }
        return backup;
    }

    public static int leaveEditorSession(EditorSessionBackup backup)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null)
        {
            mc.player.noPhysics = backup.noClip;
            mc.player.setYRot(backup.yaw);
            mc.player.setXRot(backup.pitch);
            mc.player.yHeadRot = backup.yaw;
            mc.player.yBodyRot = backup.yaw;
            mc.player.setPos(backup.x, backup.y, backup.z);
            mc.player.setDeltaMovement(0D, 0D, 0D);
        }

        if (mc.gui.hud.isHidden() != backup.hudHidden)
        {
            mc.gui.hud.toggle();
        }

        if (backup.perspective != null)
        {
            mc.options.setCameraType((CameraType) backup.perspective);
        }

        int currentGuiScale = mc.options.guiScale().get();

        if (currentGuiScale != backup.guiScale)
        {
            mc.options.guiScale().set(backup.guiScale);
            mc.resizeGui();
        }
        return currentGuiScale;
    }

    private static int lerpArgb(int a, int b, float t)
    {
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >>> 16) & 0xFF;
        int ag = (a >>> 8) & 0xFF;
        int ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >>> 16) & 0xFF;
        int bg = (b >>> 8) & 0xFF;
        int bb = b & 0xFF;
        int ca = Math.round(aa + (ba - aa) * t);
        int cr = Math.round(ar + (br - ar) * t);
        int cg = Math.round(ag + (bg - ag) * t);
        int cb = Math.round(ab + (bb - ab) * t);
        return (ca << 24) | (cr << 16) | (cg << 8) | cb;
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
