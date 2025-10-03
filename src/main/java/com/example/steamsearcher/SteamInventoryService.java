package com.example.steamsearcher;

// SteamInventoryService.java - исправленный импорт
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.util.List;

public class SteamInventoryService {
    private final StringProperty apiKey = new SimpleStringProperty();
    private final StringProperty steamId = new SimpleStringProperty();
    private final BooleanProperty isSearching = new SimpleBooleanProperty(false);
    private final DoubleProperty progress = new SimpleDoubleProperty(0.0);
    private final StringProperty statusMessage = new SimpleStringProperty("Готов к работе");
    private final ObservableList<SearchResult> searchResults = FXCollections.observableArrayList();

    private final SteamAPIService steamAPIService;

    public SteamInventoryService() {
        this.steamAPIService = new SteamAPIService();
    }

    // Property getters
    public StringProperty apiKeyProperty() { return apiKey; }
    public StringProperty steamIdProperty() { return steamId; }
    public BooleanProperty isSearchingProperty() { return isSearching; }
    public DoubleProperty progressProperty() { return progress; }
    public StringProperty statusMessageProperty() { return statusMessage; }
    public ObservableList<SearchResult> getSearchResults() { return searchResults; }

    // Async search service
    public Service<Void> createSearchService(List<String> targetItems, int appId, String contextId) {
        return new Service<Void>() {
            @Override
            protected Task<Void> createTask() {
                return new SearchTask(targetItems, appId, contextId);
            }
        };
    }

    private class SearchTask extends Task<Void> {
        private final List<String> targetItems;
        private final int appId;
        private final String contextId;

        public SearchTask(List<String> targetItems, int appId, String contextId) {
            this.targetItems = targetItems;
            this.appId = appId;
            this.contextId = contextId;
        }

        @Override
        protected Void call() throws Exception {
            updateMessage("Начинаем поиск...");
            isSearching.set(true);
            Platform.runLater(() -> searchResults.clear());

            System.out.println("=== НАЧАЛО ПОИСКА ===");
            System.out.println("API Key: " + (apiKey.get() != null ? "установлен" : "отсутствует"));
            System.out.println("SteamID: " + steamId.get());
            System.out.println("Предметы для поиска: " + targetItems);

            try {
                steamAPIService.setApiKey(apiKey.get());

                // Получаем список друзей
                updateMessage("Получаем список друзей...");
                System.out.println("Получаем список друзей для: " + steamId.get());

                List<SteamFriend> friends = steamAPIService.getFriendList(steamId.get());
                System.out.println("Получено друзей: " + friends.size());
                updateProgress(0.1, 1.0);

                if (friends.isEmpty()) {
                    updateMessage("Друзей не найдено");
                    System.out.println("Список друзей пуст!");
                    return null;
                }

                int totalFriends = Math.min(friends.size(), 20); // Ограничиваем для теста
                int processed = 0;
                int successCount = 0;

                System.out.println("Будем проверять первых " + totalFriends + " друзей");

                for (SteamFriend friend : friends) {
                    if (isCancelled() || processed >= totalFriends) {
                        break;
                    }

                    processed++;
                    double progressValue = 0.1 + (0.9 * processed / totalFriends);
                    updateProgress(progressValue, 1.0);
                    updateMessage(String.format("Проверяем друга %d из %d", processed, totalFriends));

                    System.out.println("Обрабатываем друга " + processed + "/" + totalFriends + ": " + friend.getSteamid());

                    // Проверяем доступность профиля
                    System.out.println("Получаем информацию о профиле...");
                    SteamPlayer friendProfile = steamAPIService.getPlayerSummary(friend.getSteamid());

                    if (friendProfile == null) {
                        System.out.println("Не удалось получить информацию о профиле");
                        continue;
                    }

                    System.out.println("Профиль: " + friendProfile.getPersonaname() +
                            ", Видимость: " + friendProfile.getCommunityvisibilitystate());

                    if (friendProfile.getCommunityvisibilitystate() != 3) {
                        System.out.println("Пропускаем - профиль приватный");
                        continue;
                    }

                    try {
                        System.out.println("Получаем инвентарь...");
                        // Получаем инвентарь
                        List<SteamItem> friendItems = steamAPIService.getInventoryItems(
                                friend.getSteamid(), appId, contextId);

                        System.out.println("Получено предметов: " + friendItems.size());
                        successCount++;

                        // Ищем нужные предметы
                        int foundItems = 0;
                        for (SteamItem item : friendItems) {
                            if (item.getMarket_hash_name() != null) {
                                for (String target : targetItems) {
                                    if (item.getMarket_hash_name().toLowerCase().contains(target.toLowerCase())) {
                                        System.out.println("НАЙДЕН ПРЕДМЕТ: " + item.getMarket_hash_name() +
                                                " у " + friendProfile.getPersonaname());

                                        SearchResult result = new SearchResult(
                                                friendProfile.getPersonaname(),
                                                friend.getSteamid(),
                                                item.getMarket_hash_name(),
                                                item.getAmount(),
                                                getGameName(appId),
                                                item.getIcon_url() != null ? item.getIcon_url() : ""
                                        );

                                        Platform.runLater(() -> searchResults.add(result));
                                        foundItems++;
                                        break;
                                    }
                                }
                            }
                        }

                        if (foundItems == 0) {
                            System.out.println("Нужные предметы не найдены");
                        }

                        // Увеличиваем задержку между запросами
                        Thread.sleep(2000);

                    } catch (Exception e) {
                        System.err.println("❌ Ошибка при проверке инвентаря " + friend.getSteamid() + ": " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                System.out.println("=== ПОИСК ЗАВЕРШЕН ===");
                System.out.println("Обработано друзей: " + processed + ", Успешно: " + successCount);
                System.out.println("Найдено результатов: " + searchResults.size());

                updateMessage(String.format("Поиск завершен. Проверено: %d, Успешно: %d, Найдено: %d",
                        processed, successCount, searchResults.size()));
                updateProgress(1.0, 1.0);

            } catch (Exception e) {
                System.err.println("❌ КРИТИЧЕСКАЯ ОШИБКА: " + e.getMessage());
                e.printStackTrace();
                updateMessage("Ошибка: " + e.getMessage());
                throw e;
            } finally {
                isSearching.set(false);
            }

            return null;
        }

        private String getGameName(int appId) {
            switch (appId) {
                case 730: return "CS:GO";
                case 570: return "Dota 2";
                case 440: return "TF2";
                default: return "Игра (" + appId + ")";
            }
        }
    }

    public void stopSearch() {
        isSearching.set(false);
    }

    public void dispose() {
        try {
            steamAPIService.close();
        } catch (Exception e) {
            System.err.println("Ошибка при закрытии сервиса: " + e.getMessage());
        }
    }
}