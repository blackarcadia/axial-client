package org.example.launcher;

import com.google.gson.*;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

public class MinecraftLauncher {
    public interface Logger {
        void info(String msg);
    }

    private final Logger logger;
    private final AppBuildInfo buildInfo;
    private static final String VERSION_MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest.json";
    private static final String FABRIC_LOADER_VERSION = "0.19.5";
    private static final String TOGGLE_MOD_URL = "https://cdn.modrinth.com/data/gejCNKwT/versions/731Py1cq/togglesneakhotkey-1.0.2.jar";
    private static final String TOGGLE_MOD_FILE = "togglesneakhotkey-1.0.2.jar";
    private static final String FABRIC_API_FILE = "fabric-api-0.141.6+1.21.11.jar";
    private static final String FABRIC_LANGUAGE_KOTLIN_FILE = "fabric-language-kotlin-1.14.1+kotlin.2.4.20.jar";
    private static final String YACL_FILE = "yet_another_config_lib_v3-3.8.2+1.21.11-fabric.jar";
    private static final String ZOOMIFY_FILE = "zoomify-2.15.2+1.21.11.jar";
    private static final String SCROLLABLE_TOOLTIPS_FILE = "scrollable-tooltips-1.4.2+1.21.11-fabric.jar";
    private static final String MOD_MENU_URL = "https://cdn.modrinth.com/data/mOgUt4GM/versions/fP9olSIC/modmenu-17.0.0-alpha.1.jar";
    private static final String MOD_MENU_FILE = "modmenu-17.0.0-alpha.1.jar";
    private static final String IRIS_FILE = "iris-fabric-1.10.8+mc1.21.11.jar";
    private static final String SODIUM_FILE = "sodium-fabric-0.8.13+mc1.21.11.jar";
    private static final String GECKOLIB_FILE = "geckolib-fabric-1.21.11-5.4.5.jar";
    private static final String AXIAL_COSMETICS_FILE = "axial-cosmetics.jar";
    private static final String AXIAL_UTILS_FILE = "axialutils-1.0-SNAPSHOT.jar";
    private static final String LITHIUM_FILE = "lithium-fabric-0.21.4+mc1.21.11.jar";
    private static final String FERRITE_CORE_FILE = "ferritecore-8.2.0-fabric.jar";
    private static final String IMMEDIATELY_FAST_FILE = "ImmediatelyFast-Fabric-1.14.3+1.21.11.jar";
    private static final String ENTITY_CULLING_FILE = "entityculling-fabric-1.11.2-mc1.21.11.jar";
    private static final String CLOTH_CONFIG_FILE = "cloth-config-21.11.153-fabric.jar";
    private static final String MORE_CULLING_FILE = "moreculling-fabric-1.21.11-1.6.2.jar";
    private static final String EMOTECRAFT_FILE = "emotecraft-fabric-for-MC1.21.11-3.2.0-b.build.159.jar";
    private static final String BENDABLE_CUBOIDS_FILE = "BendableCuboidsFabric-2.0.1+mc.1.21.11.jar";
    private static final String PLAYER_ANIMATION_LIB_FILE = "PlayerAnimationLibFabric-1.1.10+mc.1.21.11.jar";
    private static final String GANGNAM_STYLE_EMOTE_FILE = "gangnam_style.emotecraft";
    private static final String RAT_DANCE_EMOTE_FILE = "rat_dance.emotecraft";
    private static final String DEATH_EMOTE_FILE = "death.emotecraft";
    private static final String FEAR_EMOTE_FILE = "fear.emotecraft";
    private static final String KEEP_YOUR_HEAD_OFF_EMOTE_FILE = "keep_your_head_off.emotecraft";
    private static final String SPOOKY_DANCE_EMOTE_FILE = "spooky_dance.emotecraft";
    private static final String SIMPLE_MENU_URL = null;
    private static final String SIMPLE_MENU_FILE = "simplemenu-1.21.11-2.1.jar";
    private static final String COLLECTIVE_URL = null;
    private static final String COLLECTIVE_FILE = "collective-1.21.11-8.13.jar";

    private final OkHttpClient http;
    private final Gson gson = new GsonBuilder().create();

    public MinecraftLauncher() {
        this(msg -> System.out.println(msg));
    }

    public MinecraftLauncher(Logger logger) {
        this(logger, AppBuildInfo.load());
    }

    MinecraftLauncher(Logger logger, AppBuildInfo buildInfo) {
        this(logger,buildInfo,new OkHttpClient.Builder()
                .connectTimeout(java.time.Duration.ofSeconds(15))
                .readTimeout(java.time.Duration.ofSeconds(30))
                .callTimeout(java.time.Duration.ofMinutes(5)).build());
    }

    MinecraftLauncher(Logger logger, AppBuildInfo buildInfo, OkHttpClient http) {
        this.logger = logger;
        this.buildInfo = buildInfo;
        this.http = http;
    }

    public void ensureInstalled(LaunchRequest request) throws IOException {
        ensureInstalled(request,true);
    }
    void ensureInstalled(LaunchRequest request,boolean checkClientUpdates) throws IOException {
        MinecraftVersion selectedVersion=MinecraftVersion.profile(request.getVersionId());
        FileLayout layout = new FileLayout(request.getGameDir());
        Files.createDirectories(layout.versionsDir());
        Files.createDirectories(layout.librariesDir());
        Files.createDirectories(layout.assetsDir());

        VersionManifest manifest = loadVersionManifest();
        JsonObject versionJson;
        VersionRef ref = manifest.find(request.getVersionId()).orElse(null);
        if (ref != null) {
            versionJson = fetchVersionJson(layout, ref);
        } else {
            versionJson = fetchFabricProfile(layout, request.getVersionId(), selectedVersion.id(), FABRIC_LOADER_VERSION);
        }

        if (versionJson.has("inheritsFrom")) {
            String base = versionJson.get("inheritsFrom").getAsString();
            ensureVanilla(base, layout, manifest);
        }

        downloadClient(layout, request.getVersionId(), versionJson);
        downloadLibraries(layout, versionJson);
        downloadAssets(layout, versionJson);
        if(selectedVersion!=MinecraftVersion.V1_21_11){
            if(selectedVersion==MinecraftVersion.V1_21)Client121Distribution.ensureInstalled(request.getGameDir(),buildInfo,logger::info,checkClientUpdates&&!Boolean.getBoolean("axial.skipUpdateCheck"));
            else if(selectedVersion==MinecraftVersion.V26_2)Client262Distribution.ensureInstalled(request.getGameDir(),buildInfo,logger::info,checkClientUpdates&&!Boolean.getBoolean("axial.skipUpdateCheck"));
            else Client26Distribution.ensureInstalled(request.getGameDir(),buildInfo,logger::info,checkClientUpdates&&!Boolean.getBoolean("axial.skipUpdateCheck"));
            installBundledEmotes(layout);
            writeSimpleMenuConfig(layout);
            GameJavaRuntime.executable(selectedVersion,logger::info);
            logger.info("Minecraft "+selectedVersion.id()+" installation check complete.");
            return;
        }
        downloadToggleSprintMod(layout);
        downloadModMenu(layout);
        installBundledClient(request.getGameDir());
        removeLegacyLauncherPacks(layout);
        writeSimpleMenuConfig(layout);
        removeLegacyResourcePackEntries(layout.optionsFile());
        logger.info("Installation check complete.");
    }

