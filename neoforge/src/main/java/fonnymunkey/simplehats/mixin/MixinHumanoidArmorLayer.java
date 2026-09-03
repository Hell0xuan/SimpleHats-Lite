package fonnymunkey.simplehats.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fonnymunkey.simplehats.common.item.HatItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(HumanoidArmorLayer.class)
public abstract class MixinHumanoidArmorLayer {
    
    
    @Inject(
            method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    public void simplehats_renderArmorPiece(PoseStack matrices, MultiBufferSource vertexConsumers, LivingEntity entity, EquipmentSlot armorSlot, int light, HumanoidModel<LivingEntity> model, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if(entity instanceof Player && armorSlot.equals(EquipmentSlot.HEAD)) {
            CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
                handler.getCurios().forEach((id, stacksHandler) -> {
                    if (stacksHandler.isVisible() && "head".equals(stacksHandler.getIdentifier())) {
                        IDynamicStackHandler stackHandler = stacksHandler.getStacks();
                        IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();
                        for (int i = 0; i < stackHandler.getSlots(); i++) {
                            ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
                            NonNullList<Boolean> renderStates = stacksHandler.getRenders();
                            boolean renderable = renderStates.size() > i && renderStates.get(i);

                            if (stack.isEmpty() && renderable) {
                                stack = stackHandler.getStackInSlot(i);
                            }

                            if (!stack.isEmpty() && stack.getItem() instanceof HatItem) {
                                ci.cancel();
                            }
                        }
                    }
                });
            });
        }
    }
}