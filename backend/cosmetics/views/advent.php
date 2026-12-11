<section class="panel"><div class="panel-heading"><div><h2>Calendar visibility</h2><p>Hiding removes the calendar for everyone and blocks all claims. Open calendars close after the next client refresh (within 60 seconds). Rewards and existing claims are preserved.</p></div></div>
<?php $adventVisible=AdventCalendar::visible($db); ?>
<p>Currently: <strong><?=$adventVisible?'Shown to everyone':'Hidden for everyone'?></strong></p>
<form method="post"><?php admin_csrf()?><input type="hidden" name="action" value="advent_visibility"><input type="hidden" name="visible" value="<?=$adventVisible?'0':'1'?>"><button class="primary"><?=$adventVisible?'Hide calendar for everyone':'Show calendar for everyone'?></button></form></section>
<section class="panel"><div class="panel-heading"><div><h2>12 Days of Axial</h2><p>14–25 December. Available to all players. One door unlocks daily at midnight UTC, starting December 14. Earlier doors remain claimable afterwards.</p></div></div>
<form method="post"><?php admin_csrf()?><input type="hidden" name="action" value="advent_configure"><div class="form-grid">
<?php for($day=1;$day<=12;$day++):?><label>Day <?=$day?> · <?=$day+13?> December<select required name="rewards[]"><option value="">Choose a cosmetic</option><?php foreach($catalog as $id=>$cosmetic):?><option value="<?=h($id)?>" <?=($dashboard['advent']['days'][$day-1]??'')===$id?'selected':''?>><?=h($cosmetic['name'].' · '.($cosmetic['category']??'Cosmetics'))?></option><?php endforeach?></select></label><?php endfor?>
</div><button class="primary">Save twelve rewards</button></form></section>

<section class="panel"><div class="panel-heading"><div><h2>Reset a player’s calendar</h2><p>Reopen every claimed door for this player in the current season. Useful for testing the opening animations and rewards again.</p></div></div>
<form method="post"><?php admin_csrf()?><input type="hidden" name="action" value="advent_reset">
<label>Minecraft name or UUID<input name="uuid" required maxlength="36" placeholder="PlayerName or Minecraft UUID"></label>
<p>This removes this season’s advent claims and any cosmetic access supplied only by those claims. Purchases, manual grants, redeemed codes, other seasons and other players are preserved. Close and reopen the calendar afterwards.</p>
<label><input type="checkbox" name="confirm_reset" value="yes" required> Reset this player’s claimed doors and advent-only rewards.</label>
<div class="form-footer"><button class="primary">Reset player calendar</button></div></form></section>
