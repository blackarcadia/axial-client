package org.axial.axialutils.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class CardNoteBlockTracker {
   private static final Identifier CARD_MODEL_ID = Identifier.ofVanilla("block/card");

   private static final ThreadLocal<Boolean> CURRENT_CARD_RENDER = ThreadLocal.withInitial(() -> false);
   private static final NoteBlockInstrument CARD_INSTRUMENT = NoteBlockInstrument.CHIME;
   private static final int CARD_NOTE = 4;
   private static final boolean CARD_POWERED = false;

   private CardNoteBlockTracker() {
   }

   public static void registerModel() {
      ModelLoadingPlugin.register(context -> context.addModels(CARD_MODEL_ID));
   }

   public static void beginBlockRender(BlockState state) {
      CURRENT_CARD_RENDER.set(isCardNoteBlockState(state));
   }

   public static void endBlockRender() {
      CURRENT_CARD_RENDER.remove();
   }

   public static BakedModel getRenderOverride(BlockState state) {
      if (Boolean.TRUE.equals(CURRENT_CARD_RENDER.get()) && isCardNoteBlockState(state)) {
         MinecraftClient client = MinecraftClient.getInstance();
         return client != null && client.getBakedModelManager() != null ? (BakedModel)((net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager)client.getBakedModelManager()).getModel(CARD_MODEL_ID) : null;
      } else {
         return null;
      }
   }

   public static boolean isCardNoteBlockState(BlockState state) {
      return state != null
         && state.isOf(Blocks.NOTE_BLOCK)
         && state.get(NoteBlock.INSTRUMENT) == CARD_INSTRUMENT
         && (Integer)state.get(NoteBlock.NOTE) == 4
         && !(Boolean)state.get(NoteBlock.POWERED);
   }
}
