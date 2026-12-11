<?php
declare(strict_types=1);
final class AdventCalendar {
    private static function query(PDO $db,string $sql,array $args=[]): PDOStatement {$q=$db->prepare($sql);$q->execute($args);return $q;}
    public static function settings(PDO $db): array {
        $settings=json_decode(file_get_contents(__DIR__.'/advent.json'),true,16,JSON_THROW_ON_ERROR);
        $saved=self::query($db,"SELECT value FROM metadata WHERE name=?",['advent_rewards_'.$settings['season']])->fetchColumn();
        if($saved!==false)$settings['days']=json_decode((string)$saved,true,16,JSON_THROW_ON_ERROR);
        return $settings;
    }
    public static function visible(PDO $db): bool {
        return (string)self::query($db,"SELECT value FROM metadata WHERE name='advent_visible'")->fetchColumn()!=='0';
    }
    public static function setVisible(PDO $db,bool $visible): void {
        $db->beginTransaction();
        try {
            self::query($db,'INSERT OR REPLACE INTO metadata(name,value) VALUES(?,?)',['advent_visible',$visible?'1':'0']);
            $db->exec("UPDATE metadata SET value=CAST(value AS INTEGER)+1 WHERE name='revision'");
            self::query($db,'INSERT INTO audit(created_at,uuid,action) VALUES(?,?,?)',[time(),'admin','advent_visibility:'.($visible?'shown':'hidden')]);
            $db->commit();
        }catch(Throwable $e){$db->rollBack();throw $e;}
    }
    public static function configure(PDO $db,array $catalog,array $days): void {
        if(count($days)!==12)throw new FeedbackError('Choose a reward for each of the twelve days.',400);
        foreach($days as $id)if(!is_string($id)||!isset($catalog[$id]))throw new FeedbackError('Choose valid cosmetic rewards for all twelve days.',400);
        $settings=self::settings($db);
        self::query($db,'INSERT OR REPLACE INTO metadata(name,value) VALUES(?,?)',['advent_rewards_'.$settings['season'],json_encode(array_values($days),JSON_THROW_ON_ERROR)]);
    }
    /** Reset only this player's current-season receipts; other grant sources remain intact. */
    public static function reset(PDO $db,string $uuid): int {
        $uuid=strtolower(trim($uuid));
        if(!preg_match('/^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/D',$uuid))throw new FeedbackError('Use a full Minecraft UUID.',400);
        $season=self::settings($db)['season'];
        $db->beginTransaction();
        try {
            $db->exec("UPDATE metadata SET value=value WHERE name='revision'");
            $removed=self::query($db,'DELETE FROM advent_claims WHERE season=? AND uuid=?',[$season,$uuid])->rowCount();
            if($removed>0) {
                $db->exec("UPDATE metadata SET value=CAST(value AS INTEGER)+1 WHERE name='revision'");
                self::query($db,'INSERT INTO audit(created_at,uuid,action) VALUES(?,?,?)',[time(),$uuid,'advent_reset:'.$season.':'.$removed]);
            }
            $db->commit();return $removed;
        }catch(Throwable $e){$db->rollBack();throw $e;}
    }
    public static function migrate(PDO $db): void {
        $db->exec('CREATE TABLE IF NOT EXISTS advent_claims(season TEXT NOT NULL,uuid TEXT NOT NULL,day INTEGER NOT NULL,cosmetic TEXT NOT NULL,created_at INTEGER NOT NULL,PRIMARY KEY(season,uuid,day))');
        $sql=$db->query("SELECT sql FROM sqlite_master WHERE type='view' AND name='effective_grants'")->fetchColumn();
        if($sql&&!str_contains($sql,'advent_claims')) {
            $db->beginTransaction();
            try {$db->exec('DROP VIEW effective_grants');$db->exec($sql.' UNION SELECT uuid,cosmetic AS cape FROM advent_claims');$db->commit();}
            catch(Throwable $e){$db->rollBack();throw $e;}
        }
    }
    public static function handle(PDO $db,array $settings,array $catalog,string $action,array $body,string $uuid,?int $now=null): array {
        $now??=time();
        if(!self::visible($db))throw new FeedbackError('Calendar is hidden.',403);
        if(($settings['developerOnly']??false)&&!in_array($uuid,DeveloperRoles::members($db),true))throw new FeedbackError('Developer access required.',403);
        $season=$settings['season']??'';$days=$settings['days']??[];$start=strtotime($settings['start']??'');
        if(!is_string($season)||$season===''||count($days)!==12||$start===false)throw new FeedbackError('Calendar configuration unavailable.',503);
        $preview=($settings['developerOnly']??false)&&($settings['previewDates']??false)===true;
        $available=$preview?12:max(0,min(12,1+(int)floor(($now-$start)/86400)));
        if($action==='advent_claim') {
            $day=$body['day']??null;
            if(!is_int($day)||$day<1||$day>$available)throw new FeedbackError('This door has not opened yet.',400);
            $cosmetic=$days[$day-1];
            $db->beginTransaction();
            try {
                $db->exec("UPDATE metadata SET value=value WHERE name='revision'");
                if(!self::visible($db))throw new FeedbackError('Calendar is hidden.',403);
                if(($settings['developerOnly']??false)&&self::query($db,'SELECT uuid FROM developer_roles WHERE uuid=?',[$uuid])->fetchColumn()===false)throw new FeedbackError('Developer access required.',403);
                $existing=self::query($db,'SELECT cosmetic FROM advent_claims WHERE season=? AND uuid=? AND day=?',[$season,$uuid,$day])->fetchColumn();
                if($existing===false){
                    if(!is_string($cosmetic)||!isset($catalog[$cosmetic]))throw new FeedbackError('This day’s reward has not been configured yet.',409);
                    self::query($db,'INSERT INTO players(uuid,updated_at) VALUES(?,?) ON CONFLICT(uuid) DO UPDATE SET updated_at=excluded.updated_at',[$uuid,$now]);
                    self::query($db,'INSERT INTO advent_claims VALUES(?,?,?,?,?)',[$season,$uuid,$day,$cosmetic,$now]);
                    $db->exec("UPDATE metadata SET value=CAST(value AS INTEGER)+1 WHERE name='revision'");
                }else{$cosmetic=$existing;}
                $result=['uuid'=>$uuid,'cosmetic'=>$cosmetic,'revision'=>(int)$db->query("SELECT value FROM metadata WHERE name='revision'")->fetchColumn(),'cosmetics'=>self::query($db,'SELECT cape FROM effective_grants WHERE uuid=? ORDER BY cape',[$uuid])->fetchAll(PDO::FETCH_COLUMN)];
                $db->commit();return $result;
            }catch(Throwable $e){$db->rollBack();throw $e;}
        }
        if($action!=='advent_status')throw new FeedbackError('Unknown calendar action.',404);
        $claimed=array_map('intval',self::query($db,'SELECT day FROM advent_claims WHERE season=? AND uuid=? ORDER BY day',[$season,$uuid])->fetchAll(PDO::FETCH_COLUMN));
        return ['uuid'=>$uuid,'season'=>$season,'preview'=>$preview,'available'=>$available,'claimed'=>$claimed,'rewards'=>$days,'nextUnlock'=>$preview||$available>=12?null:$start+$available*86400,'serverTime'=>$now];
    }
}
