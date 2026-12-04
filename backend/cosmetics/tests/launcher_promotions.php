<?php
declare(strict_types=1);
require __DIR__.'/../LauncherPromotions.php';
function check(bool $value,string $message): void {if(!$value)throw new RuntimeException($message);}
$directory=sys_get_temp_dir().'/axial-promotion-test-'.bin2hex(random_bytes(5));mkdir($directory);
try {
    $defaults=LauncherPromotions::read($directory);
    $input=$defaults;$input['title']='Winter arrivals';
    $valid=LauncherPromotions::validate($input,$defaults);
    check($valid['title']==='Winter arrivals','Editable title');
    foreach(['javascript:alert(1)','http://example.com/','https://user:pass@example.com/'] as $url){
        $bad=$input;$bad['link']=$url;
        try{LauncherPromotions::validate($bad,$defaults);throw new RuntimeException('Unsafe URL accepted');}catch(InvalidArgumentException $expected){}
    }
    $bad=$input;$bad['title']=str_repeat('x',81);
    try{LauncherPromotions::validate($bad,$defaults);throw new RuntimeException('Long title accepted');}catch(InvalidArgumentException $expected){}
    LauncherPromotions::save($directory,$input,[]);
    check(LauncherPromotions::read($directory)['title']==='Winter arrivals','Saved copy');
    check(LauncherPromotions::read($directory)['banner']===$defaults['banner'],'Text-only saves preserve banner');
    $invalid=$directory.'/bad.png';file_put_contents($invalid,'<?php echo "not an image";');
    try{LauncherPromotions::imageType($invalid);throw new RuntimeException('Invalid image accepted');}catch(InvalidArgumentException $expected){}
    $input['slide']='2';$input['enabled']='1';$input['title']='Third slide';
    LauncherPromotions::save($directory,$input,[]);
    $slides=LauncherPromotions::slides($directory);
    check(count($slides)===5&&$slides[0]['enabled']&&$slides[2]['enabled'],'Five slots, independent enabling');
    check($slides[0]['title']==='Winter arrivals'&&$slides[2]['title']==='Third slide','Each slide retains its own wording');
    unset($input['enabled']);LauncherPromotions::save($directory,$input,[]);
    check(!LauncherPromotions::slides($directory)[2]['enabled'],'Disable a single slide');
    $input['slide']='0';
    try{LauncherPromotions::save($directory,$input,[]);throw new RuntimeException('All slides disabled');}catch(InvalidArgumentException $expected){}
    $input['enabled']='1';
    $before=file_get_contents($directory.'/promotion.json');
    try{LauncherPromotions::save($directory,$input,['error'=>UPLOAD_ERR_INI_SIZE]);throw new RuntimeException('Failed upload accepted');}catch(InvalidArgumentException $expected){}
    check(file_get_contents($directory.'/promotion.json')===$before,'Failed upload preserves live promotion');
    $promotionBefore=file_get_contents($directory.'/promotion.json');
    check(!LauncherPromotions::christmas($directory),'Original style is the default');
    LauncherPromotions::saveStyle($directory,true);
    check(LauncherPromotions::christmas($directory),'Christmas switch enabled');
    LauncherPromotions::saveStyle($directory,false);
    check(!LauncherPromotions::christmas($directory),'Original style restored');
    check(file_get_contents($directory.'/promotion.json')===$promotionBefore,'Style switch preserves all promotion slides');
    echo "Launcher promotion tests passed\n";
} finally {foreach(glob($directory.'/*') as $path)unlink($path);if(is_file($directory.'/.promotion.lock'))unlink($directory.'/.promotion.lock');rmdir($directory);}
