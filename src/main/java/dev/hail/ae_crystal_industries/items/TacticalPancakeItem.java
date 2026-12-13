package dev.hail.ae_crystal_industries.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

/**
 * By Deepseek V4.1 flash
 * Food item that lists the effects granted on eating in its tooltip, using vanilla's potion tooltip formatting.
 */
@ParametersAreNonnullByDefault
public class TacticalPancakeItem extends Item {

    public TacticalPancakeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || food.effects().isEmpty()) {
            return;
        }

        List<MobEffectInstance> effects = food.effects().stream()
                .map(FoodProperties.PossibleEffect::effect)
                .toList();
        // Reuses vanilla's effect name / amplifier / duration / attribute formatting.
        PotionContents.addPotionTooltip(effects, tooltipComponents::add, 1.0F, context.tickRate());
    }
}
