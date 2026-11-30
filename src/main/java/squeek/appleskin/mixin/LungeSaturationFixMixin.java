package squeek.appleskin.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squeek.appleskin.network.ClientSyncHandler;

@Mixin({LivingEntity.class})
public abstract class LungeSaturationFixMixin {
    @Inject(
        method = {"postPiercingAttack"},
        at = {@At("TAIL")}
    )
    private void appleSkin$applyClientSaturationForLunge(CallbackInfo ci) {
        if ((Object)this instanceof LocalPlayer player) {
            if (!ClientSyncHandler.serverSyncsSaturation) {
                if (!player.getAbilities().invulnerable
                    && !player.isPassenger()
                    && !player.isFallFlying()
                    && !player.isInWater()
                    && player.getFoodData().getFoodLevel() >= 7) {
                    ItemStack weapon = player.getMainHandItem();
                    ItemEnchantments enchantments = weapon.getEnchantments();
                    int lungeLevel = 0;

                    for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                        if (((Holder)entry.getKey()).is(Enchantments.LUNGE)) {
                            lungeLevel = entry.getIntValue();
                            break;
                        }
                    }

                    if (lungeLevel > 0) {
                        float currentSaturation = player.getFoodData().getSaturationLevel();
                        player.getFoodData().setSaturation(Math.max(0.0F, currentSaturation - lungeLevel));
                    }
                }
            }
        }
    }
}
