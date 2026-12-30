package dev.JacobStar.cursorcrosshair;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;

public final class UpdateCheck {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir()
            .resolve("cursor-crosshair-dismissed.txt");
    private static boolean started;
    private static volatile UpdateCheck pending;
    private final String number;
    private final String id;

    private UpdateCheck(String number, String id) {
        this.number = number;
        this.id = id;
    }

    public String number() { return number; }
    public URI url() { return URI.create("https://modrinth.com/mod/cursor-crosshair/version/" + id); }
    public static UpdateCheck pending() { return pending; }

    public static void start() {
        if (started) return;
        started = true;
        var loader = FabricLoader.getInstance();
        String game = loader.getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
        String installed = loader.getModContainer("cursor_crosshair").orElseThrow().getMetadata().getVersion().getFriendlyString();
        Thread.ofVirtual().start(() -> {
            try {
                UpdateCheck result = fetch(game, installed);
                if (result != null && (!Files.exists(CONFIG) || !result.number.equals(Files.readString(CONFIG).trim()))) {
                    pending = result;
                }
            } catch (Exception e) {
                System.err.println("[Cursor Crosshair] Update check skipped: " + e.getMessage());
            }
        });
    }

    private static UpdateCheck fetch(String game, String installed) throws Exception {
        var uri = URI.create("https://api.modrinth.com/v2/project/9Yz3aY9j/version?include_changelog=false");
        try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build()) {
            var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(12))
                    .header("User-Agent", "JacobStar/CursorCrosshair/" + installed).GET().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200 ? select(response.body(), game, installed) : null;
        }
    }

    static UpdateCheck select(String json, String game, String installed) throws Exception {
        var highest = SemanticVersion.parse(installed);
        UpdateCheck best = null;
        for (var entry : JsonParser.parseString(json).getAsJsonArray()) {
            try {
                var v = entry.getAsJsonObject();
                if (!"release".equals(v.get("version_type").getAsString())
                        || !v.getAsJsonArray("loaders").contains(new com.google.gson.JsonPrimitive("fabric"))
                        || !v.getAsJsonArray("game_versions").contains(new com.google.gson.JsonPrimitive(game))) continue;
                String number = v.get("version_number").getAsString().trim().replaceFirst("^[vV]", "");
                String id = v.get("id").getAsString();
                if (!id.matches("[A-Za-z0-9]+")) continue;
                var candidate = SemanticVersion.parse(number);
                if (candidate.getPrereleaseKey().isEmpty() && candidate.compareTo(highest) > 0) {
                    best = new UpdateCheck(number, id);
                    highest = candidate;
                }
            } catch (Exception ignored) {
                // Ignore malformed entries without losing other compatible releases.
            }
        }
        return best;
    }

    public static void close(boolean remember) {
        var current = pending;
        pending = null;
        if (remember && current != null) {
            try {
                Files.createDirectories(CONFIG.getParent());
                Files.writeString(CONFIG, current.number);
            } catch (java.io.IOException e) {
                System.err.println("[Cursor Crosshair] Failed to save preference: " + e.getMessage());
            }
        }
    }
}
