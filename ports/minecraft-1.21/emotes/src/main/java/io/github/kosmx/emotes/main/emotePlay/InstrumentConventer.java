package io.github.kosmx.emotes.main.emotePlay;

import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.main.emotePlay.instances.SoundDirectInstance;
import io.github.kosmx.emotes.main.emotePlay.instances.SoundEventInstance;
import java.io.File;
import java.util.Locale;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.raphimc.noteblocklib.format.minecraft.MinecraftInstrument;
import net.raphimc.noteblocklib.format.nbs.model.NbsCustomInstrument;
import net.raphimc.noteblocklib.model.note.Instrument;
import net.raphimc.noteblocklib.model.note.Note;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class InstrumentConventer {
   public static SoundInstance getInstrument(Note note, Vec3d pos) {
      Instrument rawInstrument = note.getInstrument();
      if (rawInstrument instanceof MinecraftInstrument instrument) {
         NoteBlockInstrument noteBlock = convertToNoteBlock(instrument.mcId(), instrument.mcSoundName());
         return createForNoteBlock(noteBlock, pos, note.getVolume(), note.getPitch());
      } else if (rawInstrument instanceof NbsCustomInstrument instrument) {
         String file = instrument.getSoundFilePathOr("").replace(File.separatorChar, '/');
         if (file.endsWith(".ogg")) {
            file = file.substring(0, file.length() - 4);
         }

         file = file.replace("Custom/", "").toLowerCase(Locale.ROOT);
         Identifier sound = parseSoundFile(MinecraftClient.getInstance().getResourceManager(), file);
         if (sound != null) {
            return new SoundDirectInstance(sound, note.getVolume(), note.getPitch(), pos);
         } else {
            SoundEvent event = parseSoundName(instrument.getNameOr(""));
            if (event != null) {
               return new SoundEventInstance(event, note.getVolume(), note.getPitch(), pos);
            } else {
               CommonData.LOGGER.warn("Failed parse custom instrument: name={}, file={}", instrument.getNameOr(""), file);
               return new SoundDirectInstance(SoundManager.MISSING_SOUND, note.getVolume(), note.getPitch(), pos);
            }
         }
      } else {
         CommonData.LOGGER.warn("Unsupported instrument type: {}", rawInstrument == null ? null : rawInstrument.getClass().getName());
         return createForNoteBlock(NoteBlockInstrument.HARP, pos, note.getVolume(), note.getPitch());
      }
   }

   private static NoteBlockInstrument convertToNoteBlock(int mcId, String mcSoundName) {
      NoteBlockInstrument[] instruments = NoteBlockInstrument.values();

      for (NoteBlockInstrument instrument : instruments) {
         boolean soundEventMatch = false;

         try {
            soundEventMatch = mcSoundName.equalsIgnoreCase(((SoundEvent)instrument.getSound().value()).getId().getPath());
         } catch (Exception var9) {
         }

         if (soundEventMatch || mcSoundName.equalsIgnoreCase("block.note_block." + instrument.asString())) {
            return instrument;
         }
      }

      return mcId >= 0 && mcId < instruments.length ? instruments[mcId] : NoteBlockInstrument.HARP;
   }

   private static SoundInstance createForNoteBlock(NoteBlockInstrument instrument, Vec3d pos, float volume, float pitch) {
      return new SoundEventInstance((SoundEvent)instrument.getSound().value(), volume, pitch, pos);
   }

   @Nullable
   public static Identifier parseSoundFile(ResourceManager manager, String file) {
      Identifier first = Identifier.tryParse(file);
      if (first != null && manager.getResource(Sound.FINDER.toResourcePath(first)).isPresent()) {
         return first;
      } else {
         int namespaceIndex = file.indexOf("/");
         String namespace = namespaceIndex != -1 ? file.substring(0, namespaceIndex) : file;
         String path = namespaceIndex != -1 && file.startsWith(namespace) ? file.substring(namespace.length() + 1) : file;
         Identifier second = Identifier.tryParse(namespace, path);
         return second != null && manager.getResource(Sound.FINDER.toResourcePath(second)).isPresent() ? second : null;
      }
   }

   @Nullable
   public static SoundEvent parseSoundName(@NotNull String name) {
      Identifier first = Identifier.tryParse(name);
      if (first != null && Registries.SOUND_EVENT.containsId(first)) {
         return (SoundEvent)Registries.SOUND_EVENT.get(first);
      } else {
         return name.contains(".firework.") ? parseSoundName(name.replace(".firework.", ".firework_rocket.")) : null;
      }
   }
}
