package Hell0_xuan.simplehats.client.hat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import Hell0_xuan.simplehats.common.init.SimpleHatsConfigAbstract;
import Hell0_xuan.simplehats.common.item.HatItem;
import Hell0_xuan.simplehats.util.HatEntry;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
public class HatLayer<T extends LivingEntity, M extends EntityModel<T> & HeadedModel> extends RenderLayer<T, M> {
	private static PlayerModel<Player> playerDollDefault;
	private static PlayerModel<Player> playerDollSlim;
	private static final float DOLL_OFFSET_X = 0.0F;
	private static final float DOLL_OFFSET_Y = 1.4F;
	private static final float DOLL_OFFSET_Z = 0.2F;
	private static final float DOLL_SCALE = 0.88F;
	private static final float DOLL_ROTATION_X = 0.0F;
	private static final float DOLL_ROTATION_Y = 180.0F;
	private static final float DOLL_ROTATION_Z = 0.0F;
	public HatLayer(RenderLayerParent<T,M> renderer) {
		super(renderer);
	}
	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float netHeadYaw, float headPitch) {
		if(livingEntity == Minecraft.getInstance().cameraEntity && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON && SimpleHatsConfigAbstract.forceFirstPersonNoRender()) return;
		ItemStack headSlot = livingEntity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
		if(!headSlot.isEmpty() && headSlot.getItem() instanceof HatItem) {
			render(headSlot, poseStack, buffer, packedLight, livingEntity, limbSwing, limbSwingAmount, partialTicks, age, netHeadYaw, headPitch);
		}
		CuriosApi.getCuriosInventory(livingEntity)
				 .ifPresent(handler -> handler.getCurios()
											  .forEach((id, stacksHandler) -> {
												  if(stacksHandler.isVisible() && "head".equals(stacksHandler.getIdentifier())) {
													  IDynamicStackHandler stackHandler = stacksHandler.getStacks();
													  IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();
													  for(int i = 0; i < stackHandler.getSlots(); i++) {
														  ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
														  NonNullList<Boolean> renderStates = stacksHandler.getRenders();
														  boolean renderable = renderStates.size() > i && renderStates.get(i);
														  if(stack.isEmpty() && renderable) {
															  stack = stackHandler.getStackInSlot(i);
														  }
														  if(!stack.isEmpty() && stack.getItem() instanceof HatItem) {
															  render(stack, poseStack, buffer, packedLight, livingEntity, limbSwing, limbSwingAmount, partialTicks, age, netHeadYaw, headPitch);
														  }
													  }
												  }
											  }));
	}
	private void render(ItemStack itemStack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float netHeadYaw, float headPitch) {
		if(!livingEntity.isInvisible()) {
			poseStack.pushPose();
			poseStack.scale(1.01F, 1.01F, 1.01F);
			poseStack.translate(0.0F, 0.0F - SimpleHatsConfigAbstract.hatYOffset(), 0.0F);
			boolean flag = livingEntity instanceof Villager || livingEntity instanceof ZombieVillager;
			if(livingEntity.isBaby() && !(livingEntity instanceof Villager)) {
				poseStack.translate(0.0F, 0.03125F, 0.0F);
				poseStack.scale(0.7F, 0.7F, 0.7F);
				poseStack.translate(0.0F, 1.0F, 0.0F);
			}
			this.getParentModel().getHead().translateAndRotate(poseStack);
			translateToHead(poseStack, flag);
			String hatName = ((HatItem)itemStack.getItem()).getHatEntry().getHatName();
			if("player_doll".equals(hatName) && livingEntity instanceof Player player) {
				String playerName = player.getName().getString();
				if(!itemStack.has(DataComponents.CUSTOM_NAME) || !playerName.equals(itemStack.get(DataComponents.CUSTOM_NAME).getString())) {
					itemStack.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(playerName));
				}
				renderPlayerDoll(player, poseStack, buffer, packedLight, itemStack);
			} else {
				Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(livingEntity, itemStack, ItemDisplayContext.HEAD, false, poseStack, buffer, packedLight);
			}
			poseStack.popPose();
		}
		if(livingEntity instanceof Player) {
			HatEntry.HatParticleSettings particleSettings = ((HatItem)itemStack.getItem()).getHatEntry().getHatParticleSettings();
			if(particleSettings.getUseParticles() && !Minecraft.getInstance().isPaused() && livingEntity.getRandom().nextFloat() < (livingEntity.isInvisible() ? particleSettings.getParticleFrequency()/2 : particleSettings.getParticleFrequency())) {
				double d0 = livingEntity.getRandom().nextGaussian() * 0.02D,
						d1 = livingEntity.getRandom().nextGaussian() * 0.02D,
						d2 = livingEntity.getRandom().nextGaussian() * 0.02D,
						y = switch(particleSettings.getParticleMovement()) {
							case TRAILING_HEAD -> livingEntity.getY()+1.75;
							case TRAILING_FEET -> livingEntity.getY()+0.25;
							case TRAILING_FULL -> livingEntity.getRandomY();
						};
				ParticleType<?> particleType = particleSettings.getParticleType();
				if(particleType instanceof SimpleParticleType particleEffect) {
					livingEntity.level().addParticle(particleEffect, livingEntity.getX() + livingEntity.getRandom().nextFloat() - 0.5, y, livingEntity.getZ() + livingEntity.getRandom().nextFloat() - 0.5, d0, d1,d2);
				}
				else if(particleType == ParticleTypes.ENTITY_EFFECT) {
					livingEntity.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, livingEntity.getRandom().nextFloat(), livingEntity.getRandom().nextFloat(), livingEntity.getRandom().nextFloat()), livingEntity.getX() + livingEntity.getRandom().nextFloat() - 0.5, y, livingEntity.getZ() + livingEntity.getRandom().nextFloat() - 0.5, d0, d1, d2);
				}
			}
		}
	}
	private void renderPlayerDoll(Player player, PoseStack poseStack, MultiBufferSource buffer, int packedLight, ItemStack stack) {
		PlayerSkin skin = Hell0_xuan.simplehats.client.hat.PlayerDollRenderer.getSkinFromItem(stack);
		if (skin == null && player instanceof net.minecraft.client.player.AbstractClientPlayer clientPlayer) {
			skin = clientPlayer.getSkin();
		}
		poseStack.pushPose();
		poseStack.translate(DOLL_OFFSET_X, DOLL_OFFSET_Y, DOLL_OFFSET_Z);
		poseStack.mulPose(Axis.XP.rotationDegrees(180.0F + DOLL_ROTATION_X)); 
		poseStack.mulPose(Axis.YP.rotationDegrees(DOLL_ROTATION_Y));
		poseStack.mulPose(Axis.ZP.rotationDegrees(DOLL_ROTATION_Z));
		PlayerDollRenderer.render(poseStack, buffer, packedLight, skin, DOLL_SCALE, false);
		poseStack.popPose();
	}
	private static void translateToHead(PoseStack pPoseStack, boolean pIsVillager) {
		pPoseStack.translate(0.0F, -0.25F, 0.0F);
		pPoseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
		pPoseStack.scale(0.625F, -0.625F, -0.625F);
		if(pIsVillager) {
			pPoseStack.translate(0.0F, 0.1875F, 0.0F);
		}
	}
}
