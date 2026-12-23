import javax.tools.ToolProvider;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;

/** Run from the project root: java tools/CoreTest.java */
public class CoreTest {
    static final String HARNESS = """
        package com.pixy.hardcoredeath;
        import java.util.*;
        public class Harness {
            static void check(boolean ok, String name) {
                System.out.println((ok ? "PASS " : "FAIL ") + name);
                if (!ok) throw new AssertionError(name);
            }
            public static void run() {
                DeathGuard g = new DeathGuard();
                UUID a = UUID.randomUUID(), b = UUID.randomUUID();
                Object life1 = new Object(), life2 = new Object();
                check(g.firstTime(a, life1), "first death accepted");
                check(!g.firstTime(a, life1), "same death rejected");
                check(g.firstTime(a, life2), "death after respawn accepted");
                check(g.firstTime(b, new Object()), "second player independent");

                List<String> out = new ArrayList<>();
                DelayQueue q = new DelayQueue();
                q.add(a, 0, () -> out.add("now"));
                check(out.equals(List.of("now")), "zero delay sends at once");
                out.clear();
                q.add(a, 2, () -> out.add("a"));
                q.add(b, 2, () -> out.add("b"));
                q.tick();
                check(out.isEmpty(), "not sent early");
                q.tick();
                q.tick();
                check(out.equals(List.of("a", "b")), "close deaths: in order, once each");
                out.clear();
                q.add(a, 1, () -> out.add("a"));
                q.cancel(a);
                q.tick();
                check(out.isEmpty(), "cancelled on real disconnect");
            }
        }
        """;

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("core");
        Path harness = tmp.resolve("Harness.java");
        Files.writeString(harness, HARNESS);
        String dir = "src/main/java/com/pixy/hardcoredeath/";
        int rc = ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", tmp.toString(),
                dir + "DeathGuard.java", dir + "DelayQueue.java", harness.toString());
        if (rc != 0) System.exit(rc);
        try (URLClassLoader cl = new URLClassLoader(new URL[]{tmp.toUri().toURL()})) {
            cl.loadClass("com.pixy.hardcoredeath.Harness").getMethod("run").invoke(null);
        }
    }
}
