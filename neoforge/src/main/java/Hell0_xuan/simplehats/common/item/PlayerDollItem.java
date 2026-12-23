package Hell0_xuan.simplehats.common.item;
import Hell0_xuan.simplehats.util.HatEntry;
public class PlayerDollItem extends HatItem {
	public PlayerDollItem(HatEntry entry) {
		super(entry);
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
