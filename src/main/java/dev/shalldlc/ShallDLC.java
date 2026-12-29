package dev.shalldlc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ShallDLC implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("shalldlc", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shalldlc.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        KeyBinding zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shalldlc.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        Effects effects = new Effects(zoom);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new ClickGui());
            effects.tick(client);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) effects.hit(entity);
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("shalldlc", "hud"), new Hud(effects));
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (context, tick) -> {
            if (Mod.CROSSHAIR.on) Hud.crosshair(context);
            else vanilla.render(context, tick);
        });
    }
}
