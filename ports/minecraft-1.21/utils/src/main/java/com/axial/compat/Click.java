package com.axial.compat;
/** Local pointer event for controls using the original 1.21 primitive callbacks. */
public record Click(double x,double y,MouseInput buttonInfo) implements AbstractInput {
    public Click(double x,double y,int button){this(x,y,new MouseInput(button,0));}
    @Override public int getKeycode(){return buttonInfo.getKeycode();}
    @Override public int modifiers(){return buttonInfo.modifiers();}
    public int button(){return buttonInfo.button();}
}
