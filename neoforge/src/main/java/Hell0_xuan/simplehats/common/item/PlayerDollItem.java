package Hell0_xuan.simplehats.common.item;
import Hell0_xuan.simplehats.Constants;
import Hell0_xuan.simplehats.client.PlayerDollBEWLR;
import Hell0_xuan.simplehats.util.HatEntry;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;
public class PlayerDollItem extends HatItem {
	private static final IClientItemExtensions CLIENT_EXTENSIONS = new IClientItemExtensions() {
		@Override
		public BlockEntityWithoutLevelRenderer getCustomRenderer() {
			System.out.println("=== PlayerDollItem.getCustomRenderer CALLED ===");
			try {
				BlockEntityWithoutLevelRenderer renderer = PlayerDollBEWLR.getInstance();
				System.out.println("=== PlayerDollItem.getCustomRenderer returning: " + renderer + " ===");
				return renderer;
			} catch (Exception e) {
				System.out.println("=== PlayerDollItem.getCustomRenderer ERROR: " + e + " ===");
				e.printStackTrace();
				return null;
			}
		}
	};
	public PlayerDollItem(HatEntry entry) {
		super(entry);
	}
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		Constants.LOG.info("PlayerDollItem.initializeClient called!");
		try {
			consumer.accept(CLIENT_EXTENSIONS);
			Constants.LOG.info("PlayerDollItem.initializeClient: IClientItemExtensions accepted!");
		} catch (Exception e) {
			Constants.LOG.error("PlayerDollItem.initializeClient error: " + e);
			e.printStackTrace();
		}
		Constants.LOG.info("PlayerDollItem.initializeClient finished!");
	}
	@Override
	public void inventoryTick(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
		super.inventoryTick(stack, level, entity, slotId, isSelected);
		if (!level.isClientSide() && entity instanceof net.minecraft.world.entity.player.Player player) {
			net.minecraft.world.item.component.ResolvableProfile profile = stack.get(net.minecraft.core.component.DataComponents.PROFILE);
			if (profile == null || !player.getGameProfile().equals(profile.gameProfile())) {
				stack.set(net.minecraft.core.component.DataComponents.PROFILE, new net.minecraft.world.item.component.ResolvableProfile(player.getGameProfile()));
			}
		}
	}
}
