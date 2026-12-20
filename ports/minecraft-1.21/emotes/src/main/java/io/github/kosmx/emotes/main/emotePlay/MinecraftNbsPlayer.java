package io.github.kosmx.emotes.main.emotePlay;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import io.github.kosmx.emotes.arch.screen.utils.UnsafeMannequin;
import io.github.kosmx.emotes.common.nbsplayer.NbsPlayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.raphimc.noteblocklib.model.note.Note;
import net.raphimc.noteblocklib.model.song.Song;
import net.raphimc.noteblocklib.util.TimerHack;

public class MinecraftNbsPlayer extends NbsPlayer {
   protected final AbstractClientPlayerEntity avatar;

   public MinecraftNbsPlayer(PlayerAnimationController controller, Song song) {
      super(song, controller);
      this.avatar = controller.getAvatar();
   }

   public void start(int delay, int tick) {
      TimerHack.ENABLED = false;
      super.start(delay, tick);
   }

   @Override
   protected boolean shouldTick() {
      if (this.avatar instanceof UnsafeMannequin) {
         return super.shouldTick();
      } else {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (!this.avatar.isRemoved() && (mc.player == null || !this.avatar.isInvisibleTo(mc.player))) {
            return !mc.isPaused() && super.shouldTick();
         } else {
            this.stop();
            return false;
         }
      }
   }

   @Override
   protected void playNote(Note note) {
      SoundInstance sound = InstrumentConventer.getInstrument(note, this.avatar.getPos());
      MinecraftClient.getInstance().execute(() -> ((io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity)this.avatar).emotecraft$playRawSound(sound));
   }
}
