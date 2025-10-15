package com.speechify;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;

public class UserService {
    private static final String DB_FILE = "db.json";
    private static final int MIN_AGE = 21;
    private static final double BASE = 10_000d;
    private final ObjectMapper m = new ObjectMapper().findAndRegisterModules();
    private final ClientRepository repo = new ClientRepository();

    public CompletableFuture<Boolean> addUser(String fn, String sn, String email, LocalDate dob, String clientId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (isBlank(fn) || isBlank(sn) || !isEmail(email) || !isAdult(dob)) return false;
                ObjectNode root = readOrInit(); ArrayNode arr = users(root);
                String e = email.trim().toLowerCase();
                for (var n : arr) if (e.equals(((ObjectNode)n).path("email").asText())) return false;
                Client c = repo.getById(clientId).join(); if (c == null) return false;

                User u = new User(UUID.randomUUID().toString(), c, dob, e, fn.trim(), sn.trim(), true, BASE);
                if ("VeryImportantClient".equals(c.getName())) u.setHasCreditLimit(false);
                else if ("ImportantClient".equals(c.getName())) u.setCreditLimit(BASE * 2);

                arr.add(m.valueToTree(u)); write(root); return true;
            } catch (IOException ex) { return false; }
        });
    }

    public CompletableFuture<Boolean> updateUser(User u) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (u == null || u.getId() == null) return false;
                ObjectNode root = readOrInit(); ArrayNode arr = users(root);
                for (int i = 0; i < arr.size(); i++) {
                    if (((ObjectNode)arr.get(i)).path("id").asText().equals(u.getId())) {
                        arr.set(i, m.valueToTree(u)); write(root); return true;
                    }
                } return false;
            } catch (IOException ex) { return false; }
        });
    }

    public CompletableFuture<List<User>> getAllUsers() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ObjectNode root = readOrInit(); ArrayNode arr = users(root);
                List<User> out = new ArrayList<>(arr.size());
                for (var n : arr) out.add(m.treeToValue(n, User.class));
                return out;
            } catch (IOException ex) { return List.of(); }
        });
    }

    public CompletableFuture<User> getUserByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!isEmail(email)) return null;
                String e = email.trim().toLowerCase();
                ObjectNode root = readOrInit(); ArrayNode arr = users(root);
                for (var n : arr) if (e.equals(((ObjectNode)n).path("email").asText())) return m.treeToValue(n, User.class);
                return null;
            } catch (IOException ex) { return null; }
        });
    }

    private ObjectNode readOrInit() throws IOException {
        File f = new File(DB_FILE);
        if (!f.exists()) { ObjectNode r = m.createObjectNode(); r.set("users", m.createArrayNode()); write(r); return r; }
        return (ObjectNode)m.readTree(f);
    }
    private void write(ObjectNode root) throws IOException { m.writerWithDefaultPrettyPrinter().writeValue(new File(DB_FILE), root); }
    private ArrayNode users(ObjectNode root) { return (ArrayNode) root.withArray("users"); }
    private boolean isBlank(String s) { return s == null || s.isBlank(); }
    private boolean isEmail(String s) { return s != null && s.contains("@") && s.indexOf('@') > 0 && s.indexOf('@') < s.length()-3; }
    private boolean isAdult(LocalDate dob) { return dob != null && Period.between(dob, LocalDate.now()).getYears() >= MIN_AGE; }
}
