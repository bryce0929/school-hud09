package demo.nebula;

import java.util.ArrayList;
import java.util.List;
import demo.nebula.Module.Category;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static float flySpeed = 0.05f;

    public static final Module FLY = real("Fly", Category.MOVEMENT, "Creative-style flight. Double-tap jump.", true);
    public static final Module SPRINT = real("Sprint", Category.MOVEMENT, "Always sprint.", false);
    public static final Module FULLBRIGHT = real("Fullbright", Category.RENDER, "See in the dark.", true);
    public static final Module HUD = real("HUD", Category.CLIENT, "FPS, coordinates, clock and module list.", false);
    public static final Module CROSSHAIR = real("Custom Crosshair", Category.VISUALS, "Draws a colored dot in the center.", false);

    static {
        demo(Category.COMBAT, "Kill Aura", "Crystal Aura", "Auto Totem", "Triggerbot");
        demo(Category.MISC, "Auto Eat", "Freecam", "Chat Macro");
        demo(Category.RENDER, "ESP", "Tracers", "X-Ray");
        demo(Category.VISUALS, "Hit Particles", "Jump Circles", "Motion Blur");
    }

    private static Module real(String n, Category c, String d, boolean singleplayerOnly) {
        Module m = new Module(n, c, d, false, singleplayerOnly);
        ALL.add(m);
        return m;
    }

    private static void demo(Category c, String... names) {
        for (String n : names) ALL.add(new Module(n, c, "Demo entry for the video. Does nothing.", true, false));
    }
}