    // Decide from the actual installed payload on every launch, including offline
    // launches. The launcher itself remains at its original build after an update.
    void installBundledClient(Path gameDir) throws IOException {
        ClientInstallation.locked(gameDir, () -> {
            installBundledClientLocked(gameDir);
            return null;
        });
    }

    private void installBundledClientLocked(Path gameDir) throws IOException {
        String installed = GitHubReleaseUpdater.installedClientBuild(gameDir);
        String bundled = buildInfo.appVersion();
        long minimum = ClientInstallation.minimumBuild(gameDir);
        ClientInstallation.recordBuild(gameDir, GitHubReleaseUpdater.buildNumber(installed));
        if (GitHubReleaseUpdater.buildNumber(bundled) < minimum
                && GitHubReleaseUpdater.buildNumber(installed) < minimum) {
            throw new IOException("Client build " + minimum + " needs repair; refusing to install older bundle " + bundled);
        }
        if (GitHubReleaseUpdater.buildNumber(installed) >= 0
                && (GitHubReleaseUpdater.buildNumber(bundled) < 0
                || GitHubReleaseUpdater.isNewer(installed, bundled))) {
            removeLegacyClientJars(new FileLayout(gameDir));
            logger.info("Keeping installed client build " + installed
                    + " and its dependencies; launcher bundle is " + bundled + ".");
            return;
        }
        verifyBundledClientBuild(bundled);
        FileLayout layout = new FileLayout(gameDir);
        downloadFabricApi(layout);
        installFabricLanguageKotlin(layout);
        installYacl(layout);
        installZoomify(layout);
        installScrollableTooltips(layout);
        installSodium(layout);
        installIris(layout);
        installLithium(layout);
        installFerriteCore(layout);
        installImmediatelyFast(layout);
        installEntityCulling(layout);
        installClothConfig(layout);
        installMoreCulling(layout);
        installGeckoLib(layout);
        removeXaeroMinimap(layout);
        installEmotecraft(layout);
        installBundledMod(layout, "malilib-fabric-1.21.11-0.27.20.jar", "malilib-fabric-");
        installBundledMod(layout, "litematica-fabric-1.21.11-0.26.16.jar", "litematica-fabric-");
        installBundledMod(layout, "replaymod-1.21.11-2.6.28.jar", "replaymod-");
        installBundledEmotes(layout);
        removeStaticBgMod(layout);
        removeCollective(layout);
        removeAxialUtils(layout);
        installAxialCosmetics(layout);
        ClientInstallation.requireLaunchable(gameDir);
    }

    private void verifyBundledClientBuild(String expected) throws IOException {
        try (InputStream resource = MinecraftLauncher.class.getResourceAsStream("/" + AXIAL_COSMETICS_FILE)) {
            if (resource == null) throw new IOException("Bundled client payload is missing");
            GitHubReleaseUpdater.verifyClientPayload(resource, GitHubReleaseUpdater.buildNumber(expected));
        }
    }

    public void launch(LaunchRequest request) throws IOException, InterruptedException {
        launch(request, System.out);
    }

    public void launch(LaunchRequest request, java.io.PrintStream log) throws IOException, InterruptedException {
        Process process = start(request, log);
        int code = process.waitFor();
        if (code != 0) {
            throw new IllegalStateException("Minecraft exited with code " + code);
        }
    }

    public Process start(LaunchRequest request, java.io.PrintStream log) throws IOException {
        return start(request, log, null);
    }

    public Process startDetached(LaunchRequest request) throws IOException {
        Path consoleLog = request.getGameDir().resolve("logs").resolve("launcher-game.log");
        Files.createDirectories(consoleLog.getParent());
        return start(request, System.out, consoleLog);
    }

    private Process start(LaunchRequest request, java.io.PrintStream log, Path consoleLog) throws IOException {
        return ClientInstallation.locked(request.getGameDir(), () -> startLocked(request, log, consoleLog));
    }

