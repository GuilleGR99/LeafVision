package com.leafvision.ui.mock;

import com.leafvision.ui.model.IdentificationResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Datos en memoria para probar la interfaz sin base de datos
public class MockStore {

    private static final MockStore INSTANCE = new MockStore();

    private final Map<String, String> users = new HashMap<>();
    private final Map<String, LocalDate> registrationDates = new HashMap<>();
    private final Map<String, List<IdentificationResult>> history = new HashMap<>();

    private String currentUser;

    private MockStore() {
        addUser("demo", "demo1234", LocalDate.of(2026, 9, 14));
        loadSampleHistory("demo");
    }

    public static MockStore get() {
        return INSTANCE;
    }

    public boolean login(String username, String password) {
        String stored = users.get(username);

        if (stored == null || !stored.equals(password)) {
            return false;
        }

        currentUser = username;
        return true;
    }

    public boolean register(String username, String password) {
        if (users.containsKey(username)) {
            return false;
        }

        addUser(username, password, LocalDate.now());
        return true;
    }

    public void logout() {
        currentUser = null;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public LocalDate getRegistrationDate() {
        return registrationDates.get(currentUser);
    }

    // Historial del usuario actual, del mas reciente al mas antiguo
    public List<IdentificationResult> getHistory() {
        List<IdentificationResult> list = history.get(currentUser);

        if (list == null) {
            return new ArrayList<>();
        }

        List<IdentificationResult> sorted = new ArrayList<>(list);
        sorted.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return sorted;
    }

    public void save(IdentificationResult result) {
        List<IdentificationResult> list = history.get(currentUser);

        if (!list.contains(result)) {
            list.add(result);
        }
    }

    public boolean isSaved(IdentificationResult result) {
        return history.get(currentUser).contains(result);
    }

    public void delete(IdentificationResult result) {
        history.get(currentUser).remove(result);
    }

    private void addUser(String username, String password, LocalDate date) {
        users.put(username, password);
        registrationDates.put(username, date);
        history.put(username, new ArrayList<>());
    }

    private void loadSampleHistory(String username) {
        List<IdentificationResult> list = history.get(username);

        list.add(sample(username, MockClassifier.findSpecies("Romero"), 0.973,
                LocalDateTime.of(2026, 11, 25, 16, 12)));
        list.add(sample(username, MockClassifier.findSpecies("Lavanda"), 0.562,
                LocalDateTime.of(2026, 11, 24, 10, 47)));
        list.add(sample(username, MockClassifier.findSpecies("Hiedra"), 0.946,
                LocalDateTime.of(2026, 11, 22, 18, 3)));
        list.add(sample(username, MockClassifier.findSpecies("Adelfa"), 0.961,
                LocalDateTime.of(2026, 11, 20, 9, 14)));
    }

    private IdentificationResult sample(String username, String[] species,
                                        double confidence, LocalDateTime date) {
        return new IdentificationResult(species[0], species[1], species[2],
                confidence, null, 1920, 1080, username,
                MockClassifier.MODEL_VERSION, date);
    }
}
