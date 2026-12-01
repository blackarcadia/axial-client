<?php
declare(strict_types=1);

/** Resolve current Java Edition names before any grants or roles are changed. */
final class PlayerLookup {
    public static function resolve(mixed $input,?callable $lookup=null): array {
        if(!is_string($input))throw new FeedbackError('Enter a Minecraft name or UUID.',400);
        $input=trim($input);
        if(preg_match('/\A[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\z/i',$input))return ['uuid'=>strtolower($input),'name'=>null];
        if(preg_match('/\A[0-9a-f]{32}\z/i',$input))return ['uuid'=>self::uuid($input),'name'=>null];
        if(!preg_match('/\A[A-Za-z0-9_]{3,16}\z/',$input))throw new FeedbackError('Enter a valid Java Edition player name or Minecraft UUID.',400);
        $profile=$lookup?$lookup($input):self::fetch($input);
        if($profile===null)throw new FeedbackError('Minecraft player not found. Check their current Java Edition name or enter their UUID.',404);
        if(!is_array($profile)||!is_string($profile['id']??null)||!preg_match('/\A[0-9a-f]{32}\z/i',$profile['id'])||!is_string($profile['name']??null)||strcasecmp($input,$profile['name'])!==0)throw new FeedbackError('Minecraft lookup returned an invalid profile. Enter the UUID instead.',502);
        return ['uuid'=>self::uuid($profile['id']),'name'=>$profile['name']];
    }
    private static function uuid(string $compact): string {
        $id=strtolower($compact);return substr($id,0,8).'-'.substr($id,8,4).'-'.substr($id,12,4).'-'.substr($id,16,4).'-'.substr($id,20);
    }
    private static function fetch(string $name): ?array {
        $context=stream_context_create(['http'=>['timeout'=>5,'ignore_errors'=>true,'follow_location'=>0,'header'=>"Accept: application/json\r\nUser-Agent: AxialCosmetics-Admin/1.0\r\n"]]);
        $raw=@file_get_contents('https://api.mojang.com/users/profiles/minecraft/'.rawurlencode($name),false,$context,0,16385);
        $status=0;
        foreach($http_response_header??[] as $header)if(preg_match('/^HTTP\/\S+\s+(\d{3})/',$header,$match))$status=(int)$match[1];
        if($status===404||$status===204)return null;
        if($status!==200||$raw===false||strlen($raw)>16384)throw new FeedbackError('Minecraft name lookup is unavailable. Try again or enter the UUID.',503);
        try {$profile=json_decode($raw,true,16,JSON_THROW_ON_ERROR);}
        catch(JsonException $e){throw new FeedbackError('Minecraft lookup returned an invalid response. Enter the UUID instead.',502);}
        if(!is_array($profile))throw new FeedbackError('Minecraft lookup returned an invalid profile. Enter the UUID instead.',502);
        return $profile;
    }
}
