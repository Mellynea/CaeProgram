import net.fabricmc.api.EnvType;
import net.fabricmc.loader.impl.launch.knot.Knot;
import java.nio.file.Path;

// Initialise the mixin transformer only. No game entrypoint, window, or saves.
public class ClockLoader {
    public static void main(String[] args) throws Exception {
        var knot = new Knot(EnvType.CLIENT);
        ClassLoader loader = knot.init(new String[]{"--gameDir", Path.of("").toAbsolutePath().toString(), "--version", "26.3"});
        knot.addToClassPath(Path.of(args[0]));
        Class.forName("ClockCheck", true, loader).getMethod("run").invoke(null);
    }
}
