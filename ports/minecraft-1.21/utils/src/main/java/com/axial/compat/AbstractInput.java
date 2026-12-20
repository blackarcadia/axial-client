package com.axial.compat;

/** Keyboard or mouse activation delivered to Axial/Emotecraft controls. */
public interface AbstractInput {
    int getKeycode();
    int modifiers();
    default boolean isLeft(){return getKeycode()==263;}
    default boolean isRight(){return getKeycode()==262;}
}
