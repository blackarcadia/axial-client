import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;

/** Verify the real obfuscated payload without depending on its generated class names. */
public final class AxialReleasePayloadProbe {
    static Map<String,String> names = new HashMap<>();
    static Class<?> type(String name) throws Exception {
        return Class.forName(names.get("org.example.launcher." + name));
    }
    public static void main(String[] args) throws Exception {
        for (String line : Files.readAllLines(Path.of(args[0]))) {
            if (!line.startsWith(" ") && line.contains(" -> ")) {
                var parts = line.split(" -> ");
                names.put(parts[0], parts[1].replace(":", ""));
            }
        }
        Class<?> info = type("AppBuildInfo");
        Method load = Arrays.stream(info.getDeclaredMethods()).filter(m ->
            Modifier.isStatic(m.getModifiers()) && m.getReturnType() == info && m.getParameterCount() == 0
        ).findFirst().orElseThrow();
        load.setAccessible(true);
        String installer = args.length > 2 ? args[2] : "Client26Distribution";
        int expectedCount = args.length > 3 ? Integer.parseInt(args[3]) : 23;
        Method install = Arrays.stream(type(installer).getDeclaredMethods()).filter(m ->
            Arrays.equals(m.getParameterTypes(), new Class<?>[]{Path.class, info, Consumer.class})
        ).findFirst().orElseThrow();
        install.setAccessible(true);
        Path game = Path.of(args[1]);
        Consumer<String> progress = System.out::println;
        install.invoke(null, game, load.invoke(null), progress);
        try (var mods = Files.list(game.resolve("mods"))) {
            long count = mods.filter(p -> p.toString().endsWith(".jar")).count();
            if (count != expectedCount) throw new AssertionError("Expected " + expectedCount + " mods, got " + count);
        }
        install.invoke(null, game, load.invoke(null), progress);
        System.out.println("Packaged obfuscated " + installer + " passed: " + expectedCount + " verified mods; reinstall check passed.");
    }
}
