package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.model.loading.v1.BlockStateResolver;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public final class WeatherDetectorModelRegistry {
    private static final Identifier NOTE_BLOCK_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/note_block");
    private static final Identifier DAYLIGHT_DETECTOR_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/daylight_detector");
    private static final Identifier WEATHER_DETECTOR_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/custom/weatherdetector");
    private static final Identifier CUSTOM_MODEL_DATA_219_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/custom/coin_converter");
    private static final Identifier CUSTOM_MODEL_DATA_220_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/custom/custom_model_data_220");
    private static final Identifier CUSTOM_MODEL_DATA_250_MODEL_ID = Identifier.fromNamespaceAndPath("minecraft", "block/custom/custom_model_data_250");
    private static final Identifier CUSTOM_MODEL_DATA_273_MODEL_ID = Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/custom_model_data_273");
    private static final Identifier CUSTOM_MODEL_DATA_274_MODEL_ID = Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/custom_model_data_274");
    private static final Identifier CUSTOM_MODEL_DATA_275_MODEL_ID = Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/custom_model_data_275");
    private static final Identifier CUSTOM_MODEL_DATA_276_MODEL_ID = Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/custom_model_data_276");
    private static final Identifier PUMPKIN_BOMB_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/pumpkinbomb");
    private static final Identifier TEDDYBEAR_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/teddybear");
    private static final Identifier LABOTOMY_TABLE_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/labotomytable");
    private static final Identifier BOOM_BLOCK_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/boomblock");
    private static final Identifier BOX_OF_CHOCOLATES_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/lockboxnew");
    private static final Identifier LOCKBOXNEW_MODEL_ID =
            Identifier.fromNamespaceAndPath("axial_cosmetics", "block/custom/lockboxnew");
    private static final net.minecraft.world.level.block.state.BlockState WEATHER_DETECTOR_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 8)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState PUMPKIN_BOMB_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 15)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState TEDDYBEAR_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 17)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState LABOTOMY_TABLE_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 16)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState BOOM_BLOCK_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 19)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState BOX_OF_CHOCOLATES_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 16)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState LOCKBOXNEW_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 18)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_219_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 7)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_273_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 10)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_274_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 13)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_220_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 9)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_275_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 11)
            .setValue(NoteBlock.POWERED, false);
    private static final net.minecraft.world.level.block.state.BlockState CUSTOM_MODEL_DATA_276_STATE = Blocks.NOTE_BLOCK.defaultBlockState()
            .setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .setValue(NoteBlock.NOTE, 12)
            .setValue(NoteBlock.POWERED, false);

    private WeatherDetectorModelRegistry() {
    }

    public static void register() {
        ModelLoadingPlugin.register(context ->
                context.registerBlockStateResolver(Blocks.NOTE_BLOCK, WeatherDetectorModelRegistry::resolveNoteBlock));
        ModelLoadingPlugin.register(context ->
                context.registerBlockStateResolver(Blocks.DAYLIGHT_DETECTOR, WeatherDetectorModelRegistry::resolveDaylightDetector));
        ModelLoadingPlugin.register(context ->
                context.registerBlockStateResolver(Blocks.BARRIER, WeatherDetectorModelRegistry::resolveBarrier));
    }

    private static void resolveNoteBlock(BlockStateResolver.Context context) {
        var models=new java.util.IdentityHashMap<BlockState, net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot>();
        if (context.block() != Blocks.NOTE_BLOCK) {
            return;
        }
        for (BlockState state : Blocks.NOTE_BLOCK.getStateDefinition().getPossibleStates()) {
            models.put(state, model(NOTE_BLOCK_MODEL_ID));
        }
        models.put(WEATHER_DETECTOR_STATE, new SingleVariant.Unbaked(new Variant(WEATHER_DETECTOR_MODEL_ID)).asRoot());
        models.put(CUSTOM_MODEL_DATA_219_STATE, model(CUSTOM_MODEL_DATA_219_MODEL_ID));
        models.put(CUSTOM_MODEL_DATA_220_STATE, model(CUSTOM_MODEL_DATA_220_MODEL_ID));
        models.put(CUSTOM_MODEL_DATA_273_STATE, model(CUSTOM_MODEL_DATA_273_MODEL_ID));
        models.put(CUSTOM_MODEL_DATA_274_STATE, model(CUSTOM_MODEL_DATA_274_MODEL_ID));
        models.put(CUSTOM_MODEL_DATA_275_STATE, model(CUSTOM_MODEL_DATA_275_MODEL_ID));
        models.put(CUSTOM_MODEL_DATA_276_STATE, model(CUSTOM_MODEL_DATA_276_MODEL_ID));
        models.put(PUMPKIN_BOMB_STATE, model(PUMPKIN_BOMB_MODEL_ID));
        models.put(PUMPKIN_BOMB_STATE.setValue(NoteBlock.POWERED, true), model(PUMPKIN_BOMB_MODEL_ID));
        models.put(TEDDYBEAR_STATE, model(TEDDYBEAR_MODEL_ID));
        models.put(TEDDYBEAR_STATE.setValue(NoteBlock.POWERED, true), model(TEDDYBEAR_MODEL_ID));
        models.put(LABOTOMY_TABLE_STATE, model(LABOTOMY_TABLE_MODEL_ID));
        models.put(LABOTOMY_TABLE_STATE.setValue(NoteBlock.POWERED, true), model(LABOTOMY_TABLE_MODEL_ID));
        models.put(BOOM_BLOCK_STATE, model(BOOM_BLOCK_MODEL_ID));
        models.put(BOOM_BLOCK_STATE.setValue(NoteBlock.POWERED, true), model(BOOM_BLOCK_MODEL_ID));
        models.put(BOX_OF_CHOCOLATES_STATE, model(BOX_OF_CHOCOLATES_MODEL_ID));
        models.put(BOX_OF_CHOCOLATES_STATE.setValue(NoteBlock.POWERED, true), model(BOX_OF_CHOCOLATES_MODEL_ID));
        models.put(LOCKBOXNEW_STATE, model(LOCKBOXNEW_MODEL_ID));
        models.put(LOCKBOXNEW_STATE.setValue(NoteBlock.POWERED, true), model(LOCKBOXNEW_MODEL_ID));
        models.forEach(context::setModel);
    }

    private static void resolveDaylightDetector(BlockStateResolver.Context context) {
        var models=new java.util.IdentityHashMap<BlockState, net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot>();
        if (context.block() != Blocks.DAYLIGHT_DETECTOR) {
            return;
        }
        for (BlockState state : Blocks.DAYLIGHT_DETECTOR.getStateDefinition().getPossibleStates()) {
            models.put(state, model(DAYLIGHT_DETECTOR_MODEL_ID));
            if (!state.getValue(DaylightDetectorBlock.INVERTED)) {
                models.put(state, model(CUSTOM_MODEL_DATA_273_MODEL_ID));
            }
        }
        models.forEach(context::setModel);
    }

    private static void resolveBarrier(BlockStateResolver.Context context) {
        if (context.block() != Blocks.BARRIER) {
            return;
        }
        for (BlockState state : Blocks.BARRIER.getStateDefinition().getPossibleStates()) {
            context.setModel(state, model(CUSTOM_MODEL_DATA_250_MODEL_ID));
        }
    }

    private static BlockStateModel.UnbakedRoot model(Identifier id) {
        return new SingleVariant.Unbaked(new Variant(id)).asRoot();
    }
}
