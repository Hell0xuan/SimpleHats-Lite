package Hell0_xuan.simplehats.client.hat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
public class PlayerDollRenderer {
	private static PlayerModel<Player> defaultModel;
	private static PlayerModel<Player> slimModel;
	public static void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, PlayerSkin skin, float scale, boolean flipY) {
		PlayerModel<Player> model;
		boolean isSlim = skin != null && skin.model() == PlayerSkin.Model.SLIM;
		if(isSlim) {
			if(slimModel == null) {
				slimModel = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
			}
			model = slimModel;
		} else {
			if(defaultModel == null) {
				defaultModel = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
			}
			model = defaultModel;
		}
		ResourceLocation skinTexture;
		if(skin != null && skin.texture() != null) {
			skinTexture = skin.texture();
		} else {
			skinTexture = ResourceLocation.tryBuild("minecraft", "textures/entity/player/wide/steve.png");
		}
		poseStack.pushPose();
		if(flipY) {
			poseStack.scale(scale, -scale, -scale);
		} else {
			poseStack.scale(scale, scale, scale);
		}
		model.head.xRot = 0.0F;
		model.head.yRot = 0.0F;
		model.head.zRot = 0.0F;
		model.body.xRot = 0.0F;
		model.body.yRot = 0.0F;
		model.body.zRot = 0.0F;
		model.leftArm.xRot = -1.2F;
		model.leftArm.yRot = 0.3F;
		model.leftArm.zRot = 0.0F;
		model.rightArm.xRot = -1.2F;
		model.rightArm.yRot = -0.3F;
		model.rightArm.zRot = 0.0F;
		model.leftLeg.xRot = -1.5708F;
		model.leftLeg.yRot = -0.3927F;
		model.leftLeg.zRot = 0.0F;
		model.rightLeg.xRot = -1.5708F;
		model.rightLeg.yRot = 0.3927F;
		model.rightLeg.zRot = 0.0F;
		model.hat.copyFrom(model.head);
		model.jacket.copyFrom(model.body);
		model.leftSleeve.copyFrom(model.leftArm);
		model.rightSleeve.copyFrom(model.rightArm);
		model.leftPants.copyFrom(model.leftLeg);
		model.rightPants.copyFrom(model.rightLeg);
		model.setAllVisible(true);
		VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(skinTexture));
		model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		poseStack.popPose();
	}
	public static PlayerSkin getCurrentPlayerSkin() {
		if(Minecraft.getInstance().player instanceof AbstractClientPlayer clientPlayer) {
			return clientPlayer.getSkin();
		}
		return null;
	}
	public static PlayerSkin getSkinFromItem(net.minecraft.world.item.ItemStack stack) {
		Minecraft mc = Minecraft.getInstance();
		if (stack != null && stack.has(net.minecraft.core.component.DataComponents.PROFILE)) {
			net.minecraft.world.item.component.ResolvableProfile profile = stack.get(net.minecraft.core.component.DataComponents.PROFILE);
			if (profile != null && profile.gameProfile() != null) {
				return mc.getSkinManager().getInsecureSkin(profile.gameProfile());
			}
		}
		return getCurrentPlayerSkin();
	}
}
