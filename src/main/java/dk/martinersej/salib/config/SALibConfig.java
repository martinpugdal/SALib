package dk.martinersej.salib.config;

import org.bukkit.configuration.file.FileConfiguration;
import dk.martinersej.salib.SALib;

public class SALibConfig {

    private final SALib plugin;
    private String baseUrl;
    private String apiKey;
    private boolean purchasesEnabled;
    private int purchaseIntervalSeconds;
    private boolean votesEnabled;
    private int voteIntervalSeconds;
    private boolean debug;

    public SALibConfig(SALib plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        load();
    }

    public void reload() {
        plugin.reloadConfig();
        load();
    }

    private void load() {
        FileConfiguration config = plugin.getConfig();
        this.baseUrl = config.getString("api.base-url", "https://api.superawesome.dk/storeapi/v2");
        this.apiKey = config.getString("api.key", "");
        this.purchasesEnabled = config.getBoolean("purchases.enabled", true);
        this.purchaseIntervalSeconds = config.getInt("purchases.interval-seconds", 30);
        this.votesEnabled = config.getBoolean("votes.enabled", true);
        this.voteIntervalSeconds = config.getInt("votes.interval-seconds", 30);
        this.debug = config.getBoolean("debug", false);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isEmpty();
    }

    public boolean isPurchasesEnabled() {
        return purchasesEnabled;
    }

    public int getPurchaseIntervalSeconds() {
        return purchaseIntervalSeconds;
    }

    public boolean isVotesEnabled() {
        return votesEnabled;
    }

    public int getVoteIntervalSeconds() {
        return voteIntervalSeconds;
    }

    public boolean isDebug() {
        return debug;
    }
}
