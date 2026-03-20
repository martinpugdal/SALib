package dk.martinersej.salib;

import dk.martinersej.salib.command.SALibCommand;
import dk.martinersej.salib.config.SALibConfig;
import dk.martinersej.salib.manager.PurchaseManager;
import dk.martinersej.salib.manager.VoteManager;
import dk.martinersej.salib.store.StoreAPIClient;
import org.bukkit.plugin.java.JavaPlugin;

public final class SALib extends JavaPlugin {

    private static SALib instance;
    private SALibConfig saLibConfig;
    private PurchaseManager purchaseManager;
    private VoteManager voteManager;

    @Override
    public void onEnable() {
        instance = this;
        saLibConfig = new SALibConfig(this);

        if (!saLibConfig.hasApiKey()) {
            getLogger().warning("No API key configured! Set 'api.key' in config.yml");
            getLogger().warning("SALib will not poll until an API key is set.");
            return;
        }

        startManagers();

        getCommand("salib").setExecutor(new SALibCommand(this));

        getLogger().info("SALib enabled - store & vote integration active");
    }

    @Override
    public void onDisable() {
        if (purchaseManager != null) {
            purchaseManager.stop();
        }
        if (voteManager != null) {
            voteManager.stop();
        }
        instance = null;
    }

    public void reload() {
        saLibConfig.reload();

        if (purchaseManager != null) {
            purchaseManager.stop();
            purchaseManager = null;
        }
        if (voteManager != null) {
            voteManager.stop();
            voteManager = null;
        }

        if (!saLibConfig.hasApiKey()) {
            getLogger().warning("No API key configured! Set 'api.key' in config.yml");
            return;
        }

        startManagers();
        getLogger().info("SALib reloaded successfully");
    }

    private void startManagers() {
        StoreAPIClient storeClient = new StoreAPIClient(saLibConfig.getBaseUrl(), saLibConfig.getApiKey());

        if (saLibConfig.isPurchasesEnabled()) {
            purchaseManager = new PurchaseManager(this, storeClient, saLibConfig);
            purchaseManager.start();
        }

        if (saLibConfig.isVotesEnabled()) {
            voteManager = new VoteManager(this, storeClient, saLibConfig);
            voteManager.start();
        }
    }

    public static SALib getInstance() {
        return instance;
    }
}
