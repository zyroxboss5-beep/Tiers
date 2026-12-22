package tiers;

import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TierData implements ClientModInitializer {
    private static volatile Map<String, String> tiers = Map.of();

    @Override
    public void onInitializeClient() {
        var timer = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "tiers-download");
            t.setDaemon(true);
            return t;
        });
        timer.scheduleWithFixedDelay(TierData::load, 0, 60, TimeUnit.SECONDS);
    }

    private static void load() {
        try (var in = TierData.class.getResourceAsStream("/tiers-url.txt");
             var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            String url = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return;
            Map<String, String> map = new HashMap<>();
            for (var e : JsonParser.parseString(response.body()).getAsJsonObject().entrySet()) {
                map.put(e.getKey().toLowerCase(Locale.ROOT), e.getValue().getAsString().toUpperCase(Locale.ROOT));
            }
            tiers = map;
        } catch (Exception e) {
            System.out.println("[Tiers] Liste konnte nicht geladen werden: " + e);
        }
    }

    public static Component decorate(String name, Component original) {
        String tier = tiers.get(name.toLowerCase(Locale.ROOT));
        if (tier == null || !tier.matches("[HL]T[1-5]")) return original;
        int color = switch (tier.charAt(2)) {
            case '1' -> 0xFFD700;
            case '2' -> 0xC0C0C0;
            case '3' -> 0xCD7F32;
            default -> 0xFFFFFF;
        };
        MutableComponent crystal = Component.object(new AtlasSprite(
                Identifier.withDefaultNamespace("items"),
                Identifier.withDefaultNamespace("item/end_crystal")))
                .withStyle(ChatFormatting.WHITE);
        return Component.empty()
                .append(crystal)
                .append(Component.literal(" " + tier).withStyle(s -> s.withColor(color).withBold(true)))
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                .append(original);
    }
}
