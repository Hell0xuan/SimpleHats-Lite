package Hell0_xuan.simplehats.client;
import Hell0_xuan.simplehats.Constants;
import Hell0_xuan.simplehats.SimpleHatsCommon;
import Hell0_xuan.simplehats.client.hat.HatLayer;
import Hell0_xuan.simplehats.client.hatdisplay.HatDisplayModel;
import Hell0_xuan.simplehats.client.hatdisplay.HatDisplayRenderer;
import Hell0_xuan.simplehats.common.item.HatItemDyeable;
import Hell0_xuan.simplehats.common.item.PlayerDollItem;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEventHandler {
	@SubscribeEvent
	public static void registerItemColor(RegisterColorHandlersEvent.Item event) {
		for(Item hat : SimpleHatsCommon.MOD_REGISTRY.getHatList()) {
			if(hat instanceof HatItemDyeable hatDye) {
				event.register((stack, color) -> ((HatItemDyeable)stack.getItem()).getColor(stack), hatDye);
			}
		}
	}
	@SubscribeEvent
	public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		for(Item hat : SimpleHatsCommon.MOD_REGISTRY.getHatList()) {
			if(hat instanceof PlayerDollItem) {
				event.registerItem(new IClientItemExtensions() {
					@Override
					public BlockEntityWithoutLevelRenderer getCustomRenderer() {
						return PlayerDollBEWLR.getInstance();
					}
				}, hat);
			}
		}
	}
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(SimpleHatsCommon.MOD_REGISTRY.getHatDisplayEntity(), HatDisplayRenderer::new);
	}
	@SubscribeEvent
	public static void registerEntityLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(HatDisplayRenderer.HATDISPLAY_LOCATION, HatDisplayModel::getTexturedModelData);
	}
	@SubscribeEvent
	public static void addEntityLayers(EntityRenderersEvent.AddLayers event) {
		if(event.getSkin(PlayerSkin.Model.WIDE) instanceof PlayerRenderer playerRenderer) {
			playerRenderer.addLayer(new HatLayer<>(playerRenderer));
		}
		if(event.getSkin(PlayerSkin.Model.SLIM) instanceof PlayerRenderer playerRenderer) {
			playerRenderer.addLayer(new HatLayer<>(playerRenderer));
		}
	}
}
