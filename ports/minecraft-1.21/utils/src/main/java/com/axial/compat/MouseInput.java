package com.axial.compat;
public record MouseInput(int button,int modifiers) implements AbstractInput {
    @Override public int getKeycode(){return button;}
}
