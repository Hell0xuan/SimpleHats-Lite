package Hell0_xuan.simplehats.neoforge;
import Hell0_xuan.simplehats.common.entity.HatDisplay;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(new IEntityComponentProvider() {
            @Override
            public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
                tooltip.remove(ResourceLocation.fromNamespaceAndPath("minecraft", "entity_health"));
                tooltip.remove(ResourceLocation.fromNamespaceAndPath("jade", "mob_health"));
            }
            @Override
            public ResourceLocation getUid() {
                return ResourceLocation.fromNamespaceAndPath("simplehats", "hide_health");
            }
            @Override
            public int getDefaultPriority() {
                return 10000;
            }
        }, HatDisplay.class);
    }
}