    private Process startLocked(LaunchRequest request, java.io.PrintStream log, Path consoleLog) throws IOException {
        MinecraftVersion selectedVersion=MinecraftVersion.profile(request.getVersionId());
        if(selectedVersion==MinecraftVersion.V1_21)Client121Distribution.verify(request.getGameDir());
        else if(selectedVersion==MinecraftVersion.V26_2)Client262Distribution.verify(request.getGameDir());
        else if(selectedVersion==MinecraftVersion.V26_1)Client26Distribution.verify(request.getGameDir());
        else ClientInstallation.requireLaunchable(request.getGameDir());
        FileLayout layout = new FileLayout(request.getGameDir());
        JsonObject versionJson = readJson(layout.versionJson(request.getVersionId()));
        if (versionJson.has("inheritsFrom")) {
            JsonObject base = readJson(layout.versionJson(versionJson.get("inheritsFrom").getAsString()));
            versionJson = mergeInherited(base, versionJson);
        }

        logger.info("Libraries in merged version: " + versionJson.getAsJsonArray("libraries").size());

        Map<String, Boolean> features = Map.of("is_quick_play_enabled", false);

        List<String> jvmArgs = buildJvmArgs(layout, request, versionJson, features);
        List<String> gameArgs = buildGameArgs(layout, request, versionJson, features);

        String javaCmd = GameJavaRuntime.executable(selectedVersion,logger::info);

        List<String> command = new ArrayList<>();
        command.add(javaCmd);
        command.addAll(jvmArgs);
        command.add("-D" + MicrosoftLoginProcess.JAVA_PROPERTY + "=" + MicrosoftLoginProcess.javaExecutable());
        command.add("-D" + MicrosoftLoginProcess.CLASSPATH_PROPERTY + "=" + MicrosoftLoginProcess.launcherClasspath());
        command.add("-D" + com.axial.cosmetics.launcher.LauncherUpgradeInstaller.PROTOCOL_PROPERTY + "=1");
        command.add(versionJson.get("mainClass").getAsString());
        command.addAll(gameArgs);

        logger.info("Classpath entries:");
        String[] cpParts = buildClasspath(layout, versionJson, request).split(System.getProperty("path.separator"));
        for (String c : cpParts) logger.info("  " + c);
        logger.info("Command line:");
        for (String c : command) {
            logger.info("  " + c);
        }

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(layout.versionDir(request.getVersionId()).toFile());
        pb.redirectErrorStream(true);
        if (consoleLog != null) {
            // File redirection lets the game keep logging after the launcher exits.
            pb.redirectOutput(consoleLog.toFile());
        }

        log.println("Launching Minecraft " + request.getVersionId());
        Process p;
        try {
            p = pb.start();
        } catch (IOException e) {
            throw e;
        }
        if (consoleLog != null) {
            p.getOutputStream().close();
            return p;
        }
        Thread pipe = new Thread(() -> {
            try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    log.println(line);
                }
            } catch (IOException ignored) {
            }
        }, "mc-log-pipe");
        pipe.setDaemon(true);
        pipe.start();
        return p;
    }

    private VersionManifest loadVersionManifest() throws IOException {
        Request req = new Request.Builder().url(VERSION_MANIFEST_URL).build();
        try (Response resp = http.newCall(req).execute()) {
            if (!resp.isSuccessful()) throw new IOException("Version manifest request failed: " + resp.code());
            JsonObject obj = gson.fromJson(resp.body().charStream(), JsonObject.class);
            return new VersionManifest(obj);
        }
    }

    private JsonObject fetchVersionJson(FileLayout layout, VersionRef ref) throws IOException {
        Path target = layout.versionJson(ref.id());
        if (Files.exists(target)) {
            try {
                return readJson(target);
            } catch (JsonParseException | IOException e) {
                logger.info("Cached version JSON is invalid; redownloading " + target.getFileName());
                Files.deleteIfExists(target);
            }
        }

        Files.createDirectories(target.getParent());
        downloadTo(ref.url(), target, null, null, false);
        return readJson(target);
    }

    private JsonObject fetchFabricProfile(FileLayout layout, String versionId, String mcVersion, String loaderVersion) throws IOException {
        Path target = layout.versionJson(versionId);
        if (Files.exists(target)) {
            try {
                JsonObject cachedProfile = readJson(target);
                if (hasFabricLoaderVersion(cachedProfile, loaderVersion)) {
                    return cachedProfile;
                }
                logger.info("Cached Fabric profile uses an older loader; updating to " + loaderVersion);
                Files.deleteIfExists(target);
            } catch (JsonParseException | IOException e) {
                logger.info("Cached Fabric profile is invalid; redownloading " + target.getFileName());
                Files.deleteIfExists(target);
            }
        }
        Files.createDirectories(target.getParent());
        String url = "https://meta.fabricmc.net/v2/versions/loader/" + mcVersion + "/" + loaderVersion + "/profile/json";
        downloadTo(url, target, null, null, false);
        return readJson(target);
    }

    private static boolean hasFabricLoaderVersion(JsonObject profile, String loaderVersion) {
        JsonArray libraries = profile.getAsJsonArray("libraries");
        if (libraries == null) {
            return false;
        }
        String expectedLibrary = "net.fabricmc:fabric-loader:" + loaderVersion;
        for (JsonElement library : libraries) {
            if (library.isJsonObject()
                    && library.getAsJsonObject().has("name")
                    && expectedLibrary.equals(library.getAsJsonObject().get("name").getAsString())) {
                return true;
            }
        }
        return false;
    }

    private void ensureVanilla(String baseVersion, FileLayout layout, VersionManifest manifest) throws IOException {
        VersionRef base = manifest.find(baseVersion)
                .orElseThrow(() -> new IllegalArgumentException("Base version not found: " + baseVersion));
        JsonObject baseJson = fetchVersionJson(layout, base);
        downloadClient(layout, baseVersion, baseJson);
        downloadLibraries(layout, baseJson);
        downloadAssets(layout, baseJson);
    }

    private void downloadClient(FileLayout layout, String versionId, JsonObject versionJson) throws IOException {
        Path target = layout.clientJar(versionId);

        JsonObject downloads = versionJson.getAsJsonObject("downloads");
        if (downloads == null) {
            if (isUsableDownload(target, null, null, true)) return;
            if (versionJson.has("inheritsFrom")) {
                Path inherited = layout.clientJar(versionJson.get("inheritsFrom").getAsString());
                if (!isUsableDownload(inherited, null, null, true)) {
                    throw new IOException("Inherited client jar missing: " + inherited);
                }
                Files.createDirectories(target.getParent());
                Files.copy(inherited, target, StandardCopyOption.REPLACE_EXISTING);
                return;
            }
            throw new IOException("No downloads section for version " + versionId);
        }
        JsonObject client = downloads.getAsJsonObject("client");
        if (client == null && versionJson.has("inheritsFrom")) {
            if (isUsableDownload(target, null, null, true)) return;
            // use inherited client jar
            Path inherited = layout.clientJar(versionJson.get("inheritsFrom").getAsString());
            if (!isUsableDownload(inherited, null, null, true)) {
                throw new IOException("Inherited client jar missing: " + inherited);
            }
            Files.createDirectories(target.getParent());
            Files.copy(inherited, target, StandardCopyOption.REPLACE_EXISTING);
            return;
        }
        downloadTo(client.get("url").getAsString(), target, optionalString(client, "sha1"), optionalLong(client, "size"), true);
    }

    private void downloadLibraries(FileLayout layout, JsonObject versionJson) throws IOException {
        JsonArray libs = versionJson.getAsJsonArray("libraries");
        for (JsonElement el : libs) {
            JsonObject lib = el.getAsJsonObject();
            if (!RuleEvaluator.isAllowed(lib, Collections.emptyMap())) continue;

            JsonObject downloads = null;
            JsonElement downloadsEl = lib.get("downloads");
            if (downloadsEl != null && downloadsEl.isJsonObject()) {
                downloads = downloadsEl.getAsJsonObject();
            }
            if (downloads == null) {
                // Fabric profile omits downloads; synthesize Maven path from "name" and optional "url"
                downloads = new JsonObject();
                String coords = lib.get("name").getAsString();
                String[] parts = coords.split(":");
                if (parts.length < 3) {
                    logger.info("Skipping library with invalid coords: " + coords);
                    continue;
                }
                String path = parts[0].replace('.', '/') + "/" + parts[1] + "/" + parts[2] + "/" + parts[1] + "-" + parts[2] + ".jar";
                String base = lib.has("url") ? lib.get("url").getAsString() : "https://libraries.minecraft.net/";
                JsonObject artifact = new JsonObject();
                artifact.addProperty("path", path);
                artifact.addProperty("url", base + path);
                downloads.add("artifact", artifact);
                lib.add("downloads", downloads);
            }
            JsonObject artifact = downloads.getAsJsonObject("artifact");
            if (artifact != null) {
                downloadArtifact(layout.librariesDir(), artifact);
            }

            JsonObject classifiers = downloads.getAsJsonObject("classifiers");
            if (classifiers != null) {
                JsonObject classifierArtifact = selectNative(classifiers);
                if (classifierArtifact != null) {
                    Path archive = downloadArtifact(layout.librariesDir(), classifierArtifact);
                    extractNatives(archive, layout.nativesDir(versionJson.get("id").getAsString()), lib);
                }
            }
        }
    }

    private void downloadAssets(FileLayout layout, JsonObject versionJson) throws IOException {
        JsonObject assetIndex = versionJson.getAsJsonObject("assetIndex");
        if (assetIndex == null && versionJson.has("inheritsFrom")) {
            Path basePath = layout.versionJson(versionJson.get("inheritsFrom").getAsString());
            JsonObject baseJson = readJson(basePath);
            assetIndex = baseJson.getAsJsonObject("assetIndex");
        }
        if (assetIndex == null) {
            throw new IOException("No assetIndex found for version " + versionJson.get("id").getAsString());
        }
        String indexId = assetIndex.get("id").getAsString();
        Path indexPath = layout.assetIndex(indexId);
        if (!isUsableDownload(indexPath, optionalString(assetIndex, "sha1"), optionalLong(assetIndex, "size"), false)) {
            Files.createDirectories(indexPath.getParent());
            downloadTo(assetIndex.get("url").getAsString(), indexPath, optionalString(assetIndex, "sha1"), optionalLong(assetIndex, "size"), false);
        }

        JsonObject indexJson = readJson(indexPath);
        JsonObject objects = indexJson.getAsJsonObject("objects");
        Map<String, JsonObject> unique = new LinkedHashMap<>();
        for (var entry : objects.entrySet()) {
            var object = entry.getValue().getAsJsonObject();
            unique.putIfAbsent(object.get("hash").getAsString(), object);
        }
        logger.info("Checking Minecraft assets (" + unique.size() + " files)");
        List<JsonObject> missing = new ArrayList<>();
        for (var obj : unique.values()) {
            String hash = obj.get("hash").getAsString();
            if (!isUsableDownload(layout.assetObject(hash), hash, optionalLong(obj, "size"), false)) missing.add(obj);
        }
        if (missing.isEmpty()) {
            logger.info("Minecraft assets ready");
            return;
        }
        int total = missing.size();
        logger.info("Preparing Minecraft assets (0 of " + total + ")");
        var pool = java.util.concurrent.Executors.newFixedThreadPool(6, task -> {
            var thread = new Thread(task,"axial-asset-download");
            thread.setDaemon(true);
            return thread;
        });
        var completed = new java.util.concurrent.ExecutorCompletionService<Void>(pool);
        try {
            for (JsonObject obj : missing) {
                completed.submit(() -> {
                    String hash = obj.get("hash").getAsString();
                    Path objPath = layout.assetObject(hash);
                    Files.createDirectories(objPath.getParent());
                    String url = "https://resources.download.minecraft.net/" + hash.substring(0, 2) + "/" + hash;
                    downloadTo(url, objPath, hash, optionalLong(obj, "size"), false, false);
                    return null;
                });
            }
            int reported=-1;
            for (int done = 1; done <= total; done++) {
                completed.take().get();
                int percent=done*100/total;
                if(percent!=reported){logger.info("Preparing Minecraft assets (" + done + " of " + total + ")");reported=percent;}
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("Minecraft asset download interrupted. Retry to continue.", interrupted);
        } catch (java.util.concurrent.ExecutionException failure) {
            throw new IOException("Minecraft asset download failed. Retry to continue; completed files are saved.", failure.getCause());
        } finally {
            pool.shutdownNow();
            http.dispatcher().cancelAll();
            // A retry must not race old workers writing the same partial files.
            pool.close();
        }
    }

    private List<String> buildJvmArgs(FileLayout layout, LaunchRequest request, JsonObject versionJson, Map<String, Boolean> features) throws IOException {
        List<String> args = new ArrayList<>();
        JsonObject arguments = versionJson.getAsJsonObject("arguments");
        for (String token : ArgumentParser.collect(arguments.getAsJsonArray("jvm"), features)) {
            String replaced = replaceTokens(token, layout, request, versionJson);
            if ("-cp".equals(replaced) || "${classpath}".equals(replaced)) {
                continue; // we build classpath ourselves
            }
            if (ClientPaths.isWindows() && "-XstartOnFirstThread".equals(replaced)) {
                continue;
            }
            if (replaced.startsWith("-Xms") || replaced.startsWith("-Xmx")) continue;
            args.add(replaced);
        }

        args.addAll(LauncherSettings.jvmArguments(request.settings()));
        String classpath = buildClasspath(layout, versionJson, request);
        args.add("-cp");
        args.add(classpath);
        args.add("-Djava.library.path=" + layout.nativesDir(request.getVersionId()).toAbsolutePath());
        return args;
    }

    private List<String> buildGameArgs(FileLayout layout, LaunchRequest request, JsonObject versionJson, Map<String, Boolean> features) {
        List<String> raw = new ArrayList<>();
        JsonObject arguments = versionJson.getAsJsonObject("arguments");
        for (String token : ArgumentParser.collect(arguments.getAsJsonArray("game"), features)) {
            raw.add(replaceTokens(token, layout, request, versionJson));
        }

        List<String> pruned = new ArrayList<>();
        for (int i = 0; i < raw.size(); i++) {
            String t = raw.get(i);
            if ("--demo".equals(t)) continue;
            if (t.startsWith("--quickPlay")) {
                // drop flag and its value if present
                if (i + 1 < raw.size() && !raw.get(i + 1).startsWith("--")) i++;
                continue;
            }
            if (t.contains("${quickPlay")) continue;
            pruned.add(t);
        }
        return LauncherSettings.resolutionArguments(pruned, request.settings());
    }

    private String replaceTokens(String token, FileLayout layout, LaunchRequest request, JsonObject versionJson) {
        Map<String, String> values = new HashMap<>();
        values.put("auth_player_name", request.getPlayerName());
        values.put("version_name", request.getVersionId());
        values.put("game_directory", layout.root.resolve("").toAbsolutePath().toString());
        values.put("assets_root", layout.assetsDir().toAbsolutePath().toString());
        values.put("assets_index_name", versionJson.getAsJsonObject("assetIndex").get("id").getAsString());
        values.put("auth_uuid", request.getPlayerUuid().toString().replace("-", ""));
        values.put("auth_access_token", request.getAccessToken());
        values.put("clientid", "AxialLauncher");
        values.put("auth_xuid", request.getXuid());
        values.put("user_type", "msa");
        values.put("version_type", versionJson.get("type").getAsString());
        values.put("natives_directory", layout.nativesDir(request.getVersionId()).toAbsolutePath().toString());
        values.put("launcher_name", "AxialLauncher");
        values.put("launcher_version", "1");
        values.put("classpath_separator", System.getProperty("path.separator"));
        values.put("library_directory", layout.librariesDir().toAbsolutePath().toString());
        values.put("game_assets", layout.assetsDir().toAbsolutePath().toString());
        values.put("resolution_width", Integer.toString(request.settings().width()));
        values.put("resolution_height", Integer.toString(request.settings().height()));
        values.put("quickPlayPath", "");
        values.put("quickPlaySingleplayer", "");
        values.put("quickPlayMultiplayer", "");
        values.put("quickPlayRealms", "");

        String result = token;
        for (Map.Entry<String, String> e : values.entrySet()) {
            result = result.replace("${" + e.getKey() + "}", e.getValue());
        }
        return result;
    }

    private String buildClasspath(FileLayout layout, JsonObject versionJson, LaunchRequest request) {
        List<String> entries = new ArrayList<>();
        JsonArray mergedLibs = new JsonArray();
        if (versionJson.has("inheritsFrom")) {
            try {
                JsonObject base = readJson(layout.versionJson(versionJson.get("inheritsFrom").getAsString()));
                JsonArray baseLibs = base.getAsJsonArray("libraries");
                if (baseLibs != null) baseLibs.forEach(mergedLibs::add);
            } catch (IOException e) {
                logger.info("Failed to load base libraries for classpath merge: " + e.getMessage());
            }
        }
        JsonArray ownLibs = versionJson.getAsJsonArray("libraries");
        if (ownLibs != null) ownLibs.forEach(mergedLibs::add);

        for (JsonElement el : mergedLibs) {
            JsonObject lib = el.getAsJsonObject();
            if (!RuleEvaluator.isAllowed(lib, Collections.emptyMap())) continue;

            JsonObject downloads = null;
            JsonElement dlEl = lib.get("downloads");
            if (dlEl != null && dlEl.isJsonObject()) {
                downloads = dlEl.getAsJsonObject();
            }
            if (downloads == null) {
                String coords = lib.get("name").getAsString();
                String[] parts = coords.split(":");
                if (parts.length < 3) continue;
                String path = parts[0].replace('.', '/') + "/" + parts[1] + "/" + parts[2] + "/" + parts[1] + "-" + parts[2] + ".jar";
                String base = lib.has("url") ? lib.get("url").getAsString() : "https://libraries.minecraft.net/";
                downloads = new JsonObject();
                JsonObject artifact = new JsonObject();
                artifact.addProperty("path", path);
                artifact.addProperty("url", base + path);
                downloads.add("artifact", artifact);
            }
            JsonObject artifact = downloads.getAsJsonObject("artifact");
            if (artifact != null) {
                entries.add(layout.librariesDir().resolve(artifact.get("path").getAsString()).toAbsolutePath().toString());
            }
        }
        // Safety: ensure jopt-simple is present for Main.main resolution
        boolean hasJopt = entries.stream().anyMatch(p -> p.contains("jopt-simple"));
        if (!hasJopt) {
            Path joptPath = layout.librariesDir().resolve("net/sf/jopt-simple/jopt-simple/5.0.4/jopt-simple-5.0.4.jar");
            if (Files.exists(joptPath)) {
                entries.add(joptPath.toAbsolutePath().toString());
            }
        }
        // Safety: ensure mojang logging (LogUtils) present
        boolean hasLogUtils = entries.stream().anyMatch(p -> p.contains("com/mojang/logging"));
        if (!hasLogUtils) {
            Path logUtils = layout.librariesDir().resolve("com/mojang/logging/logging/1.6.11/logging-1.6.11.jar");
            if (Files.exists(logUtils)) {
                entries.add(logUtils.toAbsolutePath().toString());
            }
        }

        entries.add(layout.clientJar(request.getVersionId()).toAbsolutePath().toString());
        logger.info("Classpath library count: " + entries.size());
        return String.join(System.getProperty("path.separator"), entries);
    }

    private void downloadToggleSprintMod(FileLayout layout) throws IOException {
        Files.createDirectories(layout.modsDir());
        // Remove legacy toggle-fix jars to avoid duplicate functionality
        try (var stream = Files.list(layout.modsDir())) {
            for (Path p : stream.toList()) {
                String name = p.getFileName().toString();
                if (name.startsWith("toggle-fix-") && name.endsWith(".jar")) {
                    Files.deleteIfExists(p);
                }
            }
        }
        Path target = layout.modsDir().resolve(TOGGLE_MOD_FILE);
        if (isUsableDownload(target, null, null, true)) {
            return;
        }
        logger.info("Fetching Toggle Sprint mod...");
        downloadTo(TOGGLE_MOD_URL, target, null, null, true);
    }

    private void downloadFabricApi(FileLayout layout) throws IOException {
        installBundledMod(layout, FABRIC_API_FILE, "fabric-api-");
    }

    private void installFabricLanguageKotlin(FileLayout layout) throws IOException {
        installBundledMod(layout, FABRIC_LANGUAGE_KOTLIN_FILE, "fabric-language-kotlin-");
    }

    private void installYacl(FileLayout layout) throws IOException {
        installBundledMod(layout, YACL_FILE, "yet_another_config_lib_v3-");
    }

    private void installZoomify(FileLayout layout) throws IOException {
        installBundledMod(layout, ZOOMIFY_FILE, "zoomify-");
    }

    private void installScrollableTooltips(FileLayout layout) throws IOException {
        installBundledMod(layout, SCROLLABLE_TOOLTIPS_FILE, "scrollable-tooltips-");
    }

    private void installBundledMod(FileLayout layout, String fileName, String versionPrefix) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(p -> p.getFileName().toString().startsWith(versionPrefix))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        }

        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/" + fileName)) {
            if (in == null) {
                logger.info(fileName + " not packaged; skipping install.");
                return;
            }
            Files.copy(in, mods.resolve(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("Installed bundled mod: " + fileName);
        }
    }

    private void downloadModMenu(FileLayout layout) throws IOException {
        Files.createDirectories(layout.modsDir());
        Path target = layout.modsDir().resolve(MOD_MENU_FILE);
        if (isUsableDownload(target, null, null, true)) return;
        logger.info("Fetching Mod Menu...");
        downloadTo(MOD_MENU_URL, target, null, null, true);
    }

    private void downloadSimpleMenu(FileLayout layout) throws IOException {
        // no-op (removed)
    }

    private void downloadCollective(FileLayout layout) throws IOException {
        // no-op (removed)
    }

    private void removeSimpleMenu(FileLayout layout) throws IOException {
        Path target = layout.modsDir().resolve(SIMPLE_MENU_FILE);
        Files.deleteIfExists(target);
    }

    private void removeCollective(FileLayout layout) throws IOException {
        Path target = layout.modsDir().resolve(COLLECTIVE_FILE);
        Files.deleteIfExists(target);
    }

    private void installAxialCosmetics(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        Path target = mods.resolve(AXIAL_COSMETICS_FILE);

        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/" + AXIAL_COSMETICS_FILE)) {
            if (in == null) {
                throw new IOException("Axial cosmetics jar is missing from the launcher package.");
            }
            if (!copyBundledModIfChanged(in, target)) {
                logger.info("Axial cosmetics mod is already current.");
                removeLegacyClientJars(layout);
                return;
            }
        }
        logger.info("Installed Axial cosmetics mod: " + AXIAL_COSMETICS_FILE);

        removeLegacyClientJars(layout);
    }

    private void removeLegacyClientJars(FileLayout layout) throws IOException {
        // Fabric must not see stale client jars beside the selected payload.
        // If a legacy file is locked, abort instead of starting a mixed install.
        try (var stream = Files.list(layout.modsDir())) {
            for (Path path : stream.filter(p -> isLegacyAxialMod(p.getFileName().toString())).toList()) {
                if (!Files.isSameFile(path, layout.modsDir().resolve(AXIAL_COSMETICS_FILE))) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private void installGeckoLib(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(p -> p.getFileName().toString().startsWith("geckolib-fabric-") && p.getFileName().toString().endsWith(".jar"))
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        }

        Path target = mods.resolve(GECKOLIB_FILE);
        if (Files.exists(target)) {
            return;
        }

        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/" + GECKOLIB_FILE)) {
            if (in == null) {
                logger.info("GeckoLib jar not packaged; skipping install.");
                return;
            }
            Files.copy(in, target);
            logger.info("Installed GeckoLib mod: " + GECKOLIB_FILE);
        }
    }

    private void installIris(FileLayout layout) throws IOException {
        installBundledMod(layout, IRIS_FILE, "iris-fabric-");
    }

    private void installSodium(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(p -> {
                        String name = p.getFileName().toString();
                        return name.equals("sodium.jar")
                                || name.startsWith("sodium-fabric-")
                                || name.startsWith("sodium-extra-")
                                || name.startsWith("reeses-sodium-options-");
                    })
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        }

        Path target = mods.resolve(SODIUM_FILE);
        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/" + SODIUM_FILE)) {
            if (in == null) {
                logger.info("Sodium jar not packaged; skipping install.");
                return;
            }
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("Installed Sodium mod: " + SODIUM_FILE);
        }
    }

    private void installLithium(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(p -> {
                        String name = p.getFileName().toString();
                        return name.equals("lithium.jar")
                                || name.startsWith("lithium-fabric-");
                    })
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        }

        Path target = mods.resolve(LITHIUM_FILE);
        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/" + LITHIUM_FILE)) {
            if (in == null) {
                logger.info("Lithium jar not packaged; skipping install.");
                return;
            }
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("Installed Lithium mod: " + LITHIUM_FILE);
        }
    }

    private void installFerriteCore(FileLayout layout) throws IOException {
        installBundledMod(layout, FERRITE_CORE_FILE, "ferritecore-");
    }

    private void installImmediatelyFast(FileLayout layout) throws IOException {
        installBundledMod(layout, IMMEDIATELY_FAST_FILE, "ImmediatelyFast-");
    }

    private void installEntityCulling(FileLayout layout) throws IOException {
        installBundledMod(layout, ENTITY_CULLING_FILE, "entityculling-");
    }

    private void installClothConfig(FileLayout layout) throws IOException {
        installBundledMod(layout, CLOTH_CONFIG_FILE, "cloth-config-");
    }

    private void installMoreCulling(FileLayout layout) throws IOException {
        installBundledMod(layout, MORE_CULLING_FILE, "moreculling-");
    }

    private void removeXaeroMinimap(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(path -> path.getFileName().toString().startsWith("xaerominimap-")
                            && path.getFileName().toString().endsWith(".jar"))
                    .forEach(this::deleteIfPossible);
        }
        logger.info("Removed Xaero's Minimap.");
    }

    private void installEmotecraft(FileLayout layout) throws IOException {
        installBundledMod(layout, EMOTECRAFT_FILE, "emotecraft-");
        installBendableCuboids(layout);
        installBundledMod(layout, PLAYER_ANIMATION_LIB_FILE, "PlayerAnimationLibFabric-");
    }

    private void installBendableCuboids(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(path -> path.getFileName().toString().startsWith("BendableCuboidsFabric-"))
                    .forEach(this::deleteIfPossible);
        }

        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/launcher-mods/" + BENDABLE_CUBOIDS_FILE)) {
            if (in == null) throw new IOException("Bundled Bendable Cuboids jar is missing from the launcher package.");
            Files.copy(in, mods.resolve(BENDABLE_CUBOIDS_FILE), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("Installed bundled mod: " + BENDABLE_CUBOIDS_FILE);
        }
    }

    private void installBundledEmotes(FileLayout layout) throws IOException {
        Files.createDirectories(layout.emotesDir());
        installBundledEmote(layout, GANGNAM_STYLE_EMOTE_FILE, "Gangnam Style");
        installBundledEmote(layout, RAT_DANCE_EMOTE_FILE, "Rat Dance");
        installBundledEmote(layout, DEATH_EMOTE_FILE, "Death");
        installBundledEmote(layout, FEAR_EMOTE_FILE, "Fear");
        installBundledEmote(layout, KEEP_YOUR_HEAD_OFF_EMOTE_FILE, "Keep Your Head Off");
        installBundledEmote(layout, SPOOKY_DANCE_EMOTE_FILE, "Spooky Dance");
        installBundledEmote(layout, "oddball.emotecraft", "Oddball");
        installBundledEmote(layout, "say_so.emotecraft", "Say So");
        installBundledEmote(layout, "dylan_dance.emotecraft", "Dylan Dance");
        installBundledEmote(layout, "rasputin.emotecraft", "Rasputin");
        installBundledEmote(layout, "sad_cat.emotecraft", "Sad Cat");
        installBundledEmote(layout, "the_phitty.emotecraft", "The Phitty");
        installBundledEmote(layout, "slick_back.emotecraft", "Slick Back");
        installBundledEmote(layout, "default_dance.emotecraft", "Default Dance");
        installBundledEmote(layout, "odd_loop.emotecraft", "Odd Loop");
        installBundledEmote(layout, "take_the_l.emotecraft", "Take The L");
        installBundledEmote(layout, "caramel.emotecraft", "Caramel");
        installBundledEmote(layout, "twerk.emotecraft", "Twerk");
        installBundledEmote(layout, "breakdance.emotecraft", "Breakdance");
    }

    private void installBundledEmote(FileLayout layout, String fileName, String displayName) throws IOException {
        Path target = layout.emotesDir().resolve(fileName);
        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/emotes/" + fileName)) {
            if (in == null) throw new IOException("Bundled " + displayName + " emote is missing from the launcher package.");
            if (copyBundledModIfChanged(in, target)) {
                logger.info("Installed bundled emote: " + displayName);
            }
        }

        String iconFileName = fileName.substring(0, fileName.lastIndexOf('.')) + ".png";
        Path icon = layout.emotesDir().resolve(iconFileName);
        try (InputStream in = MinecraftLauncher.class.getResourceAsStream("/emotes/" + iconFileName)) {
            if (in != null && copyBundledModIfChanged(in, icon)) {
                logger.info("Installed emote icon: " + displayName);
            }
        }
    }

    private void removeAxialUtils(FileLayout layout) throws IOException {
        Path mods = layout.modsDir();
        Files.createDirectories(mods);
        try (var stream = Files.list(mods)) {
            stream.filter(p -> p.getFileName().toString().startsWith("axialutils-") && p.getFileName().toString().endsWith(".jar"))
                    .forEach(this::deleteIfPossible);
        }
        logger.info("Removed incompatible AxialUtils jars.");
    }

    private void deleteIfPossible(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.info("Could not remove " + path.getFileName() + ": " + e.getMessage());
        }
    }

    private boolean copyBundledModIfChanged(InputStream in, Path target) throws IOException {
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
        if (Files.exists(target) && Files.mismatch(temp, target) == -1L) {
            Files.deleteIfExists(temp);
            return false;
        }
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveFailure) {
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException replaceFailure) {
                Files.deleteIfExists(temp);
                throw replaceFailure;
            }
        }
        return true;
    }

    private boolean isLegacyAxialMod(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jar")
                && (lower.equals(AXIAL_COSMETICS_FILE)
                || lower.startsWith("axial-cosmetics-")
                || lower.startsWith("axialclient")
                || lower.startsWith("axialutils-"));
    }

    private void removeStaticBgMod(FileLayout layout) throws IOException {
        Files.createDirectories(layout.modsDir());
        try (var stream = Files.list(layout.modsDir())) {
            for (Path p : stream.toList()) {
                String name = p.getFileName().toString();
                if (name.startsWith("staticbgmod-") && name.endsWith(".jar")) {
                    Files.deleteIfExists(p);
                }
            }
        }
    }

    private void removeLegacyLauncherPacks(FileLayout layout) throws IOException {
        deleteRecursive(layout.resourcePackDir("axial_pack"));
        deleteRecursive(layout.resourcePackDir("axial_panorama"));
        deleteRecursive(layout.resourcePackDir("nexo_required"));
        logger.info("Removed legacy launcher resource packs.");
    }

    private void deleteRecursive(Path p) throws IOException {
        if (Files.notExists(p)) return;
        if (Files.isDirectory(p)) {
            try (var stream = Files.list(p)) {
                for (Path child : stream.toList()) {
                    deleteRecursive(child);
                }
            }
        }
        Files.deleteIfExists(p);
    }

    private void removeLegacyResourcePackEntries(Path optionsFile) throws IOException {
        List<String> lines = Files.exists(optionsFile) ? Files.readAllLines(optionsFile) : new ArrayList<>();
        removePackOptionEntries(lines, "resourcePacks:");
        removePackOptionEntries(lines, "incompatibleResourcePacks:");
        Files.write(optionsFile, lines);
    }

    private void removePackOptionEntries(List<String> lines, String prefix) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(prefix)) {
                lines.set(i, prefix + packListWithoutLegacyEntries(lines.get(i), prefix, prefix.equals("resourcePacks:")));
            }
        }
    }

    private String packListWithoutLegacyEntries(String line, String prefix, boolean keepVanilla) {
        String rest = line.substring(prefix.length()).trim();
        if (!rest.startsWith("[")) rest = "[]";
        String content = rest.substring(1, rest.endsWith("]") ? rest.length() - 1 : rest.length());
        List<String> current = new ArrayList<>();
        if (!content.isBlank()) {
            for (String s : content.split(",")) {
                String t = s.trim().replace("\"", "");
                if (!t.isBlank()) current.add(t);
            }
        }
        current.removeIf(this::isLegacyResourcePackEntry);
        if (keepVanilla && !current.contains("vanilla")) current.add("vanilla");
        return "[\"" + String.join("\",\"", current) + "\"]";
    }

    private boolean isLegacyResourcePackEntry(String packId) {
        return packId.contains("axial_panorama")
                || packId.contains("axial_pack")
                || packId.contains("axialutils:nexo_required")
                || packId.contains("nexo_required");
    }

    private void setPanoramaSpeed(Path optionsFile) throws IOException {
        List<String> lines = Files.exists(optionsFile) ? Files.readAllLines(optionsFile) : new ArrayList<>();
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith("panoramaScrollSpeed:")) {
                lines.set(i, "panoramaScrollSpeed:0.0");
                found = true;
                break;
            }
        }
        if (!found) lines.add("panoramaScrollSpeed:0.0");
        Files.write(optionsFile, lines);
    }

    private void writeSimpleMenuConfig(FileLayout layout) throws IOException {
        Path cfg = layout.configDir().resolve("simplemenu.json5");
        Files.createDirectories(cfg.getParent());
        String background = "axial_cosmetics:textures/gui/title/main_menu_background.png";
        List<String> lines = new ArrayList<>();
        lines.add("{");
        lines.add("  \"useCustomMenuBackground\": true,");
        lines.add("  \"customMenuBackgroundResourceLocation\": \"" + background + "\",");
        lines.add("  \"menuBackgroundMovementSpeedModifier\": 0.0,");
        lines.add("  \"menuBackgroundRotate\": false,");
        lines.add("  \"menuBackgroundZoom\": 1.0");
        lines.add("}");
        Files.write(cfg, lines);
    }

    private void writeTransparentPng(Path target) throws IOException {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Files.createDirectories(target.getParent());
        try (var out = Files.newOutputStream(target)) {
            javax.imageio.ImageIO.write(img, "png", out);
        }
    }

    private Path downloadArtifact(Path baseDir, JsonObject artifact) throws IOException {
        String path = artifact.get("path").getAsString();
        Path target = baseDir.resolve(path);
        String expectedSha1 = optionalString(artifact, "sha1");
        Long expectedSize = optionalLong(artifact, "size");
        boolean requireZip = path.endsWith(".jar");
        if (isUsableDownload(target, expectedSha1, expectedSize, requireZip)) return target;

        Files.createDirectories(target.getParent());
        downloadTo(artifact.get("url").getAsString(), target, expectedSha1, expectedSize, requireZip);
        return target;
    }

    private void downloadTo(String url, Path target) throws IOException {
        downloadTo(url, target, null, null, target.getFileName().toString().endsWith(".jar"));
    }

    private void downloadTo(String url, Path target, String expectedSha1, Long expectedSize, boolean requireZip) throws IOException {
        downloadTo(url,target,expectedSha1,expectedSize,requireZip,true);
    }

    private void downloadTo(String url, Path target, String expectedSha1, Long expectedSize, boolean requireZip, boolean reportProgress) throws IOException {
        SharedGameDownloads.Validator valid=file->isUsableDownload(file,expectedSha1,expectedSize,requireZip);
        try{
            if(SharedGameDownloads.reuse(ClientPaths.appRoot(),target,expectedSha1,valid)){
                if(reportProgress)logger.info("Using shared download: "+target.getFileName());
                return;
            }
        }catch(IOException cacheError){ /* A failed cache read must not prevent a verified download. */ }
        IOException failure = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            if (Thread.currentThread().isInterrupted()) throw new IOException("Download interrupted");
            try {
                downloadOnce(url,target,expectedSha1,expectedSize,requireZip,reportProgress);
                try{SharedGameDownloads.remember(ClientPaths.appRoot(),target,expectedSha1,valid);}
                catch(IOException cacheError){ /* The downloaded file remains usable if caching fails. */ }
                return;
            } catch (IOException error) {
                failure = error;
                if (attempt < 3) logger.info((reportProgress ? "Retrying download " + target.getFileName() : "Retrying Minecraft asset")
                        + " (attempt " + (attempt+1) + " of 3)");
            }
        }
        throw new IOException("Could not download " + target.getFileName() + " after 3 attempts. Check your connection and retry.",failure);
    }

    private void downloadOnce(String url, Path target, String expectedSha1, Long expectedSize, boolean requireZip, boolean reportProgress) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName() + ".part");
        Files.deleteIfExists(temp);
        Request req = new Request.Builder().url(url).build();
        if (reportProgress) logger.info("Downloading " + target.getFileName());
        try {
            try (Response resp = http.newCall(req).execute()) {
                if (!resp.isSuccessful()) {
                    throw new IOException("Download failed: " + url + " -> " + resp.code());
                }
                if (resp.body() == null) {
                    throw new IOException("Download failed: empty response body for " + url);
                }
                try (InputStream in = resp.body().byteStream();
                     OutputStream out = Files.newOutputStream(temp)) {
                    byte[] buffer = new byte[65536];
                    long received = 0, lastUpdate = System.nanoTime();
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        if (Thread.currentThread().isInterrupted()) throw new IOException("Download interrupted");
                        out.write(buffer,0,read);
                        received += read;
                        if (reportProgress && System.nanoTime()-lastUpdate >= java.util.concurrent.TimeUnit.SECONDS.toNanos(1)) {
                            logger.info("Downloading " + target.getFileName() + " (" + received/1024 + " KB)");
                            lastUpdate = System.nanoTime();
                        }
                    }
                }
            }
            if (!isUsableDownload(temp, expectedSha1, expectedSize, requireZip)) {
                Files.deleteIfExists(temp);
                throw new IOException("Downloaded file failed integrity checks: " + url);
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            if (reportProgress) logger.info("Downloaded " + target.getFileName());
        } finally { Files.deleteIfExists(temp); }
    }

    private boolean isUsableDownload(Path path, String expectedSha1, Long expectedSize, boolean requireZip) throws IOException {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        if (expectedSize != null && Files.size(path) != expectedSize) {
            logger.info("Cached file has wrong size; redownloading " + path.getFileName());
            return false;
        }
        if (expectedSha1 != null && !expectedSha1.equalsIgnoreCase(sha1(path))) {
            logger.info("Cached file has wrong SHA-1; redownloading " + path.getFileName());
            return false;
        }
        if (requireZip && !isReadableZip(path)) {
            logger.info("Cached jar is not readable; redownloading " + path.getFileName());
            return false;
        }
        return true;
    }

    private boolean isReadableZip(Path path) {
        try (ZipFile ignored = new ZipFile(path.toFile())) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private String sha1(Path path) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 is not available", e);
        }
        byte[] buffer = new byte[8192];
        try (InputStream in = Files.newInputStream(path)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    private String optionalString(JsonObject obj, String name) {
        JsonElement el = obj.get(name);
        return el == null || el.isJsonNull() ? null : el.getAsString();
    }

    private Long optionalLong(JsonObject obj, String name) {
        JsonElement el = obj.get(name);
        return el == null || el.isJsonNull() ? null : el.getAsLong();
    }

    private JsonObject readJson(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            JsonObject json = gson.fromJson(new java.io.InputStreamReader(in), JsonObject.class);
            if (json == null) {
                throw new JsonParseException("Empty JSON file: " + path);
            }
            return json;
        }
    }

    private JsonObject mergeInherited(JsonObject base, JsonObject child) {
        JsonObject merged = gson.fromJson(base, JsonObject.class);
        JsonArray baseLibs = base.getAsJsonArray("libraries");
        JsonArray childLibs = child.getAsJsonArray("libraries");
        logger.info("Merging inheritance: base libs=" + (baseLibs == null ? 0 : baseLibs.size()) + " child libs=" + (childLibs == null ? 0 : childLibs.size()));
        merged.remove("libraries");
        merged.add("libraries", mergeArrays(baseLibs, childLibs));

        JsonObject baseArgs = base.getAsJsonObject("arguments");
        JsonObject childArgs = child.getAsJsonObject("arguments");
        JsonObject combinedArgs = new JsonObject();
        combinedArgs.add("jvm", mergeArrays(baseArgs.getAsJsonArray("jvm"), childArgs.getAsJsonArray("jvm")));
        combinedArgs.add("game", mergeArrays(baseArgs.getAsJsonArray("game"), childArgs.getAsJsonArray("game")));
        merged.add("arguments", combinedArgs);

        if (child.has("mainClass")) merged.addProperty("mainClass", child.get("mainClass").getAsString());
        merged.remove("inheritsFrom");
        return merged;
    }

    private JsonArray mergeArrays(JsonArray a, JsonArray b) {
        JsonArray out = new JsonArray();
        if (a != null) a.forEach(out::add);
        if (b != null) b.forEach(out::add);
        return out;
    }

    private JsonObject selectNative(JsonObject classifiers) {
        String osKey = OS.current().classifierKey();
        if (classifiers.has(osKey)) return classifiers.getAsJsonObject(osKey);

        // fallback: try without arch suffix
        String generic = OS.current().genericClassifierKey();
        if (generic != null && classifiers.has(generic)) return classifiers.getAsJsonObject(generic);
        return null;
    }

    private void extractNatives(Path archive, Path targetDir, JsonObject library) throws IOException {
        Files.createDirectories(targetDir);
        Set<String> excludes = new HashSet<>();
        JsonObject extract = library.getAsJsonObject("extract");
        if (extract != null && extract.has("exclude")) {
            JsonArray arr = extract.getAsJsonArray("exclude");
            for (JsonElement el : arr) excludes.add(el.getAsString());
        }

        try (ZipInputStream zin = new ZipInputStream(Files.newInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zin.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory()) continue;
                if (excludes.stream().anyMatch(name::startsWith)) continue;

                Path outPath = targetDir.resolve(name.substring(name.lastIndexOf('/') + 1));
                try (OutputStream out = Files.newOutputStream(outPath)) {
                    zin.transferTo(out);
                }
            }
        }
    }

    private static class VersionManifest {
        private final List<VersionRef> versions;

        VersionManifest(JsonObject obj) {
            JsonArray arr = obj.getAsJsonArray("versions");
            List<VersionRef> list = new ArrayList<>();
            for (JsonElement el : arr) {
                JsonObject v = el.getAsJsonObject();
                list.add(new VersionRef(
                        v.get("id").getAsString(),
                        v.get("type").getAsString(),
                        v.get("url").getAsString(),
                        v.get("releaseTime").getAsString()
                ));
            }
            this.versions = List.copyOf(list);
        }

        Optional<VersionRef> find(String id) {
            return versions.stream().filter(v -> v.id().equals(id)).findFirst();
        }
    }

    private record VersionRef(String id, String type, String url, String releaseTime) {
    }

    private static class ArgumentParser {
        static List<String> collect(JsonArray arr, Map<String, Boolean> features) {
            List<String> result = new ArrayList<>();
            if (arr == null) return result;

            for (JsonElement el : arr) {
                if (el.isJsonPrimitive()) {
                    result.add(el.getAsString());
                } else {
                    JsonObject obj = el.getAsJsonObject();
                    if (RuleEvaluator.isAllowed(obj, features)) {
                        JsonElement value = obj.get("value");
                        if (value.isJsonArray()) {
                            for (JsonElement v : value.getAsJsonArray()) {
                                result.add(v.getAsString());
                            }
                        } else {
                            result.add(value.getAsString());
                        }
                    }
                }
            }
            return result;
        }
    }

    private static class RuleEvaluator {
        static boolean isAllowed(JsonObject obj, Map<String, Boolean> features) {
            JsonArray rules = obj.getAsJsonArray("rules");
            if (rules == null) return true;

            Boolean allow = null;
            for (JsonElement ruleEl : rules) {
                JsonObject rule = ruleEl.getAsJsonObject();
                String action = rule.get("action").getAsString();
                JsonObject os = rule.getAsJsonObject("os");
                JsonObject featureReq = rule.getAsJsonObject("features");

                boolean osOk = os == null || OS.current().matches(os);
                boolean featuresOk = featureReq == null || featureReq.entrySet().stream()
                        .allMatch(e -> features.getOrDefault(e.getKey(), false) == e.getValue().getAsBoolean());

                if (osOk && featuresOk) {
                    allow = "allow".equals(action);
                }
            }
            return allow == null || allow;
        }
    }

    private record OS(String name, String arch) {
        static OS current() {
            String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            String arch = System.getProperty("os.arch").toLowerCase(Locale.ROOT);

            if (osName.contains("win")) return new OS("windows", arch.contains("aarch64") || arch.contains("arm") ? "arm64" : "x64");
            if (osName.contains("mac") || osName.contains("darwin")) return new OS("macos", arch.contains("aarch64") || arch.contains("arm") ? "arm64" : "x64");
            return new OS("linux", arch.contains("aarch64") || arch.contains("arm") ? "arm64" : "x64");
        }

        boolean matches(JsonObject osRule) {
            if (osRule.has("name")) {
                if (!osRule.get("name").getAsString().equalsIgnoreCase(name)) return false;
            }
            if (osRule.has("arch")) {
                String target = osRule.get("arch").getAsString().toLowerCase(Locale.ROOT);
                if (!arch.contains(target)) return false;
            }
            return true;
        }

        String classifierKey() {
            String suffix = arch.equals("arm64") ? "-arm64" : "";
            String base = switch (name) {
                case "windows" -> "natives-windows";
                case "macos" -> "natives-macos";
                default -> "natives-linux";
            };
            return base + suffix;
        }

        String genericClassifierKey() {
            return switch (name) {
                case "windows" -> "natives-windows";
                case "macos" -> "natives-osx";
                default -> "natives-linux";
            };
        }
    }
}
