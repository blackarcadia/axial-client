package io.github.kosmx.emotes.arch.screen;

import com.zigythebird.playeranimcore.animation.Animation;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.common.CommonData;
import io.github.kosmx.emotes.main.EmoteHolder;
import io.github.kosmx.emotes.server.serializer.EmoteWriter;
import io.github.kosmx.emotes.server.serializer.UniversalEmoteSerializer;
import io.github.kosmx.emotes.server.serializer.type.IWriter;
import io.github.kosmx.emotes.server.services.InstanceService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.gui.widget.GridWidget.Adder;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class ExportMenu extends Screen {
   private static final Text TITLE = Text.translatable("emotecraft.options.export");
   private static final Text DATA_LOSS_MSG = Text.translatable("emotecraft.dataloss.msg");
   private static final Text DATA_LOSS_DESCR = Text.translatable("emotecraft.dataloss.descr");
   private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);
   protected final Screen parent;

   public ExportMenu(Screen parent) {
      super(TITLE);
      this.parent = parent;
   }

   public void init() {
      this.layout.addHeader(this.getTitle(), this.textRenderer);
      GridWidget gridLayout = new GridWidget();
      gridLayout.getMainPositioner().marginX(8).marginBottom(4).alignHorizontalCenter();
      Adder rowHelper = gridLayout.createAdder(2);

      for (IWriter serializer : UniversalEmoteSerializer.WRITERS) {
         rowHelper.add(ButtonWidget.builder(Text.translatable("emotecraft.export", new Object[]{serializer.getExtension()}), button -> {
            if (!serializer.possibleDataLoss()) {
               this.exportEmotesInFormat(serializer);
            } else {
               this.client.setScreen(new ConfirmScreen(choice -> {
                  if (choice) {
                     this.exportEmotesInFormat(serializer);
                  }

                  this.client.setScreen(this);
               }, DATA_LOSS_MSG, DATA_LOSS_DESCR) {
                  protected void addButtons(int y) {
                     super.addButtons(y);
                     this.disableButtons(100);
                  }
               });
            }
         }).width(200).build());
      }

      this.layout.addBody(gridLayout);
      DirectionalLayoutWidget footer = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      footer.add(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close()).build());
      footer.add(ButtonWidget.builder(EmoteMenu.OPEN_FOLDER, button -> PlatformTools.openExternalEmotesDir()).build());
      this.layout.forEachChild(x$0 -> {
         ClickableWidget var10000 = (ClickableWidget)this.addDrawableChild(x$0);
      });
      this.refreshWidgetPositions();
   }

   private void exportEmotesInFormat(IWriter format) {
      Path exportDir = InstanceService.INSTANCE.getExternalEmoteDir().resolve(format.getExtension() + "_export");

      try {
         Files.createDirectories(exportDir);
      } catch (IOException var8) {
      }

      for (EmoteHolder emoteHolder : EmoteHolder.list) {
         Animation emote = emoteHolder.getEmote();
         if (!emote.data().has("isBuiltin")) {
            CommonData.LOGGER.debug("Saving {} into {}", emoteHolder.name.getString(), format.getExtension());

            try {
               EmoteWriter.writeAnimationInFormat(emote, exportDir, format);
            } catch (Exception var7) {
               CommonData.LOGGER.warn("Failed to export!", var7);
               PlatformTools.addToast(Text.translatable("emotecraft.export.error", new Object[]{format.getExtension()}), emoteHolder.name);
            }
         }
      }

      String exportPath = InstanceService.INSTANCE.getGameDirectory().relativize(exportDir).normalize().toString().replace(File.separator, "/");
      PlatformTools.addToast(Text.translatable("emotecraft.export.done", new Object[]{format.getExtension()}), Text.literal(exportPath));
      CommonData.LOGGER.info("All emotes are saved in {} format!", format.getExtension());
   }

   protected void refreshWidgetPositions() {
      this.layout.refreshPositions();
   }

   public void close() {
      this.client.setScreen(this.parent);
   }
}
