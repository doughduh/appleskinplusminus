package squeek.appleskin.client;

import java.util.Random;
import java.util.Vector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import squeek.appleskin.api.event.HUDOverlayEvent;
import squeek.appleskin.helpers.ColorHelper;
import squeek.appleskin.helpers.ExhaustionHelper;
import squeek.appleskin.helpers.FoodHelper;
import squeek.appleskin.helpers.TextureHelper;
import squeek.appleskin.util.IntPoint;

public class HUDOverlayHandler {
    //? if >=26.4 {
    /*private static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
    *///?} else {
    private static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;
    //?}
    public static HUDOverlayHandler INSTANCE;
    public final OffsetsCache barOffsets = new OffsetsCache();

    public static void init() {
        INSTANCE = new HUDOverlayHandler();
    }

    public void onPreRenderFood(GuiGraphicsExtractor context, Player player, int top, int right) {
        assert player != null;

        float exhaustion = ExhaustionHelper.getExhaustion(player);
        HUDOverlayEvent.Exhaustion renderEvent = new HUDOverlayEvent.Exhaustion(exhaustion, right, top, context);
        HUDOverlayEvent.Exhaustion.EVENT.invoker().interact(renderEvent);
        if (!renderEvent.isCanceled) {
            this.drawExhaustionOverlay(renderEvent);
        }
    }

    public void onRenderFood(GuiGraphicsExtractor context, Player player, int top, int right) {
        assert player != null;

        Minecraft mc = Minecraft.getInstance();
        FoodData stats = player.getFoodData();
        HUDOverlayEvent.Saturation saturationRenderEvent = new HUDOverlayEvent.Saturation(stats.getSaturationLevel(), right, top, context);
        HUDOverlayEvent.Saturation.EVENT.invoker().interact(saturationRenderEvent);
        if (!saturationRenderEvent.isCanceled) {
            this.drawSaturationOverlay(saturationRenderEvent, mc, mc.gui.hud.getGuiTicks());
        }
    }

    public void drawSaturationOverlay(GuiGraphicsExtractor context, float saturationLevel, Minecraft mc, int right, int top, int guiTicks) {
        if (!(saturationLevel < 0.0F)) {
            int alphaColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 1.0F);
            float modifiedSaturation = Math.max(0.0F, Math.min(saturationLevel, 20.0F));
            int endSaturationBar = (int)Math.ceil(modifiedSaturation / 2.0F);
            int iconSize = 9;
            Vector<IntPoint> foodBarOffsets = this.barOffsets.foodBarOffsets(guiTicks, mc.player);

            for (int i = 0; i < endSaturationBar; i++) {
                IntPoint offset = i < foodBarOffsets.size() ? foodBarOffsets.get(i) : new IntPoint();
                if (offset != null) {
                    int x = right + offset.x;
                    int y = top + offset.y;
                    int u = 0;
                    float effectiveSaturationOfBar = modifiedSaturation / 2.0F - i;
                    if (effectiveSaturationOfBar >= 1.0F) {
                        u = 3 * iconSize;
                    } else if (effectiveSaturationOfBar > 0.5) {
                        u = 2 * iconSize;
                    } else if (effectiveSaturationOfBar > 0.25) {
                        u = 1 * iconSize;
                    }

                    context.blit(TEXTURED, TextureHelper.MOD_ICONS, x, y, u, 0.0F, iconSize, iconSize, 256, 256, alphaColor);
                }
            }
        }
    }

    public void drawExhaustionOverlay(GuiGraphicsExtractor context, float exhaustion, int right, int top) {
        float maxExhaustion = FoodHelper.MAX_EXHAUSTION;
        float ratio = Math.min(1.0F, Math.max(0.0F, exhaustion / maxExhaustion));
        int width = (int)(ratio * 81.0F);
        int height = 9;
        int color = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 0.75F);
        context.blit(TEXTURED, TextureHelper.MOD_ICONS, right - width, top, 81 - width, 18.0F, width, height, 256, 256, color);
    }

    private void drawSaturationOverlay(HUDOverlayEvent.Saturation event, Minecraft mc, int guiTicks) {
        this.drawSaturationOverlay(event.context, event.saturationLevel, mc, event.x, event.y, guiTicks);
    }

    private void drawExhaustionOverlay(HUDOverlayEvent.Exhaustion event) {
        this.drawExhaustionOverlay(event.context, event.exhaustion, event.x, event.y);
    }

    private static class OffsetsCache {
        protected final Vector<IntPoint> foodBarOffsets = new Vector<>();
        public int lastGuiTick = 0;
        protected final Random random = new Random();

        protected void generate(int guiTicks, Player player) {
            FoodData hungerManager = player.getFoodData();
            float saturationLevel = hungerManager.getSaturationLevel();
            int foodLevel = hungerManager.getFoodLevel();
            boolean shouldAnimatedFood = saturationLevel <= 0.0F && guiTicks % (foodLevel * 3 + 1) == 0;
            this.random.setSeed(guiTicks * 312871);
            if (this.foodBarOffsets.size() != 10) {
                this.foodBarOffsets.setSize(10);
            }

            for (int i = 0; i < 10; i++) {
                int x = -(i * 8) - 9;
                int y = 0;
                if (shouldAnimatedFood) {
                    y += this.random.nextInt(3) - 1;
                }

                IntPoint point = this.foodBarOffsets.get(i);
                if (point == null) {
                    point = new IntPoint();
                    this.foodBarOffsets.set(i, point);
                }

                point.x = x;
                point.y = y;
            }
        }

        public Vector<IntPoint> foodBarOffsets(int guiTicks, Player player) {
            if (guiTicks != this.lastGuiTick) {
                this.generate(guiTicks, player);
                this.lastGuiTick = guiTicks;
            }

            return this.foodBarOffsets;
        }
    }
}
