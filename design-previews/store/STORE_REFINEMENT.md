# Store refinement

The neighbouring `axialclientwebsite` source and rebuilt `dist` now use compact
category navigation, readable product and checkout text, restrained borders,
and fewer decorative effects. The download pitch and promotional checkout
heading are removed. Existing banner artwork/configuration, product data,
models, prices, purchase IDs and checkout behavior are preserved.

Upload website `dist` as usual, or merge `output/store-design-update.zip` into
the website root. The ZIP also carries the latest nametag artwork previews and
3D Glasses assets, so these pending frontend changes ship together.

Storefront and all 19 model asset checks passed. Webpack production build passed
with its existing bundle size warnings. The built page served successfully over local HTTP. HTML checks verified the
banner and retained checkout hooks. Visual browser checks were unavailable
because the computer-use browser host was unavailable.

Pet catalogue cards now draw only the pet, centred on bounds from every
animation frame. Opening a product keeps the full spaceman/shoulder-pet view.
Camera checks cover animation frames, rotation and portrait/square/wide cards.
Upload `dist` or merge `output/pet-preview-store-update.zip`.

Expanded pet views now focus slightly higher (1.2 instead of 1.0), with a 2.65
vertical span to keep animated pet tops in frame while retaining the spaceman's
full body. Catalogue framing is unchanged. Upload the rebuilt `dist` or
`output/pet-full-view-store-update.zip`.

The store now uses its own `store/favicon-skull.svg` URL, copied exactly from the
main page's skull icon, to avoid browsers retaining the older star. The rebuilt
website `dist` and `output/store-skull-favicon-update.zip` contain the update.
