package org.example.launcher;

import java.io.IOException;
import java.nio.file.*;

/** Reuse only files matching the game's published checksum; never share mods or saves. */
final class SharedGameDownloads {
    interface Validator { boolean valid(Path file)throws IOException; }
    private static Path gameRoot(Path root,Path target){
        for(var version:MinecraftVersion.values()){
            Path game=version.gameDirectory(root).toAbsolutePath().normalize();
            Path file=target.toAbsolutePath().normalize();
            if(file.startsWith(game)){
                Path relative=game.relativize(file);
                if(relative.getNameCount()>1&&java.util.Set.of("assets","libraries","versions").contains(relative.getName(0).toString()))return game;
            }
        }
        return null;
    }
    private static Path cache(Path root,String checksum){
        if(checksum==null||!checksum.matches("[a-fA-F0-9]{40}"))return null;
        String hash=checksum.toLowerCase(java.util.Locale.ROOT);
        return root.resolve("shared-downloads/sha1").resolve(hash.substring(0,2)).resolve(hash);
    }
    static boolean reuse(Path root,Path target,String checksum,Validator validator)throws IOException{
        Path cached=cache(root,checksum),game=gameRoot(root,target);
        if(cached==null||game==null)return false;
        if(validator.valid(cached)){publish(cached,target,validator);return true;}
        Path relative=game.relativize(target.toAbsolutePath().normalize());
        // Seed from files players downloaded before this shared cache existed.
        for(var version:MinecraftVersion.values()){
            Path source=version.gameDirectory(root).resolve(relative).toAbsolutePath().normalize();
            if(source.equals(target.toAbsolutePath().normalize()))continue;
            if(validator.valid(source)){
                publish(source,target,validator);remember(root,target,checksum,validator);return true;
            }
        }
        return false;
    }
    static void remember(Path root,Path source,String checksum,Validator validator)throws IOException{
        Path cached=cache(root,checksum);
        if(cached==null||gameRoot(root,source)==null||validator.valid(cached))return;
        publish(source,cached,validator);
    }
    private static void publish(Path source,Path target,Validator validator)throws IOException{
        Files.createDirectories(target.getParent());
        Path staged=Files.createTempFile(target.getParent(),".shared-download-",".tmp");
        try{
            Files.copy(source,staged,StandardCopyOption.REPLACE_EXISTING);
            if(!validator.valid(staged))throw new IOException("Shared download changed while copying");
            try{Files.move(staged,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(staged,target,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(staged);}
    }
}
