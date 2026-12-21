package house.egorka.pvpmode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticlesMode;
import java.nio.file.*;
import java.util.Properties;
import java.lang.reflect.Method;

public class PvpMode implements ClientModInitializer {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvp-mode.properties");
    private static final Properties props = new Properties();
    private static boolean active, applied;
    private static String oldParticles, status = "";
    private static Boolean oldFirst;
    private static Method getFirst, setFirst;

    public void onInitializeClient() {
        try (var in = Files.newInputStream(FILE)) { props.load(in); } catch (Exception ignored) {}
        active = Boolean.parseBoolean(props.getProperty("active", "false"));
        oldParticles = props.getProperty("oldParticles");
        if (props.containsKey("oldFirst")) oldFirst = Boolean.valueOf(props.getProperty("oldFirst"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active && !applied && client.options != null) { apply(client); applied = true; }
        });
    }
    private static void save() {
        props.setProperty("active", Boolean.toString(active));
        if (oldParticles != null) props.setProperty("oldParticles", oldParticles); else props.remove("oldParticles");
        if (oldFirst != null) props.setProperty("oldFirst", oldFirst.toString()); else props.remove("oldFirst");
        try (var out = Files.newOutputStream(FILE)) { props.store(out, "PvP Mode"); } catch (Exception e) { status = "Не удалось сохранить настройки"; }
    }
    private static void firstApi() throws Exception {
        if (getFirst != null && setFirst != null) return;
        Class<?> api = Class.forName("dev.tr7zw.firstperson.api.FirstPersonAPI");
        getFirst = api.getMethod("isEnabled");
        setFirst = api.getMethod("setEnabled", boolean.class);
    }
    private static void apply(MinecraftClient c) {
        status = "";
        if (oldParticles == null) oldParticles = c.options.getParticles().getValue().name();
        c.options.getParticles().setValue(ParticlesMode.MINIMAL);
        if (FabricLoader.getInstance().isModLoaded("firstperson")) {
            try {
                firstApi();
                if (oldFirst == null) oldFirst = (Boolean)getFirst.invoke(null);
                setFirst.invoke(null, false);
            } catch (Exception | LinkageError e) { status = "First Person Model: API недоступен"; }
        }
        c.options.write();
        save();
    }
    public static boolean isActive() { return active; }
    public static String status() { return status; }
    public static void toggle() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!active) {
            active = true;
            apply(c);
            applied = true;
        } else {
            active = false;
            status = "";
            if (oldParticles != null) {
                try { c.options.getParticles().setValue(ParticlesMode.valueOf(oldParticles)); }
                catch (Exception e) { status = "Не удалось восстановить частицы"; }
            }
            if (oldFirst != null) {
                try { firstApi(); setFirst.invoke(null, oldFirst); }
                catch (Exception | LinkageError e) { status = "Не удалось восстановить First Person Model"; }
            }
            c.options.write();
            oldParticles = null; oldFirst = null; applied = false;
            save();
        }
    }
}
