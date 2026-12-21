package house.egorka.pvpmode;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class Menu implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() { return Settings::new; }
    private static class Settings extends Screen {
        private final Screen parent;
        Settings(Screen parent) { super(Text.literal("PvP Mode")); this.parent = parent; }
        protected void init() {
            addDrawableChild(ButtonWidget.builder(label(), b -> { PvpMode.toggle(); b.setMessage(label()); })
                .dimensions(width / 2 - 100, height / 2 - 20, 200, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(width / 2 - 100, height / 2 + 40, 200, 20).build());
        }
        private Text label() { return Text.literal(PvpMode.isActive() ? "Режим: PvP" : "Режим: PvE"); }
        public void close() { if (client != null) client.setScreen(parent); }
        public void render(net.minecraft.client.gui.DrawContext ctx, int x, int y, float delta) {
            super.render(ctx, x, y, delta);
            ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 55, 0xffffff);
            if (!PvpMode.status().isEmpty()) ctx.drawCenteredTextWithShadow(textRenderer, PvpMode.status(), width / 2, height / 2 + 15, 0xffaa55);
        }
    }
}
