<section class="panel"><div class="panel-heading"><div><h2>Launcher appearance</h2><p>Current style: <strong><?=$dashboard['christmas']?'Christmas':'Original'?></strong>. Switch the festive decorations on or return to the original purple launcher whenever you like.</p></div></div>
<form method="post" action="/admin?page=promotions"><?php admin_csrf()?><input type="hidden" name="action" value="launcher_style_save">
<label><input type="checkbox" name="christmas" value="1" <?=$dashboard['christmas']?'checked':''?>> Christmas style — falling snow, snowy buttons and festive details</label>
<p>Updated launchers pick up this setting within one minute. Uncheck it to restore the original look. Snow pauses in the Website view and when the launcher is minimized.</p>
<div class="form-footer"><button class="primary">Save launcher style</button></div></form></section>

<section class="panel"><div class="panel-heading"><div><h2>Promotion slideshow</h2><p>Enable up to five slides. The launcher shows enabled slides in order, changing every eight seconds. Save each slide separately. Keep at least one enabled. Open launchers refresh settings within five minutes.</p></div></div></section>
<?php foreach($dashboard['promotionSlides'] as $slot=>$promotion):
$editing=$method==='POST'&&$error&&(string)($_POST['slide']??'')===(string)$slot;
$draft=$editing?array_replace($promotion,array_filter($_POST,'is_string')):$promotion;
$enabled=$editing?($_POST['enabled']??null)==='1':($promotion['enabled']===true); ?>
<section class="panel"><div class="panel-heading"><div><h2>Slide <?=h((string)($slot+1))?> · <?=$promotion['enabled']?'Enabled':'Disabled'?></h2><p>Upload a banner and edit the promotion shown on the launcher's Play screen. Open launchers refresh within five minutes; reopening checks immediately.</p></div></div>
<form method="post" action="/admin?page=promotions" enctype="multipart/form-data">
<?php admin_csrf()?><input type="hidden" name="action" value="promotion_save">
<input type="hidden" name="slide" value="<?=$slot?>">
<label><input type="checkbox" name="enabled" value="1" <?=$enabled?'checked':''?>> Enable this slide</label>
<div class="form-grid">
<label>Small heading<input name="eyebrow" maxlength="40" required value="<?=h($draft['eyebrow'])?>"></label>
<label>Main headline<input name="title" maxlength="80" required value="<?=h($draft['title'])?>"></label>
</div>
<label>Description<textarea name="description" maxlength="180" rows="3" required><?=h($draft['description'])?></textarea></label>
<div class="form-grid">
<label>Button wording<input name="button" maxlength="32" required value="<?=h($draft['button'])?>"></label>
<label>Button destination<input name="link" type="url" maxlength="2048" required value="<?=h($draft['link'])?>" placeholder="https://axialclient.com/store/"></label>
</div>
<label>New banner<input name="banner" type="file" accept="image/png,image/jpeg"></label>
<p>PNG or JPEG, up to 8 MB. Recommended: 1880 × 384 pixels. The updated launcher fits the full image without cropping. Keep the left side quiet for the text. Leave this empty to keep the current banner.</p>
<div class="form-footer"><button class="primary">Save slide <?=h((string)($slot+1))?> <?=admin_icon('arrow')?></button><a class="button" href="/launcher/promotion.json" target="_blank" rel="noopener">View live promotion feed</a></div>
</form></section>
<section class="panel"><div class="panel-heading"><div><h2>Slide <?=h((string)($slot+1))?> banner</h2><p><?=h($promotion['title'])?> · <?=h($promotion['button'])?></p></div></div>
<?php $banner=$promotion['banner']??''; if(is_string($banner)&&$banner!==''&&!str_contains($banner,':')&&!str_contains($banner,'/')&&!str_contains($banner,'\\')):?>
<img src="/launcher/<?=h(rawurlencode($banner))?>" alt="Published launcher promotion banner" width="1080" class="promotion-banner">
<?php else:?><p>Upload a banner above, or leave it empty to use the launcher’s bundled artwork.</p><?php endif?>
<p><?=h($promotion['description'])?></p></section>

<?php endforeach?>
