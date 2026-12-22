package io.github.heatwaveqc.tmm.economy.storage;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StorageNestingPolicyTest {
    @Test
    void emptyVanillaStorageIsNotCargo() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (var item : List.of(Items.CHEST, Items.TRAPPED_CHEST, Items.BARREL)) {
            var stack = new ItemStack(item);
            assertTrue(stack.has(DataComponents.CONTAINER));
            assertFalse(PortableStorageSafety.rejectsEmbeddedDestination(stack));
            var cargo = ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND)));
            stack.set(DataComponents.CONTAINER, cargo);
            assertTrue(PortableStorageSafety.rejectsEmbeddedDestination(stack));
            assertSame(cargo, stack.get(DataComponents.CONTAINER));
        }
        assertTrue(PortableStorageSafety.rejectsEmbeddedDestination(new ItemStack(Items.SHULKER_BOX)));
        assertTrue(PortableStorageSafety.rejectsEmbeddedDestination(new ItemStack(Items.RED_SHULKER_BOX)));
    }

    @Test
    void riskyEmbeddedSourceOnlyRejectedByEmbeddedDestination() {
        assertTrue(StorageNestingPolicy.rejects(
            StorageNestingPolicy.Source.EMBEDDED_RISK,
            StorageNestingPolicy.Destination.ITEM_EMBEDDED, false));
        assertFalse(StorageNestingPolicy.rejects(
            StorageNestingPolicy.Source.EMBEDDED_RISK,
            StorageNestingPolicy.Destination.EXTERNAL_REFERENCE, false));
        assertFalse(StorageNestingPolicy.rejects(
            StorageNestingPolicy.Source.EMBEDDED_RISK,
            StorageNestingPolicy.Destination.ORDINARY, false));
    }

    @Test
    void referenceBackedHandlesAllowedInEmbeddedBags() {
        assertFalse(StorageNestingPolicy.rejects(
            StorageNestingPolicy.Source.EXTERNAL_REFERENCE,
            StorageNestingPolicy.Destination.ITEM_EMBEDDED, false));
    }

    @Test
    void ordinaryItemsAreNotRejected() {
        assertFalse(StorageNestingPolicy.rejects(
            StorageNestingPolicy.Source.ORDINARY,
            StorageNestingPolicy.Destination.ITEM_EMBEDDED, false));
    }

    @Test
    void nativeRestrictionsAlwaysWin() {
        for (StorageNestingPolicy.Source source : StorageNestingPolicy.Source.values()) {
            for (StorageNestingPolicy.Destination destination : StorageNestingPolicy.Destination.values()) {
                assertTrue(StorageNestingPolicy.rejects(source, destination, true));
            }
        }
    }
}
