/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.axial.axialutils.client.AxialConfigScreen;

@Environment(value=EnvType.CLIENT)
public final class ModMenuIntegration
implements ModMenuApi {
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return AxialConfigScreen::new;
    }
}

