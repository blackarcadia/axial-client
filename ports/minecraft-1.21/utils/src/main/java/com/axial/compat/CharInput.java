package com.axial.compat;
public record CharInput(int codepoint, int modifiers) {
    public String asString() { return new String(Character.toChars(codepoint)); }
}
