# Movable boss bars

Open **Move Elements** and drag each **Boss bar 1**, **Boss bar 2**, etc.
The bar and its title move together. All active boss bars have separate hit boxes
and positions. When no server bars are present, two example bars allow layout
setup. Alt disables snapping; Ctrl-click cycles overlapping HUD elements, using
the same controls as the other movable HUDs.

Positions save on drag release and when leaving the editor, in
`config/axial-cosmetics-boss-bars.json`. They are included in client profiles.
Screen resizing and changing title widths clamp the displayed position without
replacing the saved coordinates. Native textures, colors, notches and animated
progress are reused; boss-related fog, sky and music remain controlled by vanilla.

Positions belong to numbered slots. Active server UUIDs retain their slot when
another bar disappears or the bar's name changes. A new bar takes the lowest free
slot. Across reconnections, newly generated server bars reuse the saved slots in
arrival order. This avoids saving transient server UUIDs or matching changing titles.

Tests cover independent positions, save/reload, resize clamping, slot survival,
slot reuse, profile inclusion and packaged vanilla/mixin target compatibility.
Live in-game visual and drag validation remains to be done.
