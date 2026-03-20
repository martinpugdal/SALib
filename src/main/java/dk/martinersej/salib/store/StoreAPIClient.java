package dk.martinersej.salib.store;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dk.martinersej.salib.model.Product;
import dk.martinersej.salib.model.Purchase;
import dk.martinersej.salib.model.Vote;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class StoreAPIClient {

    private final String baseUrl;
    private final String apiKey;
    private final Gson gson;

    public StoreAPIClient(String baseUrl, String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.gson = new Gson();
    }

    // ── Purchases ──

    public CompletableFuture<List<Purchase>> fetchPendingPurchases() {
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/purchases", "GET");
                int status = conn.getResponseCode();
                String body = readResponse(conn);

                if (status != 200) {
                    throw new RuntimeException(new StoreAPIException(
                        "Failed to fetch purchases: HTTP " + status,
                        status,
                        body
                    ));
                }
                return parsePurchases(body);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public CompletableFuture<Boolean> confirmPurchase(String purchaseId) {
        JsonObject json = new JsonObject();
        json.addProperty("purchase", purchaseId);
        String body = gson.toJson(json);

        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/purchases", "PUT");
                writeBody(conn, body);
                int status = conn.getResponseCode();
                return status >= 200 && status < 300;
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public CompletableFuture<Boolean> rejectPurchase(String purchaseId) {
        return rejectPurchase(purchaseId, "Purchase rejected by handler");
    }

    public CompletableFuture<Boolean> rejectPurchase(String purchaseId, String reason) {
        JsonObject json = new JsonObject();
        json.addProperty("purchase", purchaseId);
        json.addProperty("reason", reason);
        String body = gson.toJson(json);

        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/purchases/decline", "PUT");
                writeBody(conn, body);
                int status = conn.getResponseCode();
                return status >= 200 && status < 300;
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // ── Votes ──

    public CompletableFuture<List<Vote>> fetchPendingVotes() {
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/votes", "GET");
                int status = conn.getResponseCode();
                String body = readResponse(conn);

                if (status != 200) {
                    throw new RuntimeException(new StoreAPIException(
                        "Failed to fetch votes: HTTP " + status,
                        status,
                        body
                    ));
                }
                return parseVotes(body);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public CompletableFuture<Boolean> confirmVote(String voteId) {
        JsonObject json = new JsonObject();
        json.addProperty("vote", voteId);
        String body = gson.toJson(json);

        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/votes", "PUT");
                writeBody(conn, body);
                int status = conn.getResponseCode();
                return status >= 200 && status < 300;
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public CompletableFuture<Boolean> rejectVote(String voteId) {
        return rejectVote(voteId, "Vote rejected by handler");
    }

    public CompletableFuture<Boolean> rejectVote(String voteId, String reason) {
        JsonObject json = new JsonObject();
        json.addProperty("vote", voteId);
        json.addProperty("reason", reason);
        String body = gson.toJson(json);

        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection conn = null;
            try {
                conn = openConnection("/votes/decline", "PUT");
                writeBody(conn, body);
                int status = conn.getResponseCode();
                return status >= 200 && status < 300;
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // ── HTTP helpers ──

    private HttpURLConnection openConnection(String path, String method) throws IOException {
        URL url = new URL(baseUrl + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Authorization", apiKey);
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        if ("PUT".equals(method)) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
        }
        return conn;
    }

    private void writeBody(HttpURLConnection conn, String body) throws IOException {
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readResponse(HttpURLConnection conn) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(
            conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream(),
            StandardCharsets.UTF_8
        ));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    // ── JSON parsing ──

    private List<Purchase> parsePurchases(String json) {
        List<Purchase> purchases = new ArrayList<>();
        JsonArray array = gson.fromJson(json, JsonArray.class);

        if (array == null) {
            return purchases;
        }

        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();

            JsonObject productObj = obj.getAsJsonObject("product");
            Product product = new Product(
                productObj.has("id") && !productObj.get("id").isJsonNull() ? productObj.get("id").getAsString() : "",
                productObj.has("name") && !productObj.get("name").isJsonNull() ? productObj.get("name").getAsString() : "Unknown",
                productObj.has("price") && !productObj.get("price").isJsonNull() ? productObj.get("price").getAsDouble() : 0.0,
                productObj.has("type") && !productObj.get("type").isJsonNull() ? productObj.get("type").getAsString() : "",
                productObj.has("duration") && !productObj.get("duration").isJsonNull() ? productObj.get("duration").getAsInt() : 0,
                productObj.has("quantity") && !productObj.get("quantity").isJsonNull() ? productObj.get("quantity").getAsInt() : 1
            );

            purchases.add(new Purchase(
                obj.has("id") && !obj.get("id").isJsonNull() ? obj.get("id").getAsString() : "",
                UUID.fromString(obj.get("uuid").getAsString()),
                product,
                obj.has("amount") && !obj.get("amount").isJsonNull() ? obj.get("amount").getAsDouble() : 0.0,
                obj.has("quantity") && !obj.get("quantity").isJsonNull() ? obj.get("quantity").getAsInt() : 1
            ));
        }

        return purchases;
    }

    private List<Vote> parseVotes(String json) {
        List<Vote> votes = new ArrayList<>();
        JsonArray array = gson.fromJson(json, JsonArray.class);

        if (array == null) {
            return votes;
        }

        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            votes.add(new Vote(
                obj.has("id") && !obj.get("id").isJsonNull() ? obj.get("id").getAsString() : "",
                UUID.fromString(obj.get("uuid").getAsString()),
                obj.has("date") && !obj.get("date").isJsonNull() ? obj.get("date").getAsLong() : 0L
            ));
        }

        return votes;
    }
}
