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
