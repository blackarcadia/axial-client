package org.example.launcher;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Prepare bundled client packs once, without downloading unselected games or runtimes. */
final class ClientUpdatePreparation {
    static void prepareBundled(AppBuildInfo info,Path root,Consumer<String> progress)throws IOException {
        var work=new ArrayList<Callable<Void>>();
        Path legacy=MinecraftVersion.V1_21_11.gameDirectory(root);
        if(GitHubReleaseUpdater.buildNumber(GitHubReleaseUpdater.installedClientBuild(legacy))<GitHubReleaseUpdater.buildNumber(info.appVersion()))
            work.add(()->{new MinecraftLauncher(progress::accept,info).installBundledClient(legacy);return null;});
        if(ClientUpdatePreparation.class.getResource(Client121Distribution.RESOURCE)!=null)
            work.add(()->{Client121Distribution.ensureInstalled(MinecraftVersion.V1_21.gameDirectory(root),info,progress,false);return null;});
        if(ClientUpdatePreparation.class.getResource(Client26Distribution.RESOURCE)!=null)
            work.add(()->{Client26Distribution.ensureInstalled(MinecraftVersion.V26_1.gameDirectory(root),info,progress,false);return null;});
        if(ClientUpdatePreparation.class.getResource(Client262Distribution.RESOURCE)!=null)
            work.add(()->{Client262Distribution.ensureInstalled(MinecraftVersion.V26_2.gameDirectory(root),info,progress,false);return null;});
        if(work.isEmpty())return;
        var pool=Executors.newFixedThreadPool(2);
        IOException failure=null;
        try{
            for(var result:pool.invokeAll(work))try{result.get();}
            catch(ExecutionException error){if(failure==null)failure=new IOException("Could not prepare every bundled client");failure.addSuppressed(error.getCause());}
        }catch(InterruptedException error){Thread.currentThread().interrupt();throw new IOException("Client preparation interrupted",error);}
        finally{pool.shutdown();}
        if(failure!=null)throw failure;
    }
}
