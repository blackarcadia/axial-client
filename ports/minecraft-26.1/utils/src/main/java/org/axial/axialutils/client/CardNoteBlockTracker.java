/*
 * Decompiled with CFR 0.152.
 */
package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;

@Environment(value=EnvType.CLIENT)
public final class CardNoteBlockTracker {
    private static final Identifier CARD_MODEL_ID = Identifier.withDefaultNamespace((String)"block/card");
    private static final ExtraModelKey<BlockStateModel> CARD_MODEL_KEY = ExtraModelKey.create(() -> ((Identifier)CARD_MODEL_ID).toString());
    private static final ThreadLocal<Boolean> CURRENT_CARD_RENDER = ThreadLocal.withInitial(() -> false);
    private static final NoteBlockInstrument CARD_INSTRUMENT = NoteBlockInstrument.CHIME;
    private static final int CARD_NOTE = 4;
    private static final boolean CARD_POWERED = false;

    private CardNoteBlockTracker() {
    }

    public static void registerModel() {
        ModelLoadingPlugin.register(context -> context.addModel(CARD_MODEL_KEY, (UnbakedExtraModel)SimpleUnbakedExtraModel.blockStateModel((Identifier)CARD_MODEL_ID)));
    }

    public static void beginBlockRender(BlockState state) {
        CURRENT_CARD_RENDER.set(CardNoteBlockTracker.isCardNoteBlockState(state));
    }

    public static void endBlockRender() {
        CURRENT_CARD_RENDER.remove();
    }

    public static BlockStateModel getRenderOverride(BlockState state) {
        if (!Boolean.TRUE.equals(CURRENT_CARD_RENDER.get()) || !CardNoteBlockTracker.isCardNoteBlockState(state)) {
            return null;
        }
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.getModelManager() == null) {
            return null;
        }
        return (BlockStateModel)client.getModelManager().getModel(CARD_MODEL_KEY);
    }

    public static boolean isCardNoteBlockState(BlockState state) {
        return state != null && state.is(Blocks.NOTE_BLOCK) && state.getValue((Property)NoteBlock.INSTRUMENT) == CARD_INSTRUMENT && (Integer)state.getValue((Property)NoteBlock.NOTE) == 4 && (Boolean)state.getValue((Property)NoteBlock.POWERED) == false;
    }
}

