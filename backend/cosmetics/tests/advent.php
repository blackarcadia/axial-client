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
rejected(fn()=>Feedback::handle($db,'advent_status',['uuid'=>$dev],$token,'test-advent'),403);
echo "PASS: $checks calendar access, dates, real grants, duplicate claims and configuration checks\n";
