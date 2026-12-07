package io.github.wbaob.hotbarvariety;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class VarietyClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().adjustSettings(ui -> ui.setGameMode(SelectedGameMode.SURVIVAL))
                .create()) {
            world.getConnection().waitForChunksRender();
            context.getInput().holdKey(options -> options.keyShift);
            context.waitFor(client -> client.player.isShiftKeyDown());
            context.getInput().holdKeyFor(GLFW.GLFW_KEY_R, 2);
            context.getInput().releaseKey(options -> options.keyShift);
            context.waitForScreen(VarietyScreen.class);
            context.runOnClient(client -> {
                var screen = client.gui.screen();
                for (var child : screen.children()) {
                    if (child instanceof Button button && (button.getMessage().getString().equals("1")
                            || button.getMessage().getString().equals("3"))) {
                        button.onPress(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0));
                    }
                }
                screen.onClose();
            });
            var saved = Options.load();
            require(saved.locked[0] && saved.locked[2], "Locked slots were not saved");

            BlockPos base = context.computeOnClient(client -> client.player.blockPosition().east(2).below());
            BlockPos openBase = base.north();
            world.getServer().runOnServer(server -> {
                var inventory = server.getPlayerList().getPlayers().getFirst().getInventory();
                inventory.setItem(0, new ItemStack(Items.COBBLESTONE));
                inventory.setItem(1, new ItemStack(Items.STONE, 16));
                inventory.setItem(2, new ItemStack(Items.DIRT, 32));
                inventory.setItem(3, new ItemStack(Items.STICK, 16));
                server.overworld().setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
                server.overworld().setBlockAndUpdate(base.above(), Blocks.BEDROCK.defaultBlockState());
                server.overworld().setBlockAndUpdate(openBase, Blocks.STONE.defaultBlockState());
            });
            context.waitFor(client -> client.player.getInventory().getItem(0).is(Items.COBBLESTONE)
                    && client.level.getBlockState(base.above()).is(Blocks.BEDROCK)
                    && client.level.getBlockState(openBase).is(Blocks.STONE)
                    && client.level.isEmptyBlock(openBase.above()));
            context.getInput().holdKeyFor(GLFW.GLFW_KEY_R, 2);
            require(!place(context, base), "Placement into an occupied position should fail");
            context.waitTick();
            require(context.computeOnClient(client -> client.player.getInventory().getSelectedSlot()) == 0,
                    "A failed placement changed the selected slot");

            require(place(context, openBase), "Cobblestone placement should succeed");
            context.waitFor(client -> client.player.getInventory().getSelectedSlot() == 1);
            world.getServer().waitFor(server ->
                    server.overworld().getBlockState(openBase.above()).is(Blocks.COBBLESTONE));
        }
    }

    private static boolean place(ClientGameTestContext context, BlockPos base) {
        var hit = new BlockHitResult(Vec3.atCenterOf(base).add(0, 0.5, 0), Direction.UP, base, false);
        return context.computeOnClient(client ->
                client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit).consumesAction());
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
