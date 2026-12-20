package io.github.kosmx.emotes.arch.screen.widget;
import com.axial.compat.AbstractInput;


import com.axial.compat.MouseInput;

public interface FastChooseController {
   boolean doHoverPart(IChooseElement var1);

   boolean isValidClickButton(MouseInput var1);

   boolean onClick(IChooseElement var1, AbstractInput var2, boolean var3);

   boolean doesShowInvalid();

   boolean supportsKeyboardNavigation();
}
