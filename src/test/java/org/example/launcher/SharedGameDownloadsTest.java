package org.example.launcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;
class SharedGameDownloadsTest {
    @TempDir Path root;
    String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(bytes));}
    @Test void existingLegacyAssetsSeedOtherVersionsWithoutNetwork()throws Exception{
        byte[] data="shared Minecraft asset".getBytes();String hash=hash(data);
        Path old=MinecraftVersion.V1_21_11.gameDirectory(root).resolve("assets/objects/"+hash.substring(0,2)+"/"+hash);
        Files.createDirectories(old.getParent());Files.write(old,data);
        SharedGameDownloads.Validator valid=path->Files.isRegularFile(path)&&java.util.Arrays.equals(data,Files.readAllBytes(path));
        Path modern=MinecraftVersion.V26_1.gameDirectory(root).resolve("assets/objects/"+hash.substring(0,2)+"/"+hash);
        assertTrue(SharedGameDownloads.reuse(root,modern,hash,valid));assertArrayEquals(data,Files.readAllBytes(modern));
        Files.writeString(old,"broken old file");
        Path next=MinecraftVersion.V26_2.gameDirectory(root).resolve("assets/objects/"+hash.substring(0,2)+"/"+hash);
        assertTrue(SharedGameDownloads.reuse(root,next,hash,valid));assertArrayEquals(data,Files.readAllBytes(next));
    }
    @Test void invalidOrChangedCachedFilesAreNeverInstalled()throws Exception{
        byte[] bytes="valid".getBytes();String hash=hash(bytes);
        Path source=MinecraftVersion.V1_21.gameDirectory(root).resolve("libraries/example.jar");Files.createDirectories(source.getParent());Files.writeString(source,"corrupt");
        Path target=MinecraftVersion.V26_2.gameDirectory(root).resolve("libraries/example.jar");
        SharedGameDownloads.Validator valid=path->Files.isRegularFile(path)&&java.util.Arrays.equals(bytes,Files.readAllBytes(path));
        assertFalse(SharedGameDownloads.reuse(root,target,hash,valid));assertFalse(Files.exists(target));
        assertThrows(java.io.IOException.class,()->SharedGameDownloads.remember(root,source,hash,valid));
        assertFalse(SharedGameDownloads.reuse(root,target,"../../invalid",valid));
    }
    @Test void installsAreIndependentCopiesAndUnrelatedPathsAreNotCached()throws Exception{
        byte[] bytes="original library".getBytes();String hash=hash(bytes);
        Path source=MinecraftVersion.V1_21.gameDirectory(root).resolve("libraries/example.jar");Files.createDirectories(source.getParent());Files.write(source,bytes);
        SharedGameDownloads.Validator valid=path->Files.isRegularFile(path)&&java.util.Arrays.equals(bytes,Files.readAllBytes(path));
        SharedGameDownloads.remember(root,source,hash,valid);
        Path target=MinecraftVersion.V26_1.gameDirectory(root).resolve("libraries/example.jar");assertTrue(SharedGameDownloads.reuse(root,target,hash,valid));
        Files.writeString(target,"user modified version");assertArrayEquals(bytes,Files.readAllBytes(source));
        assertFalse(SharedGameDownloads.reuse(root,root.resolve("unrelated/file"),hash,valid));
    }
}
