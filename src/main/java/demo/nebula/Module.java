package demo.nebula;

public class Module {
    public enum Category { MOVEMENT, RENDER, VISUALS, CLIENT, COMBAT, MISC }

    public final String name;
    public final Category category;
    public final String description;
    public final boolean demo;
    public final boolean singleplayerOnly;
    public boolean enabled;
    public int key = -1;

    Module(String name, Category category, String description, boolean demo, boolean singleplayerOnly) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.demo = demo;
        this.singleplayerOnly = singleplayerOnly;
    }
}
