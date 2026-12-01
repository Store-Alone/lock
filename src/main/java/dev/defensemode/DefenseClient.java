package dev.defensemode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.*;

/** Mod client-only: kamera lock ke player / mob. Hanya untuk operator atau host dunia sendiri. */
public class DefenseClient implements ClientModInitializer {
    public static boolean lockPlayer, lockMob;
    public static UUID targetPlayer;
    public static final Set<EntityType<?>> selectedMobs = new HashSet<>();

    private static LivingEntity target;

    /**
     * Boleh dipakai kalau:
     * - kamu host dunia (singleplayer / Open to LAN), atau
     * - kamu operator di server. Server hanya mengirim command seperti /gamemode ke operator,
     *   jadi kita cek apakah command itu ada di daftar command yang diterima client.
     */
    public static boolean allowed(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return false;
        if (mc.getServer() != null) return true;
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        return handler != null && handler.getCommandDispatcher().getRoot().getChild("gamemode") != null;
    }

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu Defense Mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("defensemode", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) {
                if (allowed(mc)) mc.setScreen(new MenuScreen());
                else if (mc.player != null) mc.player.sendMessage(
                        Text.literal("Defense Mode hanya untuk operator atau dunia yang kamu host sendiri"), true);
            }
            tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("defensemode", "hud"), (ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!allowed(mc)) return;
            aim(mc, counter.getTickProgress(true));
        });
    }

    private static void tick(MinecraftClient mc) {
        if (!allowed(mc)) {
            target = null;
            targetPlayer = null;
            return;
        }
        target = findTarget(mc);
        aim(mc, 1.0f); // koreksi tiap tick supaya rotasi yang dikirim ke server selalu pas
    }

    private static LivingEntity findTarget(MinecraftClient mc) {
        if (lockPlayer && targetPlayer != null) {
            PlayerEntity p = mc.world.getPlayerByUuid(targetPlayer);
            return p != null && p.isAlive() && !p.isSpectator() && mc.player.canSee(p) ? p : null;
        }
        return lockMob ? nearestMob(mc) : null;
    }

    /** Mob terpilih terdekat yang terlihat. */
    private static LivingEntity nearestMob(MinecraftClient mc) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living) || e instanceof PlayerEntity || !living.isAlive()) continue;
            if (!selectedMobs.contains(e.getType()) || !mc.player.canSee(e)) continue;
            double d = mc.player.getEyePos().squaredDistanceTo(e.getBoundingBox().getCenter());
            if (d < bestDist) {
                bestDist = d;
                best = living;
            }
        }
        return best;
    }

    private static void aim(MinecraftClient mc, float tickDelta) {
        if (target == null || !target.isAlive() || mc.currentScreen != null) return;
        Vec3d point = target.getLerpedPos(tickDelta).add(0, target.getHeight() * 0.5, 0);
        float speed = 1.0f; // langsung snap, tanpa smoothing
        Vec3d d = point.subtract(mc.player.getCameraPosVec(tickDelta));
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()) * speed);
        mc.player.setPitch(MathHelper.clamp(
                mc.player.getPitch() + (pitch - mc.player.getPitch()) * speed, -90.0f, 90.0f));
    }
}
