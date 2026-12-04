<?php
declare(strict_types=1);

final class LauncherPromotions {
    private const DEFAULTS=[
        'eyebrow'=>'AXIAL COSMETICS','title'=>'Make your mark.',
        'description'=>'Stand out with pets, headwear, backpacks & nametags.',
        'button'=>'Explore cosmetics ↗','link'=>'https://axialclient.com/store/',
        'banner'=>'cosmetics-banner.png',
    ];
    public static function christmas(string $directory): bool {
        $path=$directory.'/style.json';
        if(!is_file($path))return false;
        $style=json_decode(file_get_contents($path),true);
        return is_array($style)&&($style['christmas']??false)===true;
    }
    public static function saveStyle(string $directory,bool $christmas): void {
        $temporary=tempnam($directory,'.style-');
        if($temporary===false)throw new RuntimeException('Could not prepare launcher style.');
        try {
            if(file_put_contents($temporary,json_encode(['christmas'=>$christmas],JSON_THROW_ON_ERROR)."\n",LOCK_EX)===false)
                throw new RuntimeException('Could not save launcher style.');
            chmod($temporary,0644);
            if(!rename($temporary,$directory.'/style.json'))throw new RuntimeException('Could not publish launcher style.');
        } finally {if(is_file($temporary))unlink($temporary);}
    }
    public static function read(string $directory): array {
        $path=$directory.'/promotion.json';
        if(!is_file($path))return self::DEFAULTS;
        $data=json_decode(file_get_contents($path),true,16,JSON_THROW_ON_ERROR);
        return array_replace(self::DEFAULTS,is_array($data)?$data:[]);
    }
    public static function slides(string $directory): array {
        $root=self::read($directory);
        $stored=$root['slides']??[array_replace(self::DEFAULTS,$root,['enabled'=>true])];
        if(!is_array($stored)||count($stored)>5)throw new RuntimeException('Invalid promotion slides.');
        $slides=[];
        for($index=0;$index<5;$index++){
            $defaults=array_replace(self::DEFAULTS,['enabled'=>false,'banner'=>'']);
            $slides[]=array_replace($defaults,is_array($stored[$index]??null)?$stored[$index]:[]);
        }
        return $slides;
    }
    public static function validate(array $input,array $current): array {
        $data=$current;
        foreach(['eyebrow'=>40,'title'=>80,'description'=>180,'button'=>32,'link'=>2048] as $field=>$limit){
            $value=$input[$field]??null;
            if(!is_string($value)||trim($value)===''||!preg_match('//u',$value)
                ||(preg_match_all('/./us',trim($value))+preg_match_all('/[\x{10000}-\x{10FFFF}]/u',trim($value)))>$limit)
                throw new InvalidArgumentException('Enter valid '.$field.' text (maximum '.$limit.' characters).');
            $data[$field]=trim($value);
        }
        $url=parse_url($data['link']);
        if(!filter_var($data['link'],FILTER_VALIDATE_URL)||!is_array($url)
            ||strtolower($url['scheme']??'')!=='https'||empty($url['host'])||isset($url['user'])||isset($url['pass']))
            throw new InvalidArgumentException('The button destination must be a full HTTPS URL.');
        return $data;
    }
    public static function imageType(string $path): string {
        if(!is_file($path)||filesize($path)>8*1024*1024)throw new InvalidArgumentException('Choose a PNG or JPEG banner no larger than 8 MB.');
        $image=@getimagesize($path);
        if(!$image||!in_array($image[2],[IMAGETYPE_PNG,IMAGETYPE_JPEG],true))
            throw new InvalidArgumentException('The uploaded file must be a valid PNG or JPEG image.');
        if($image[0]<1||$image[1]<1||$image[0]>4096||$image[1]>2048||$image[0]*$image[1]>8388608)
            throw new InvalidArgumentException('Banner dimensions must be at most 4096 × 2048 pixels (8 megapixels).');
        return $image[2]===IMAGETYPE_PNG?'png':'jpg';
    }
    public static function save(string $directory,array $input,array $upload): void {
        $slot=filter_var($input['slide']??0,FILTER_VALIDATE_INT);
        if($slot===false||$slot<0||$slot>4)throw new InvalidArgumentException('Choose slide 1–5.');
        $lock=fopen($directory.'/.promotion.lock','c');
        if(!$lock||!flock($lock,LOCK_EX))throw new RuntimeException('Could not lock promotion settings.');
        try {
        $slides=self::slides($directory);
        $data=self::validate($input,$slides[$slot]);
        $data['enabled']=isset($input['slide'])?($input['enabled']??null)==='1':true;
        $slides[$slot]=$data;
        if(!array_filter($slides,fn($slide)=>$slide['enabled']===true))
            throw new InvalidArgumentException('Keep at least one slide enabled.');
        $error=$upload['error']??UPLOAD_ERR_NO_FILE;
        $newFile=null;$temporary=null;
        try {
            if($error!==UPLOAD_ERR_NO_FILE){
                if($error!==UPLOAD_ERR_OK)throw new InvalidArgumentException('The upload failed. Choose a PNG or JPEG banner no larger than 8 MB.');
                $path=$upload['tmp_name']??'';
                if(!is_string($path)||!is_uploaded_file($path))throw new InvalidArgumentException('Choose a valid banner upload.');
                $extension=self::imageType($path);
                // Never use the submitted filename as a filesystem path.
                $filename='banner-'.bin2hex(random_bytes(12)).'.'.$extension;
                $newFile=$directory.'/'.$filename;
                if(!move_uploaded_file($path,$newFile))throw new RuntimeException('Could not store the banner.');
                chmod($newFile,0644);
                $data['banner']=$filename;
            }
            $slides[$slot]=$data;
            $first=array_values(array_filter($slides,fn($slide)=>$slide['enabled']===true))[0];
            $data=array_replace($first,['slides'=>$slides]);
            $temporary=tempnam($directory,'.promotion-');
            if($temporary===false)throw new RuntimeException('Could not prepare promotion settings.');
            $json=json_encode($data,JSON_PRETTY_PRINT|JSON_UNESCAPED_SLASHES|JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR)."\n";
            if(file_put_contents($temporary,$json,LOCK_EX)===false)throw new RuntimeException('Could not save promotion settings.');
            chmod($temporary,0644);
            if(!rename($temporary,$directory.'/promotion.json'))throw new RuntimeException('Could not publish the promotion.');
        } catch(Throwable $error){
            if($temporary&&is_file($temporary))unlink($temporary);
            if($newFile&&is_file($newFile))unlink($newFile);
            throw $error;
        }
        } finally {flock($lock,LOCK_UN);fclose($lock);}
    }
}
