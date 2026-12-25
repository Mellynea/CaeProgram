import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.ClockNetworkState;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.core.HolderOwner;
import java.util.Map;

public class ClockCheck {
    static Holder<WorldClock> clock(boolean overworld) {
        return Holder.Reference.createStandAlone(new HolderOwner<WorldClock>() {}, overworld ? WorldClocks.OVERWORLD : WorldClocks.THE_END);
    }
    static void check(boolean result,String why) { if (!result) throw new AssertionError(why); }
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void run() throws Exception {
        var manager = new ClientClockManager();
        var overworld = clock(true);
        var other = clock(false);
        var display = manager.getInstance(overworld);
        manager.handleUpdates(500L, Map.of(overworld, new ClockNetworkState(18000L, .25f, 1f), other, new ClockNetworkState(70L, .5f, 0f)));
        check(display.totalTicks()==18000, "night sync actual=" + display.totalTicks());
        manager.handleUpdates(600L, Map.of(overworld, new ClockNetworkState(24000L, .5f, 2f)));
        check(display==manager.getInstance(overworld) && display.totalTicks()==24000L, "sleep skip did not reach held clock");
        check(display.partialTick()==.5f && display.rate()==2f && !display.isPaused(), "server rate/partial tick");
        manager.tick(605L);
        check(display.totalTicks()==24010L, "tick after sleep");
        check(manager.getInstance(other).totalTicks()==70 && manager.getInstance(other).isPaused(), "other dimension");
        check(display instanceof com.cheatprogram.compat.ClockDisplay, "no mixin");
        var mod = new com.cheatprogram.module.legit.TimeChanger();
        var registry = com.cheatprogram.core.ModuleManager.class.getDeclaredField("BY_CLASS");
        registry.setAccessible(true);
        ((Map)registry.get(null)).put(mod.getClass(),mod);
        var enabled = com.cheatprogram.core.Module.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.setBoolean(mod,true);
        manager.handleUpdates(606L,Map.of(overworld,new ClockNetworkState(48000L,.25f,0)));
        check(display.totalTicks()==6000L && manager.getInstance(other).totalTicks()==70, "visual override leaked to another clock");
        enabled.setBoolean(mod,false);
        check(display.totalTicks()==48000L && display.isPaused(), "lost update during override");
        System.out.println("CLOCK_PASS night -> sleep -> dawn, rate, partial ticks, pause, dimension, override toggle");
    }
}
