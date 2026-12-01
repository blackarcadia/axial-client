<?php
declare(strict_types=1);
require dirname(__DIR__).'/Feedback.php';require dirname(__DIR__).'/PlayerLookup.php';
$checks=0;
function check(bool $ok): void {global $checks;$checks++;if(!$ok)throw new RuntimeException('Player lookup check failed '.$checks);}
function rejected(callable $fn,int $status):void {try{$fn();}catch(FeedbackError $e){check($e->status===$status);return;}throw new RuntimeException('Expected failure');}
$id='069a79f444e94726a5befca90e38aaf5';$uuid='069a79f4-44e9-4726-a5be-fca90e38aaf5';
$never=fn()=>throw new RuntimeException('UUIDs must not use name lookup');
check(PlayerLookup::resolve(strtoupper($uuid),$never)===['uuid'=>$uuid,'name'=>null]);
check(PlayerLookup::resolve(' '.$id.' ',$never)===['uuid'=>$uuid,'name'=>null]);
$lookup=function($name)use($id){check($name==='notch');return ['id'=>$id,'name'=>'Notch'];};
check(PlayerLookup::resolve(' notch ',$lookup)===['uuid'=>$uuid,'name'=>'Notch']);
foreach(['','ab','12345678901234567','../../secret','<script>','bad name',[],null] as $bad)rejected(fn()=>PlayerLookup::resolve($bad,$never),400);
rejected(fn()=>PlayerLookup::resolve('Missing',fn()=>null),404);
foreach([[],['id'=>'invalid','name'=>'Notch'],['id'=>$id,'name'=>'OtherName'],['id'=>$id,'name'=>[]]] as $bad)rejected(fn()=>PlayerLookup::resolve('Notch',fn()=>$bad),502);
foreach(['cosmetics','developers','advent'] as $view){$html=file_get_contents(dirname(__DIR__).'/views/'.$view.'.php');check(str_contains($html,'Minecraft name or UUID'));}
$entry=file_get_contents(dirname(__DIR__).'/public/index.php');check(substr_count($entry,'PlayerLookup::resolve(')===3);
echo "PASS: $checks player name/UUID lookup, validation, profile mismatch and admin integration checks\n";
