package dk.martinersej.salib.manager;

import dk.martinersej.salib.SALib;
import dk.martinersej.salib.config.SALibConfig;
import dk.martinersej.salib.event.PurchaseEvent;
import dk.martinersej.salib.event.PurchaseProcessedEvent;
import dk.martinersej.salib.model.Purchase;
import dk.martinersej.salib.store.StoreAPIClient;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

public class PurchaseManager {

    private final SALib plugin;
    private final StoreAPIClient storeClient;
    private final SALibConfig config;
    private final Logger logger;
    private final Set<Integer> processingIds = new HashSet<>();

    private BukkitTask pollingTask;

    public PurchaseManager(SALib plugin, StoreAPIClient storeClient, SALibConfig config) {
        this.plugin = plugin;
        this.storeClient = storeClient;
        this.config = config;
        this.logger = plugin.getLogger();
    }

    public void start() {
        long intervalTicks = config.getPurchaseIntervalSeconds() * 20L;
        pollingTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::fetchAndProcess, 20L, intervalTicks);
        logger.info("Purchase polling started (interval: " + config.getPurchaseIntervalSeconds() + "s)");
    }

    public void stop() {
        if (pollingTask != null) {
            pollingTask.cancel();
        }
        logger.info("Purchase polling stopped");
    }

    private void fetchAndProcess() {
        storeClient.fetchPendingPurchases()
            .thenAccept(purchases -> {
                if (purchases.isEmpty()) {
                    if (config.isDebug()) {
                        logger.info("[Debug] No pending purchases");
                    }
                    return;
                }

                if (config.isDebug()) {
                    logger.info("[Debug] Fetched " + purchases.size() + " pending purchase(s)");
                }

                Bukkit.getScheduler().runTask(plugin, () -> {
                    for (Purchase purchase : purchases) {
                        processPurchase(purchase);
                    }
                });
            })
            .exceptionally(ex -> {
                logger.warning("Failed to fetch purchases: " + ex.getMessage());
                if (config.isDebug()) {
                    ex.printStackTrace();
                }
                return null;
            });
    }

    private void processPurchase(Purchase purchase) {
        if (!processingIds.add(purchase.id())) {
            return;
        }

        PurchaseEvent event = new PurchaseEvent(purchase);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            if (config.isDebug()) {
                logger.info("[Debug] Purchase " + purchase.id() + " was cancelled by event listener");
            }
            rejectPurchase(purchase);
            return;
        }

        storeClient.confirmPurchase(purchase.id())
            .thenAccept(success -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(purchase.id());
                    if (success) {
                        if (config.isDebug()) {
                            logger.info("[Debug] Purchase " + purchase.id() + " confirmed, firing processed event");
                        }
                        Bukkit.getPluginManager().callEvent(new PurchaseProcessedEvent(purchase));
                    } else {
                        logger.warning("API failed to confirm purchase " + purchase.id() + ", will retry next poll");
                    }
                });
            })
            .exceptionally(ex -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(purchase.id());
                    logger.warning("Failed to confirm purchase " + purchase.id() + ": " + ex.getMessage());
                });
                return null;
            });
    }

    private void rejectPurchase(Purchase purchase) {
        storeClient.rejectPurchase(purchase.id())
            .thenAccept(success -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(purchase.id());
                    if (success && config.isDebug()) {
                        logger.info("[Debug] Purchase " + purchase.id() + " rejected");
                    } else if (!success) {
                        logger.warning("API failed to reject purchase " + purchase.id() + ", will retry next poll");
                    }
                });
            })
            .exceptionally(ex -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(purchase.id());
                    logger.warning("Failed to reject purchase " + purchase.id() + ": " + ex.getMessage());
                });
                return null;
            });
    }
}
