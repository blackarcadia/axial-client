package org.example.launcher;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Saved account metadata and selection; credentials stay inside AuthManager's files. */
final class LauncherAccounts {
    record Entry(String fileName, String name, String uuid) {}
    record Snapshot(List<Entry> entries, Entry selected) {
        Snapshot { entries = List.copyOf(entries); }
    }
    @FunctionalInterface interface Authenticator { AuthResult authenticate(Path file) throws Exception; }
    private final Path directory, pointer;
    private final Authenticator authenticator;

    LauncherAccounts(Path home, Authenticator authenticator) {
        directory = home.resolve("accounts"); pointer = home.resolve("active-account.path");
        this.authenticator = authenticator;
    }
    static LauncherAccounts player() {
        return new LauncherAccounts(ClientPaths.appRoot(), file -> new AuthManager(file).authenticate());
    }

    Snapshot load() throws IOException {
        List<Entry> entries = new ArrayList<>();
        if (Files.isDirectory(directory)) try (var files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().endsWith(".json")).toList()) {
                try {
                    AuthResult account = AuthManager.peek(file);
                    if (account != null && !account.playerName.isBlank())
                        entries.add(new Entry(file.getFileName().toString(), account.playerName, uuid(account.uuid)));
                } catch (IOException | RuntimeException ignored) { /* One damaged account must not hide the others. */ }
            }
        }
        entries.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::fileName));
        String selected = Files.isRegularFile(pointer) ? Files.readString(pointer).trim() : "";
        Entry active = entries.stream().filter(entry -> entry.fileName().equals(selected)).findFirst()
                .orElse(entries.isEmpty() ? null : entries.getFirst());
        return new Snapshot(entries, active);
    }

    void select(Entry entry) throws IOException {
        Path file = file(entry);
        if (!Files.isRegularFile(file)) throw new IOException("Saved account is no longer available");
        Files.createDirectories(pointer.getParent());
        Path temporary = Files.createTempFile(pointer.getParent(), ".active-account-", ".tmp");
        try {
            Files.writeString(temporary, entry.fileName());
            replace(temporary, pointer);
        } finally { Files.deleteIfExists(temporary); }
    }

    AuthResult authenticate(Entry entry) throws Exception {
        Path file = file(entry);
        if (!Files.isRegularFile(file)) throw new IOException("Saved account is no longer available. Add it again.");
        AuthResult result=authenticator.authenticate(file);
        if(!uuid(result.uuid).equals(entry.uuid()))throw new IOException("Saved account identity changed. Add it again.");
        return result;
    }

    Snapshot addMicrosoftAccount() throws Exception {
        Files.createDirectories(directory);
        Path work = Files.createTempDirectory(directory, ".signin-");
        Path pending = work.resolve("account.json"); // AuthManager requires a nonexistent file for new sign-in.
        try {
            AuthResult result = authenticator.authenticate(pending);
            String uuid = uuid(result.uuid);
            Entry existing = load().entries().stream().filter(entry -> entry.uuid().equals(uuid)).findFirst().orElse(null);
            Entry added = new Entry(existing == null ? uuid + ".json" : existing.fileName(), result.playerName, uuid);
            replace(pending, file(added));
            select(added);
            return load();
        } finally {
            Files.deleteIfExists(pending);
            Files.deleteIfExists(work);
        }
    }

    private Path file(Entry entry) throws IOException {
        Path candidate = directory.resolve(entry.fileName()).normalize();
        if (!candidate.getParent().equals(directory) || !entry.fileName().endsWith(".json")
                || !Path.of(entry.fileName()).getFileName().toString().equals(entry.fileName()))
            throw new IOException("Invalid saved account path");
        return candidate;
    }
    private static String uuid(String id) {
        if(id.length()==32)id=id.substring(0,8)+"-"+id.substring(8,12)+"-"+id.substring(12,16)+"-"+id.substring(16,20)+"-"+id.substring(20);
        return UUID.fromString(id).toString();
    }
    private static void replace(Path source, Path destination) throws IOException {
        try { Files.move(source, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
        catch (AtomicMoveNotSupportedException ignored) { Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING); }
    }
}
