package org.example.launcher;

import java.io.IOException;
import java.nio.file.*;

/** This setting belongs to the launcher, outside either game's configuration. */
final class LauncherVersionSelection {
    private final Path file;
    LauncherVersionSelection(Path file){this.file=file;}
    static LauncherVersionSelection player(){return new LauncherVersionSelection(ClientPaths.appRoot().resolve("minecraft-version.txt"));}
    MinecraftVersion load(){
        try {
            String id=Files.readString(file).trim();
            for(var version:MinecraftVersion.values())if(version.id().equals(id))return version;
        }catch(IOException ignored){}
        return MinecraftVersion.V1_21_11;
    }
    void save(MinecraftVersion version)throws IOException{
        Path parent=file.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path stage=Files.createTempFile(parent,".minecraft-version-",".tmp");
        try{
            Files.writeString(stage,version.id()+"\n");
            try{Files.move(stage,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException ignored){Files.move(stage,file,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(stage);}
    }
}
