<?php
declare(strict_types=1);
require dirname(__DIR__).'/Feedback.php';require dirname(__DIR__).'/DeveloperRoles.php';require dirname(__DIR__).'/RedeemCodes.php';require dirname(__DIR__).'/AdventCalendar.php';
$db=new PDO('sqlite::memory:',null,null,[PDO::ATTR_ERRMODE=>PDO::ERRMODE_EXCEPTION]);$db->exec(file_get_contents(dirname(__DIR__).'/schema.sql'));DeveloperRoles::migrate($db);RedeemCodes::migrate($db);AdventCalendar::migrate($db);
$dev='00000000-0000-4000-8000-000000000001';$player='00000000-0000-4000-8000-000000000002';DeveloperRoles::set($db,$dev,true);
$settings=['season'=>'test','developerOnly'=>true,'previewDates'=>true,'start'=>'2026-12-14T00:00:00Z','days'=>array_fill(0,12,'white_ghost')];$catalog=['white_ghost'=>['name'=>'White Ghost'],'ufo'=>['name'=>'UFO']];$checks=0;
function check(bool $condition): void {global $checks;$checks++;if(!$condition)throw new RuntimeException('Advent check failed '.$checks);}
function rejected(callable $fn,int $status):void {try{$fn();}catch(FeedbackError $ex){check($ex->status===$status);return;}throw new RuntimeException('Expected rejection');}
rejected(fn()=>AdventCalendar::handle($db,$settings,$catalog,'advent_status',[],$player),403);
$s=AdventCalendar::handle($db,$settings,$catalog,'advent_status',[],$dev);check($s['available']===12&&$s['claimed']===[]);
foreach([0,13,'1',1.5] as $day)rejected(fn()=>AdventCalendar::handle($db,$settings,$catalog,'advent_claim',['day'=>$day],$dev),400);
$empty=$settings;$empty['days'][0]=null;rejected(fn()=>AdventCalendar::handle($db,$empty,$catalog,'advent_claim',['day'=>1],$dev),409);
$first=AdventCalendar::handle($db,$settings,$catalog,'advent_claim',['day'=>1],$dev);check($first['uuid']===$dev&&$first['cosmetic']==='white_ghost'&&in_array('white_ghost',$first['cosmetics'],true));
$again=AdventCalendar::handle($db,$settings,$catalog,'advent_claim',['day'=>1],$dev);check($first===$again);check((int)$db->query('SELECT COUNT(*) FROM advent_claims')->fetchColumn()===1);
$changed=$settings;$changed['days'][0]='ufo';check(AdventCalendar::handle($db,$changed,$catalog,'advent_claim',['day'=>1],$dev)['cosmetic']==='white_ghost');
$calendar=$settings;$calendar['previewDates']=false;$start=strtotime($calendar['start']);
check(AdventCalendar::handle($db,$calendar,$catalog,'advent_status',[],$dev,$start-1)['available']===0);
check(AdventCalendar::handle($db,$calendar,$catalog,'advent_status',[],$dev,$start)['available']===1);
check(AdventCalendar::handle($db,$calendar,$catalog,'advent_status',[],$dev,$start+11*86400)['available']===12);
rejected(fn()=>AdventCalendar::handle($db,$calendar,$catalog,'advent_claim',['day'=>2],$dev,$start),400);
DeveloperRoles::set($db,$dev,false);rejected(fn()=>AdventCalendar::handle($db,$settings,$catalog,'advent_claim',['day'=>2],$dev),403);
rejected(fn()=>AdventCalendar::configure($db,$catalog,['unknown']),400);
AdventCalendar::configure($db,$catalog,array_fill(0,12,'ufo'));check(AdventCalendar::settings($db)['days']===array_fill(0,12,'ufo'));
Feedback::migrate($db);
rejected(fn()=>Feedback::handle($db,'advent_status',[], '', 'test-advent'),401);
$token=str_repeat('b',64);$q=$db->prepare('INSERT INTO feedback_sessions VALUES(?,?,?,?,?)');$q->execute([hash('sha256',$token),$player,'Player',time(),time()+3600]);
check(Feedback::handle($db,'advent_status',['uuid'=>$dev],$token,'test-advent')['uuid']===$player);
// Reset current-season receipts without disturbing other players, seasons or grant sources.
$season=AdventCalendar::settings($db)['season'];
DeveloperRoles::set($db,$dev,true);
$current=$settings;$current['season']=$season;
AdventCalendar::handle($db,$current,$catalog,'advent_claim',['day'=>1],$dev);
AdventCalendar::handle($db,$current,$catalog,'advent_claim',['day'=>2],$dev);
$db->prepare('INSERT INTO advent_claims VALUES(?,?,?,?,?)')->execute([$season,$player,1,'white_ghost',time()]);
$db->prepare('INSERT INTO grants VALUES(?,?)')->execute([$dev,'ufo']);
$revision=(int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn();
rejected(fn()=>AdventCalendar::reset($db,'invalid'),400);
check(AdventCalendar::reset($db,strtoupper($dev))===2);
check(AdventCalendar::handle($db,$current,$catalog,'advent_status',[],$dev)['claimed']===[]);
check((int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn()===$revision+1);
$q=$db->prepare('SELECT COUNT(*) FROM advent_claims WHERE season=? AND uuid=?');$q->execute([$season,$player]);check((int)$q->fetchColumn()===1);
$q->execute(['test',$dev]);check((int)$q->fetchColumn()===1);
$q=$db->prepare('SELECT COUNT(*) FROM grants WHERE uuid=? AND cape=?');$q->execute([$dev,'ufo']);check((int)$q->fetchColumn()===1);
check((int)$db->query("SELECT COUNT(*) FROM audit WHERE action LIKE 'advent_reset:%'")->fetchColumn()===1);
check(AdventCalendar::reset($db,$dev)===0);
check((int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn()===$revision+1);
check(AdventCalendar::handle($db,$current,$catalog,'advent_claim',['day'=>1],$dev)['cosmetic']==='white_ghost');
// A reward whose only source is a current-season claim is revoked by reset.
$other='00000000-0000-4000-8000-000000000003';DeveloperRoles::set($db,$other,true);
AdventCalendar::handle($db,$current,$catalog,'advent_claim',['day'=>1],$other);
check(AdventCalendar::reset($db,$other)===1);
$q=$db->prepare('SELECT COUNT(*) FROM effective_grants WHERE uuid=?');$q->execute([$other]);check((int)$q->fetchColumn()===0);
// Public rollout: normal accounts, each UTC boundary, catch-up and global visibility.
$public=$settings;$public['developerOnly']=false;$public['previewDates']=true;
$start=strtotime($public['start']);
check(AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$start-1)['available']===0);
for($day=1;$day<=12;$day++) {
 $at=$start+($day-1)*86400;
 check(AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$at)['available']===$day);
 check(AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$at-1)['available']===$day-1);
 if($day<12)rejected(fn()=>AdventCalendar::handle($db,$public,$catalog,'advent_claim',['day'=>$day+1],$player,$at),400);
}
$later=$start+40*86400;
check(AdventCalendar::handle($db,$public,$catalog,'advent_claim',['day'=>1],$player,$later)['cosmetic']==='white_ghost');
check(AdventCalendar::handle($db,$public,$catalog,'advent_claim',['day'=>12],$player,$later)['cosmetic']==='white_ghost');
check(AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$later)['nextUnlock']===null);
$beforeHide=AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$later);
$revision=(int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn();
AdventCalendar::setVisible($db,false);check(!AdventCalendar::visible($db));
check((int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn()===$revision+1);
foreach([$dev,$player] as $account)foreach(['advent_status','advent_claim'] as $action)rejected(fn()=>AdventCalendar::handle($db,$public,$catalog,$action,['day'=>2],$account,$later),403);
AdventCalendar::setVisible($db,true);check(AdventCalendar::visible($db));
check(AdventCalendar::handle($db,$public,$catalog,'advent_status',[],$player,$later)===$beforeHide);
echo "PASS: $checks calendar access, dates, real grants, duplicate claims, configuration and player reset checks\n";
