
package com.thijs226.grammarfix.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class ConfigScreen extends Screen {

    private TextFieldWidget apiKeyField;
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Text.literal("GrammarFix Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 3;
        Config cfg = Config.getInstance();

        apiKeyField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100, y,
                200, 20,
                Text.empty());
        apiKeyField.setPlaceholder(Text.literal("Enter your Poe API key…"));
        apiKeyField.setMaxLength(128);
        apiKeyField.setText(cfg.apiKey);
        this.addDrawableChild(apiKeyField);

        // Save button
        this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal("Save"), btn -> {
            cfg.apiKey = apiKeyField.getText().trim();
            Config.save();
            this.close();
        }).dimensions(centerX - 100, y + 30, 98, 20).build());

        // Get key button
        this.addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal("Get your free API key"), btn -> {
            Util.getOperatingSystem().open("https://poe.com/api_key");
        }).dimensions(centerX + 2, y + 30, 100, 20).build());
    }
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        float titleX = (this.width - this.textRenderer.getWidth(this.title)) / 2f;
        RenderCompat.drawText(context, this.textRenderer, this.title, (int) titleX, this.height / 4, 0xFFFFFF, true);

        if (this.textRenderer != null) {
            int labelX = this.width / 2 - 100;
            int apiKeyLabelY = this.height / 3 - 12;

            RenderCompat.drawText(context, this.textRenderer, Text.literal("API Key"), labelX, apiKeyLabelY, 0xA0A0A0, true);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { // Escape
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        net.minecraft.client.MinecraftClient.getInstance().setScreen(parent);
    }
}