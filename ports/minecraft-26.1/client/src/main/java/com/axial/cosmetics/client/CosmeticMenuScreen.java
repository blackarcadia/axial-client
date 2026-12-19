package com.axial.cosmetics.client;

import com.axial.cosmetics.data.CosmeticManager;
import com.axial.cosmetics.data.CosmeticTexture;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;

public class CosmeticMenuScreen extends Screen {
    private final CosmeticManager manager;
    private final Minecraft clientRef;
    private final List<Checkbox> checkboxes = new ArrayList<>();

    public CosmeticMenuScreen(CosmeticManager manager, Minecraft client) {
        super(ClientMenuText.literal("Cosmetics"));
        this.manager = manager;
        this.clientRef = client;
    }

    @Override
    protected void init() {
        checkboxes.clear();
        int y = 40;
        if (clientRef.player == null) {
            return;
        }

        for (CosmeticTexture texture : manager.get(clientRef.player.getUUID(), clientRef.player.getName().getString())) {
            String id = texture.definition().id();
            boolean enabled = manager.isEnabled(id);
            Checkbox box = Checkbox.builder(ClientMenuText.literal(id), font)
                    .pos(this.width / 2 - 100, y)
                    .selected(enabled)
                    .onValueChange((cb, checked) -> manager.setEnabled(id, checked, minecraft))
                    .build();
            addRenderableWidget(box);
            checkboxes.add(box);
            y += 24;
        }

        addRenderableWidget(Button.builder(ClientMenuText.literal("Close"), btn -> onClose())
                .bounds(this.width / 2 - 40, this.height - 40, 80, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int headerWidth=Math.min(400,width-24);
        MenuHeader.draw(context,font,(width-headerWidth)/2,4,headerWidth,30,"COSMETICS");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        MenuBackgroundRenderer.draw(context, this);
    }
}
