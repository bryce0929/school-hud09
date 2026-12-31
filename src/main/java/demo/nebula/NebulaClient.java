package demo.nebula;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class NebulaClient implements ClientModInitializer {
    private static final int ACCENT = 0xFF7C6CFF;
    private final Set<Module> held = new HashSet<>();
    private boolean flying, bright, sprinting;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category group = KeyBinding.Category.create(Identifier.of("nebula", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nebula.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, group));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            if (client.player == null) {
                flying = bright = false;
                return;
            }
            handleKeys(client);
            apply(client);
        });

        HudElementRegistry.addLast(Identifier.of("nebula", "hud"), (context, tickCounter) -> drawHud(context));
    }

    static boolean allowed(Module m) {
        return !m.singleplayerOnly || MinecraftClient.getInstance().isInSingleplayer();
    }

    private void handleKeys(MinecraftClient client) {
        for (Module m : Modules.ALL) {
            if (m.key < 0) continue;
            boolean down = InputUtil.isKeyPressed(client.getWindow(), m.key);
            if (down && !held.contains(m) && client.currentScreen == null && allowed(m)) {
                m.enabled = !m.enabled;
                Config.save();
            }
            if (down) held.add(m); else held.remove(m);
        }
    }

    private void apply(MinecraftClient client) {
        PlayerEntity p = client.player;

        boolean fly = Modules.FLY.enabled && allowed(Modules.FLY);
        if (fly) {
            p.getAbilities().allowFlying = true;
            p.getAbilities().setFlySpeed(Modules.flySpeed);
            flying = true;
        } else if (flying) {
            p.getAbilities().setFlySpeed(0.05f);
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().allowFlying = false;
                p.getAbilities().flying = false;
            }
            flying = false;
        }

        if (Modules.SPRINT.enabled) {
            client.options.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            client.options.sprintKey.setPressed(false);
            sprinting = false;
        }

        if (Modules.FULLBRIGHT.enabled && allowed(Modules.FULLBRIGHT)) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            bright = true;
        } else if (bright) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            bright = false;
        }
    }

    private void drawHud(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        if (Modules.CROSSHAIR.enabled) {
            int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, ACCENT);
        }
        if (!Modules.HUD.enabled) return;

        String info = String.format("NEBULA | %d FPS | %d %d %d | %s",
                client.getCurrentFps(), client.player.getBlockX(), client.player.getBlockY(),
                client.player.getBlockZ(), LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        ctx.drawTextWithShadow(client.textRenderer, info, 6, 6, ACCENT);

        int y = 20;
        for (Module m : Modules.ALL) {
            if (!m.enabled || !allowed(m)) continue;
            ctx.drawTextWithShadow(client.textRenderer, m.demo ? m.name + " (demo)" : m.name, 6, y, 0xFFFFFFFF);
            y += 11;
        }
    }
}
