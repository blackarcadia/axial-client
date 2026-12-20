package io.github.kosmx.emotes.arch.gui.screen;

import com.mojang.serialization.Codec;
import io.github.kosmx.emotes.PlatformTools;
import io.github.kosmx.emotes.arch.screen.EmoteMenu;
import io.github.kosmx.emotes.arch.screen.ExportMenu;
import io.github.kosmx.emotes.common.SerializableConfig;
import io.github.kosmx.emotes.server.config.Serializer;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.OptionListWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.option.SimpleOption.PotentialValuesBasedCallbacks;
import net.minecraft.client.option.SimpleOption.TooltipFactory;
import net.minecraft.client.option.SimpleOption.ValidatingIntSliderCallbacks;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

public class ConfigScreen extends GameOptionsScreen {
   private static final Text TITLE = Text.translatable("emotecraft.otherconfig");
   private static final Text CATEGORY_GENERAL = Text.translatable("emotecraft.otherconfig.category.general");
   private static final Text CATEGORY_EXPERT = Text.translatable("emotecraft.otherconfig.category.expert");
   private static final Text CATEGORY_LEGACY = Text.translatable("emotecraft.otherconfig.category.legacy");
   private static final Text RESET_CONFIG_TITLE = Text.translatable("emotecraft.resetConfig.title");
   private static final Text RESET_CONFIG_MSG = Text.translatable("emotecraft.resetConfig.message");
   private static final Text EXPORT = Text.translatable("emotecraft.options.export");

   public ConfigScreen(Screen parent) {
      super(parent, MinecraftClient.getInstance().options, TITLE);
   }

   protected void addOptions() {
      assert this.body != null;

      this.body.addAll(Collections.singletonList(new TextWidget(CATEGORY_GENERAL, this.textRenderer)));
      PlatformTools.getConfig().basics.forEach(entry -> this.addConfigEntry((SerializableConfig.ConfigEntry<?>)entry, this.body));
      this.body.addAll(Collections.singletonList(new TextWidget(CATEGORY_EXPERT, this.textRenderer)));
      PlatformTools.getConfig().expert.forEach(entry -> this.addConfigEntry((SerializableConfig.ConfigEntry<?>)entry, this.body));
      this.body.addAll(Collections.singletonList(new TextWidget(CATEGORY_LEGACY, this.textRenderer)));
      PlatformTools.getConfig().legacy.forEach(entry -> this.addConfigEntry((SerializableConfig.ConfigEntry<?>)entry, this.body));
   }

   protected void initFooter() {
      DirectionalLayoutWidget linearLayout = (DirectionalLayoutWidget)this.layout.addFooter(DirectionalLayoutWidget.horizontal().spacing(8));
      linearLayout.add(
         ButtonWidget.builder(EmoteMenu.RESET, button -> this.client.setScreen(new ConfirmScreen(this::resetAll, RESET_CONFIG_TITLE, RESET_CONFIG_MSG)))
            .width(120)
            .build()
      );
      linearLayout.add(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close()).build());
      linearLayout.add(ButtonWidget.builder(EXPORT, button -> this.client.setScreen(new ExportMenu(this))).width(120).build());
   }

   private <T> void addConfigEntry(SerializableConfig.ConfigEntry<T> entry, OptionListWidget options) {
      if (entry.showEntry() || PlatformTools.getConfig().showHiddenConfig.get()) {
         TooltipFactory<?> tooltip;
         if (entry.hasTooltip) {
            tooltip = bx -> Tooltip.of(Text.translatable("emotecraft.otherconfig." + entry.getName() + ".tooltip"));
         } else {
            tooltip = SimpleOption.emptyTooltip();
         }

         if (entry.get() instanceof Boolean b) {
            options.addSingleOptionEntry(SimpleOption.ofBoolean("emotecraft.otherconfig." + entry.getName(), (TooltipFactory<Boolean>)(Object)tooltip, b, aBoolean -> entry.set((T)aBoolean)));
         } else if (entry instanceof SerializableConfig.FloatConfigEntry floatEntry) {
            int mapSize = 1024;
            double range = floatEntry.max - floatEntry.min;
            DecimalFormat formatter = new DecimalFormat("0.00");
            Function<Integer, Double> i2d = integer -> (double)integer.intValue() / mapSize * range + floatEntry.min;
            Function<Double, Integer> d2i = aDouble -> (int)((aDouble - floatEntry.min) / range * mapSize);
            options.addSingleOptionEntry(
               new SimpleOption<Integer>(
                  "emotecraft.otherconfig." + floatEntry.getName(),
                  (TooltipFactory<Integer>)(Object)tooltip,
                  (component, object) -> GameOptions.getGenericValueText(component, Text.literal(formatter.format(floatEntry.getTextVal()))),
                  new ValidatingIntSliderCallbacks(0, mapSize),
                  Codec.DOUBLE.xmap(d2i, i2d),
                  d2i.apply(floatEntry.getConfigVal()),
                  integer -> floatEntry.setConfigVal(i2d.apply(integer))
               )
            );
         } else if (entry instanceof SerializableConfig.EnumConfigEntry<?> enumEntry) {
            this.addEnumEntry(options, tooltip, enumEntry);
         }
      }
   }

   private <T extends Enum<T>> void addEnumEntry(OptionListWidget options, TooltipFactory<?> tooltip, SerializableConfig.EnumConfigEntry<T> entry) {
      Class<T> enumClass = entry.getEnumClass();
      T[] values = (T[])enumClass.getEnumConstants();
      Codec<T> codec = Codec.STRING.xmap(s -> Enum.valueOf(enumClass, s), Object::toString);
      options.addSingleOptionEntry(
         new SimpleOption<T>(
            "emotecraft.otherconfig." + entry.getName(),
            (TooltipFactory<T>)(Object)tooltip,
            (component, value) -> Text.literal(value.name()),
            new PotentialValuesBasedCallbacks<T>(List.of(values), codec),
            codec,
            entry.get(),
            entry::set
         )
      );
   }

   private void resetAll(boolean bl) {
      if (bl) {
         PlatformTools.getConfig().iterate(SerializableConfig.ConfigEntry::resetToDefault);
      }

      this.client.setScreen(this);
   }

   public void removed() {
      Serializer.INSTANCE.saveConfig();
   }
}
