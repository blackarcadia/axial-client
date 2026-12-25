package com.axial.cosmetics.client;

/** A click selects an item; a deliberate drag rotates the mannequin instead. */
final class WardrobePreviewGesture {
    private WardrobeItem pressed;
    private double distance;
    void press(WardrobeItem item){pressed=item;distance=0;}
    boolean drag(double dx,double dy){distance+=Math.hypot(dx,dy);return distance>4;}
    WardrobeItem release(){var item=distance<=4?pressed:null;pressed=null;return item;}
}
