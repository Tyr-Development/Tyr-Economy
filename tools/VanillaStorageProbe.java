// Run on the matching mapped NeoForge 21.1.265 classpath with Economy and its
// dependencies. This probe needs vanilla registries, unlike the pure JUnit suite.
// It does not create a world or load any player data.
import io.github.heatwaveqc.tmm.economy.storage.PortableStorageSafety;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/** Check the real default item components and preservation of refused cargo. */
public final class VanillaStorageProbe {
    private static void check(ItemStack stack, boolean reject) {
        if (PortableStorageSafety.rejectsEmbeddedDestination(stack) != reject)
            throw new AssertionError("Wrong nesting verdict for " + stack);
    }

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (var item : List.of(Items.CHEST, Items.TRAPPED_CHEST, Items.BARREL)) {
            var stack = new ItemStack(item);
            if (!stack.has(DataComponents.CONTAINER)) throw new AssertionError("Missing vanilla container");
            check(stack, false);
            var cargo = ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND)));
            stack.set(DataComponents.CONTAINER, cargo);
            check(stack, true);
            if (stack.get(DataComponents.CONTAINER) != cargo) throw new AssertionError("Changed cargo");
        }
        check(new ItemStack(Items.SHULKER_BOX), true);
        check(new ItemStack(Items.RED_SHULKER_BOX), true);
    }
}
