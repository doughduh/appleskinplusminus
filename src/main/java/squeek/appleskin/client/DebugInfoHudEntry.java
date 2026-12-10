package squeek.appleskin.client;

import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
/*import net.minecraft.client.gui.components.debug.DebugGroup;
*///?}
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import squeek.appleskin.helpers.ExhaustionHelper;
import squeek.appleskin.helpers.FoodHelper;

public class DebugInfoHudEntry implements DebugScreenEntry {
    public static final Identifier ENTRY_ID = Identifier.fromNamespaceAndPath("appleskin", "food_stats");
    //? if >=26.4 {
    /*private static final DebugGroup SECTION = DebugGroup.Builder.titled("AppleSkin").build();
    *///?} else {
    private static final Identifier SECTION = Identifier.fromNamespaceAndPath("appleskin", "debug_info");
    //?}
    private static final DecimalFormat saturationDF = new DecimalFormat("#.##");
    private static final DecimalFormat exhaustionValDF = new DecimalFormat("0.00");
    private static final DecimalFormat exhaustionMaxDF = new DecimalFormat("#.##");

    public void display(DebugScreenDisplayer lines, @Nullable Level world, @Nullable LevelChunk clientChunk, @Nullable LevelChunk chunk) {
        if (world != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null) {
                return;
            }

            FoodData stats = mc.player.getFoodData();
            if (stats == null) {
                return;
            }

            float curExhaustion = ExhaustionHelper.getExhaustion(mc.player);
            float maxExhaustion = FoodHelper.MAX_EXHAUSTION;
            lines.addToGroup(
                SECTION,
                "hunger: "
                    + stats.getFoodLevel()
                    + ", sat: "
                    + saturationDF.format(stats.getSaturationLevel())
                    + ", exh: "
                    + exhaustionValDF.format(curExhaustion)
                    + "/"
                    + exhaustionMaxDF.format(maxExhaustion)
            );
        }
    }
}
