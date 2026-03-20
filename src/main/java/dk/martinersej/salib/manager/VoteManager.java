package dk.martinersej.salib.manager;

import dk.martinersej.salib.SALib;
import dk.martinersej.salib.config.SALibConfig;
import dk.martinersej.salib.event.VoteEvent;
import dk.martinersej.salib.event.VoteProcessedEvent;
import dk.martinersej.salib.model.Vote;
import dk.martinersej.salib.store.StoreAPIClient;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

public class VoteManager {

    private final SALib plugin;
    private final StoreAPIClient storeClient;
    private final SALibConfig config;
    private final Logger logger;
    private final Set<Integer> processingIds = new HashSet<>();

    private BukkitTask pollingTask;

    public VoteManager(SALib plugin, StoreAPIClient storeClient, SALibConfig config) {
        this.plugin = plugin;
        this.storeClient = storeClient;
        this.config = config;
        this.logger = plugin.getLogger();
    }

    public void start() {
        long intervalTicks = config.getVoteIntervalSeconds() * 20L;
        pollingTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::fetchAndProcess, 20L, intervalTicks);
        logger.info("Vote polling started (interval: " + config.getVoteIntervalSeconds() + "s)");
    }

    public void stop() {
        if (pollingTask != null) {
            pollingTask.cancel();
        }
        logger.info("Vote polling stopped");
    }

    private void fetchAndProcess() {
        storeClient.fetchPendingVotes()
            .thenAccept(votes -> {
                if (votes.isEmpty()) {
                    if (config.isDebug()) {
                        logger.info("[Debug] No pending votes");
                    }
                    return;
                }

                if (config.isDebug()) {
                    logger.info("[Debug] Fetched " + votes.size() + " pending vote(s)");
                }

                Bukkit.getScheduler().runTask(plugin, () -> {
                    for (Vote vote : votes) {
                        processVote(vote);
                    }
                });
            })
            .exceptionally(ex -> {
                logger.warning("Failed to fetch votes: " + ex.getMessage());
                if (config.isDebug()) {
                    ex.printStackTrace();
                }
                return null;
            });
    }

    private void processVote(Vote vote) {
        if (!processingIds.add(vote.id())) {
            return;
        }

        VoteEvent event = new VoteEvent(vote);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            if (config.isDebug()) {
                logger.info("[Debug] Vote " + vote.id() + " was cancelled by event listener and skipped");
            }
            processingIds.remove(vote.id());
            return;
        }

        storeClient.confirmVote(vote.id())
            .thenAccept(success -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(vote.id());
                    if (success) {
                        if (config.isDebug()) {
                            logger.info("[Debug] Vote " + vote.id() + " confirmed, firing processed event");
                        }
                        Bukkit.getPluginManager().callEvent(new VoteProcessedEvent(vote));
                    } else {
                        logger.warning("API failed to confirm vote " + vote.id() + ", will retry next poll");
                    }
                });
            })
            .exceptionally(ex -> {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    processingIds.remove(vote.id());
                    logger.warning("Failed to confirm vote " + vote.id() + ": " + ex.getMessage());
                });
                return null;
            });
    }

}
