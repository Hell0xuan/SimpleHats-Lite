package Hell0_xuan.simplehats.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import Hell0_xuan.simplehats.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
public class PlayerDollBEWLR extends net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer {
	private static PlayerDollBEWLR instance;
	private static PlayerModel<Player> defaultModel;
	private static PlayerModel<Player> slimModel;
	private PlayerDollBEWLR() {
		super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
	}
	public static PlayerDollBEWLR getInstance() {
		if(instance == null) {
			instance = new PlayerDollBEWLR();
		}
		return instance;
	}
	private PlayerModel<Player> getModel(boolean slim) {
		if(slim) {
			if(slimModel == null) {
				slimModel = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
			}
			return slimModel;
		} else {
			if(defaultModel == null) {
				defaultModel = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
			}
			return defaultModel;
		}
	}
	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
		try {
			PlayerSkin skin = Hell0_xuan.simplehats.client.hat.PlayerDollRenderer.getSkinFromItem(stack);
			if (skin == null) return;
			ResourceLocation skinTexture = skin.texture();
			boolean isSlim = skin.model() == PlayerSkin.Model.SLIM;
			PlayerModel<Player> model = getModel(isSlim);
			poseStack.pushPose();
			// ============================================================
			// ============================================================
			float scale;
			switch(context) {
				case GUI:
					scale = 0.75f;
					poseStack.translate(0.5, 1.05, 0.5);
					poseStack.mulPose(Axis.YP.rotationDegrees(30));
					poseStack.mulPose(Axis.XP.rotationDegrees(-10));
					break;
				case GROUND:
					scale = 0.35f;
					poseStack.translate(0.5, 0.65, 0.5);
					break;
				case FIRST_PERSON_RIGHT_HAND:
					scale = 0.4f;
					poseStack.translate(0.5, 0.8, 0.5);
					break;
				case FIRST_PERSON_LEFT_HAND:
					scale = 0.4f;
					poseStack.translate(0.5, 0.8, 0.5);
					break;
				case THIRD_PERSON_RIGHT_HAND:
				case THIRD_PERSON_LEFT_HAND:
					scale = 0.35f;
					poseStack.translate(0.5, 0.75, 0.5);
					break;
				case HEAD:
					scale = 0.55f;
					poseStack.translate(0.5, 0.55, 0.5);
					break;
				case FIXED:
					scale = 0.45f;
					poseStack.translate(0.5, 0.75, 0.5);
					break;
				default:
					scale = 0.4f;
					poseStack.translate(0.5, 0.5, 0.5);
			}
			poseStack.scale(scale, -scale, -scale); 
			model.head.setRotation(0, 0, 0);
			model.body.setRotation(0, 0, 0);
			model.rightArm.setRotation(-0.3f, 0, -0.3927f);
			model.leftArm.setRotation(-0.3f, 0, 0.3927f);
			model.rightLeg.setRotation(-1.5708f, 0.3927f, 0);
			model.leftLeg.setRotation(-1.5708f, -0.3927f, 0);
			model.hat.copyFrom(model.head);
			model.jacket.copyFrom(model.body);
			model.leftSleeve.copyFrom(model.leftArm);
			model.rightSleeve.copyFrom(model.rightArm);
			model.leftPants.copyFrom(model.leftLeg);
			model.rightPants.copyFrom(model.rightLeg);
			model.setAllVisible(true);
			model.hat.visible = false;
			model.jacket.visible = false;
			model.leftSleeve.visible = false;
			model.rightSleeve.visible = false;
			model.leftPants.visible = false;
			model.rightPants.visible = false;
			VertexConsumer baseConsumer = buffer.getBuffer(RenderType.entityCutout(skinTexture));
			model.renderToBuffer(poseStack, baseConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
			model.head.visible = false;
			model.body.visible = false;
			model.leftArm.visible = false;
			model.rightArm.visible = false;
			model.leftLeg.visible = false;
			model.rightLeg.visible = false;
			model.hat.visible = true;
			model.jacket.visible = true;
			model.leftSleeve.visible = true;
			model.rightSleeve.visible = true;
			model.leftPants.visible = true;
			model.rightPants.visible = true;
			VertexConsumer overlayConsumer = buffer.getBuffer(RenderType.entityTranslucent(skinTexture));
			model.renderToBuffer(poseStack, overlayConsumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
			model.setAllVisible(true);
			poseStack.popPose();
		} catch(Exception ex) {
			Constants.LOG.error("Error in PlayerDollBEWLR: " + ex);
		}
	}
}
