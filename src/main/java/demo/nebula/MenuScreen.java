package demo.nebula;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 360, H = 220, ROW = 20, VISIBLE = 7;
    private static final int ACCENT = 0xFF7C6CFF, PANEL = 0xE60B0E1A, CARD = 0xFF171B2E;

    private Module.Category category = Module.Category.MOVEMENT;
    private Module selected;
    private boolean binding;
    private int scroll, left, top;
    private String query = "";

    public MenuScreen() {
        super(Text.literal("Nebula Client"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        TextFieldWidget search = new TextFieldWidget(textRenderer, left + 110, top + 10, 236, 16, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search modules..."));
        search.setText(query);
        search.setChangedListener(s -> { query = s; scroll = 0; selected = null; binding = false; });
        addDrawableChild(search);
    }

    private List<Module> shown() {
        String q = query.toLowerCase(Locale.ROOT);
        return Modules.ALL.stream()
                .filter(m -> q.isEmpty() ? m.category == category : m.name.toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(left, top, left + W, top + H, PANEL);
        ctx.fill(left, top, left + W, top + 2, ACCENT);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawTextWithShadow(textRenderer, "NEBULA", left + 12, top + 14, ACCENT);

        int y = top + 36;
        for (Module.Category c : Module.Category.values()) {
            if (c == category) ctx.fill(left + 8, y, left + 98, y + 18, CARD);
            ctx.drawTextWithShadow(textRenderer, c.name(), left + 14, y + 5, c == category ? ACCENT : 0xFFAAAAAA);
            y += 22;
        }

        if (selected != null) {
            drawSettings(ctx);
            return;
        }
        List<Module> list = shown();
        for (int i = 0; i < VISIBLE && i + scroll < list.size(); i++) {
            Module m = list.get(i + scroll);
            int ry = top + 36 + i * (ROW + 4);
            ctx.fill(left + 110, ry, left + W - 14, ry + ROW, CARD);
            ctx.drawTextWithShadow(textRenderer, m.name + (m.demo ? "  [DEMO]" : ""), left + 118, ry + 6, 0xFFFFFFFF);
            String state = !NebulaClient.allowed(m) ? "SP ONLY" : m.enabled ? "ON" : "OFF";
            ctx.drawTextWithShadow(textRenderer, state, left + W - 60, ry + 6, m.enabled ? ACCENT : 0xFF777777);
        }
    }

    private void drawSettings(DrawContext ctx) {
        int x = left + 118;
        ctx.drawTextWithShadow(textRenderer, "< Back", x, top + 40, 0xFFAAAAAA);
        ctx.drawTextWithShadow(textRenderer, selected.name, x, top + 62, ACCENT);
        ctx.drawWrappedTextWithShadow(textRenderer, Text.literal(selected.description), x, top + 78, W - 140, 0xFFCCCCCC);
        String key = binding ? "press a key (Esc clears)" : selected.key < 0 ? "none"
                : InputUtil.fromKeyCode(new KeyInput(selected.key, 0, 0)).getLocalizedText().getString();
        ctx.drawTextWithShadow(textRenderer, "Keybind: " + key, x, top + 118, 0xFFFFFFFF);
        if (selected == Modules.FLY) {
            ctx.drawTextWithShadow(textRenderer,
                    "Fly speed: " + Math.round(Modules.flySpeed * 100) + "  (left +, right -)", x, top + 140, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        setFocused(null);
        double mx = click.x(), my = click.y();
        int button = click.button();

        if (mx >= left + 8 && mx < left + 98) {
            int i = (int) Math.floor((my - top - 36) / 22);
            if (i >= 0 && i < Module.Category.values().length) {
                category = Module.Category.values()[i];
                selected = null;
                binding = false;
                scroll = 0;
                return true;
            }
        }
        if (mx < left + 110 || mx >= left + W - 14) return false;

        if (selected != null) {
            if (my >= top + 36 && my < top + 54) { selected = null; binding = false; }
            else if (my >= top + 114 && my < top + 132) binding = true;
            else if (selected == Modules.FLY && my >= top + 136 && my < top + 154) {
                float next = Modules.flySpeed + (button == 0 ? 0.01f : -0.01f);
                Modules.flySpeed = Math.max(0.02f, Math.min(0.15f, next));
                Config.save();
            }
            return true;
        }

        double rel = my - top - 36;
        if (rel < 0 || rel % (ROW + 4) >= ROW) return false;
        int i = (int) (rel / (ROW + 4));
        List<Module> list = shown();
        if (i >= VISIBLE || i + scroll >= list.size()) return false;
        Module m = list.get(i + scroll);
        if (button == 1) selected = m;
        else if (button == 0 && NebulaClient.allowed(m)) {
            m.enabled = !m.enabled;
            Config.save();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, shown().size() - VISIBLE);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding && selected != null) {
            selected.key = input.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : input.key();
            binding = false;
            Config.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
