package com.speechify;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;

public class ClientRepository {
    private static final File DB = new File("db.json");
    private final ObjectMapper m = new ObjectMapper();

    public CompletableFuture<Client> getById(String id) {
        return CompletableFuture.supplyAsync(() -> {
            ObjectNode root = readOrNull(); if (root == null) return null;
            ArrayNode arr = (ArrayNode) root.get("clients"); if (arr == null) return null;
            for (var n : arr) if (id.equals(((ObjectNode)n).path("id").asText())) {
                try { return m.treeToValue(n, Client.class); } catch (Exception ignored) {}
            }
            return null;
        });
    }

    public CompletableFuture<List<Client>> getAll() {
        return CompletableFuture.supplyAsync(() -> {
            ObjectNode root = readOrNull(); if (root == null) return List.of();
            ArrayNode arr = (ArrayNode) root.get("clients"); if (arr == null) return List.of();
            List<Client> out = new ArrayList<>(arr.size());
            for (var n : arr) try { out.add(m.treeToValue(n, Client.class)); } catch (Exception ignored) {}
            return out;
        });
    }

    private ObjectNode readOrNull() {
        try { return DB.exists() ? (ObjectNode) m.readTree(DB) : null; }
        catch (IOException e) { return null; }
    }
}
