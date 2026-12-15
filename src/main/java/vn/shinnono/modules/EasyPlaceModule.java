package vn.shinnono.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import vn.shinnono.Shinnono;

/**
 * Original Easy Place implementation. It assists placement at the currently
 * targeted block face; it does not bypass server-side placement validation.
 */
public class EasyPlaceModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> autoSwitch = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-switch").description("Switch to a block item before placing.")
        .defaultValue(true).build());

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate").description("Rotate toward the placement position.")
        .defaultValue(false).build());

    private final Setting<Boolean> placeOnAir = sgGeneral.add(new BoolSetting.Builder()
        .name("place-on-air").description("Allow attempting placement on an air target.")
        .defaultValue(false).build());

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay").description("Ticks between placement attempts.")
        .defaultValue(1).min(0).sliderMax(20).build());

    private final Setting<Boolean> holdToPlace = sgGeneral.add(new BoolSetting.Builder()
        .name("hold-to-place").description("Only place while the use key is held.")
        .defaultValue(true).build());

    private int ticks;

    public EasyPlaceModule() {
        super(Shinnono.CATEGORY, "easy-place", "Places the selected block at the targeted face while use is held.");
    }

    @Override
    public void onActivate() {
        ticks = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (holdToPlace.get() && !mc.options.keyUse.isDown()) return;
        if (++ticks <= delay.get()) return;
        ticks = 0;

        HitResult hit = mc.hitResult;
        if (hit == null) return;
        if (!(hit instanceof BlockHitResult blockHit) && !placeOnAir.get()) return;
        if (hit.getType() != HitResult.Type.BLOCK && !placeOnAir.get()) return;

        FindItemResult item = findBlock();
        if (!item.found()) return;
        if (autoSwitch.get()) InvUtils.swap(item.slot(), false);

        BlockHitResult target;
        if (hit instanceof BlockHitResult bhr) {
            target = bhr;
        } else {
            Vec3 eye = mc.player.getEyePosition();
            Vec3 end = eye.add(mc.player.getLookAngle().scale(4.5));
            target = new BlockHitResult(end, mc.player.getDirection(), BlockPos.containing(end), false);
        }

        if (rotate.get()) {
            Vec3 hitPos = target.getLocation();
            double dx = hitPos.x - mc.player.getX();
            double dy = hitPos.y - mc.player.getEyeY();
            double dz = hitPos.z - mc.player.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            mc.player.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
            mc.player.setXRot((float) -Math.toDegrees(Math.atan2(dy, horizontal)));
        }

        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    private FindItemResult findBlock() {
        ItemStack main = mc.player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() instanceof BlockItem) {
            return InvUtils.findInHotbar(stack -> stack.getItem() instanceof BlockItem && !stack.isEmpty());
        }
        return InvUtils.findInHotbar(stack -> stack.getItem() instanceof BlockItem && !stack.isEmpty());
    }
}
