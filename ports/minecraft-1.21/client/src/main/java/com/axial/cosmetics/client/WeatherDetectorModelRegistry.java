package com.axial.cosmetics.client;

import net.fabricmc.fabric.api.client.model.loading.v1.BlockStateResolver;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DaylightDetectorBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.enums.NoteBlockInstrument;



import net.minecraft.util.Identifier;

public final class WeatherDetectorModelRegistry {
    private static final Identifier NOTE_BLOCK_MODEL_ID = Identifier.of("minecraft", "block/note_block");
    private static final Identifier DAYLIGHT_DETECTOR_MODEL_ID = Identifier.of("minecraft", "block/daylight_detector");
    private static final Identifier WEATHER_DETECTOR_MODEL_ID = Identifier.of("minecraft", "block/custom/weatherdetector");
    private static final Identifier CUSTOM_MODEL_DATA_219_MODEL_ID = Identifier.of("minecraft", "block/custom/coin_converter");
    private static final Identifier CUSTOM_MODEL_DATA_220_MODEL_ID = Identifier.of("minecraft", "block/custom/custom_model_data_220");
    private static final Identifier CUSTOM_MODEL_DATA_250_MODEL_ID = Identifier.of("minecraft", "block/custom/custom_model_data_250");
    private static final Identifier CUSTOM_MODEL_DATA_273_MODEL_ID = Identifier.of("axial_cosmetics", "block/custom/custom_model_data_273");
    private static final Identifier CUSTOM_MODEL_DATA_274_MODEL_ID = Identifier.of("axial_cosmetics", "block/custom/custom_model_data_274");
    private static final Identifier CUSTOM_MODEL_DATA_275_MODEL_ID = Identifier.of("axial_cosmetics", "block/custom/custom_model_data_275");
    private static final Identifier CUSTOM_MODEL_DATA_276_MODEL_ID = Identifier.of("axial_cosmetics", "block/custom/custom_model_data_276");
    private static final Identifier PUMPKIN_BOMB_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/pumpkinbomb");
    private static final Identifier TEDDYBEAR_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/teddybear");
    private static final Identifier LABOTOMY_TABLE_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/labotomytable");
    private static final Identifier BOOM_BLOCK_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/boomblock");
    private static final Identifier BOX_OF_CHOCOLATES_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/lockboxnew");
    private static final Identifier LOCKBOXNEW_MODEL_ID =
            Identifier.of("axial_cosmetics", "block/custom/lockboxnew");
    private static final net.minecraft.block.BlockState WEATHER_DETECTOR_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 8)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState PUMPKIN_BOMB_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 15)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState TEDDYBEAR_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 17)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState LABOTOMY_TABLE_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 16)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState BOOM_BLOCK_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 19)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState BOX_OF_CHOCOLATES_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 16)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState LOCKBOXNEW_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 18)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_219_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 7)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_273_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 10)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_274_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 13)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_220_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 9)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_275_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 11)
            .with(NoteBlock.POWERED, false);
    private static final net.minecraft.block.BlockState CUSTOM_MODEL_DATA_276_STATE = Blocks.NOTE_BLOCK.getDefaultState()
            .with(NoteBlock.INSTRUMENT, NoteBlockInstrument.BELL)
            .with(NoteBlock.NOTE, 12)
            .with(NoteBlock.POWERED, false);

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
        var custom=new java.util.HashMap<BlockState,Identifier>();
        custom.put(WEATHER_DETECTOR_STATE,WEATHER_DETECTOR_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_219_STATE,CUSTOM_MODEL_DATA_219_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_220_STATE,CUSTOM_MODEL_DATA_220_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_273_STATE,CUSTOM_MODEL_DATA_273_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_274_STATE,CUSTOM_MODEL_DATA_274_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_275_STATE,CUSTOM_MODEL_DATA_275_MODEL_ID);
        custom.put(CUSTOM_MODEL_DATA_276_STATE,CUSTOM_MODEL_DATA_276_MODEL_ID);
        custom.put(PUMPKIN_BOMB_STATE,PUMPKIN_BOMB_MODEL_ID);
        custom.put(PUMPKIN_BOMB_STATE.with(NoteBlock.POWERED, true),PUMPKIN_BOMB_MODEL_ID);
        custom.put(TEDDYBEAR_STATE,TEDDYBEAR_MODEL_ID);
        custom.put(TEDDYBEAR_STATE.with(NoteBlock.POWERED, true),TEDDYBEAR_MODEL_ID);
        custom.put(LABOTOMY_TABLE_STATE,LABOTOMY_TABLE_MODEL_ID);
        custom.put(LABOTOMY_TABLE_STATE.with(NoteBlock.POWERED, true),LABOTOMY_TABLE_MODEL_ID);
        custom.put(BOOM_BLOCK_STATE,BOOM_BLOCK_MODEL_ID);
        custom.put(BOOM_BLOCK_STATE.with(NoteBlock.POWERED, true),BOOM_BLOCK_MODEL_ID);
        custom.put(BOX_OF_CHOCOLATES_STATE,BOX_OF_CHOCOLATES_MODEL_ID);
        custom.put(BOX_OF_CHOCOLATES_STATE.with(NoteBlock.POWERED, true),BOX_OF_CHOCOLATES_MODEL_ID);
        custom.put(LOCKBOXNEW_STATE,LOCKBOXNEW_MODEL_ID);
        custom.put(LOCKBOXNEW_STATE.with(NoteBlock.POWERED, true),LOCKBOXNEW_MODEL_ID);
        for(BlockState state:Blocks.NOTE_BLOCK.getStateManager().getStates())
            context.setModel(state,context.getOrLoadModel(custom.getOrDefault(state,NOTE_BLOCK_MODEL_ID)));
    }

    private static void resolveDaylightDetector(BlockStateResolver.Context context) {
        for(BlockState state:Blocks.DAYLIGHT_DETECTOR.getStateManager().getStates())
            context.setModel(state,context.getOrLoadModel(state.get(DaylightDetectorBlock.INVERTED)?DAYLIGHT_DETECTOR_MODEL_ID:CUSTOM_MODEL_DATA_273_MODEL_ID));
    }
    private static void resolveBarrier(BlockStateResolver.Context context) {
        for(BlockState state:Blocks.BARRIER.getStateManager().getStates())
            context.setModel(state,context.getOrLoadModel(CUSTOM_MODEL_DATA_250_MODEL_ID));
    }
}
