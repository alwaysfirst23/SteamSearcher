package com.example.steamsearcher;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.*;

public class SteamAPIService {
    private String apiKey;
    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final String STEAM_API_BASE = "https://api.steampowered.com";
    private static final String STEAM_COMMUNITY_BASE = "https://steamcommunity.com";

    public SteamAPIService() {
        this.httpClient = HttpClients.createDefault();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    public SteamPlayer getPlayerSummary(String steamId) throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("API ключ не установлен");
        }

        String url = STEAM_API_BASE + "/ISteamUser/GetPlayerSummaries/v0002/" +
                "?key=" + apiKey + "&steamids=" + steamId;

        String response = executeGetRequest(url);
        Map<String, Object> responseMap = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {});
        Map<String, Object> players = (Map<String, Object>) responseMap.get("response");
        List<Map<String, Object>> playersList = (List<Map<String, Object>>) players.get("players");

        if (playersList == null || playersList.isEmpty()) {
            return null;
        }

        SteamPlayer player = new SteamPlayer();
        Map<String, Object> playerData = playersList.get(0);
        player.setSteamid((String) playerData.get("steamid"));
        player.setPersonaname((String) playerData.get("personaname"));
        player.setCommunityvisibilitystate((Integer) playerData.get("communityvisibilitystate"));
        player.setProfileurl((String) playerData.get("profileurl"));
        player.setAvatar((String) playerData.get("avatar"));

        return player;
    }

    public List<SteamFriend> getFriendList(String steamId) throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("API ключ не установлен");
        }

        String url = STEAM_API_BASE + "/ISteamUser/GetFriendList/v0001/" +
                "?key=" + apiKey + "&steamid=" + steamId + "&relationship=friend";

        String response = executeGetRequest(url);
        Map<String, Object> responseMap = objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {});
        Map<String, Object> friendsList = (Map<String, Object>) responseMap.get("friendslist");

        if (friendsList == null) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> friendsData = (List<Map<String, Object>>) friendsList.get("friends");
        List<SteamFriend> friends = new ArrayList<>();

        if (friendsData == null) {
            return Collections.emptyList();
        }

        for (Map<String, Object> friendData : friendsData) {
            SteamFriend friend = new SteamFriend();
            friend.setSteamid((String) friendData.get("steamid"));
            friend.setRelationship((String) friendData.get("relationship"));

            // Обработка friend_since (может быть null)
            Object friendSince = friendData.get("friend_since");
            if (friendSince != null) {
                friend.setFriend_since((Integer) friendSince);
            }

            friends.add(friend);
        }

        return friends;
    }

    public List<SteamItem> getInventoryItems(String steamId, int appId, String contextId) throws Exception {
        System.out.println("Запрос инвентаря: steamId=" + steamId + ", appId=" + appId + ", contextId=" + contextId);

        Thread.sleep(2000);

        String url = STEAM_COMMUNITY_BASE + "/inventory/" + steamId + "/" + appId + "/" + contextId;

        System.out.println("URL: " + url);

        try {
            String response = executeGetRequest(url);
            System.out.println("Получен ответ, длина: " + (response != null ? response.length() : 0));

            if (response == null || response.equals("null") || response.trim().isEmpty()) {
                System.out.println("Инвентарь пустой (ответ: null)");
                return Collections.emptyList();
            }

            // Проверяем текстовые ошибки Steam
            if (response.contains("This profile is private")) {
                throw new Exception("Профиль приватный");
            }
            if (response.contains("You don't have permission")) {
                throw new Exception("Нет доступа к инвентарю");
            }

            try {
                // Пробуем распарсить JSON
                SteamInventoryResponse inventoryResponse = objectMapper.readValue(response, SteamInventoryResponse.class);

                if (inventoryResponse == null) {
                    System.out.println("Нет данных в ответе");
                    return Collections.emptyList();
                }

                if (inventoryResponse.getAssets() == null) {
                    System.out.println("Нет данных об ассетах");
                    return Collections.emptyList();
                }

                System.out.println("Найдено ассетов: " + inventoryResponse.getAssets().size());
                System.out.println("Найдено описаний: " + inventoryResponse.getDescriptions().size());

                List<SteamItem> itemsWithDetails = new ArrayList<>();

                // Создаем Map для быстрого поиска описаний
                Map<String, SteamItemDescription> descriptionMap = new HashMap<>();
                for (SteamItemDescription desc : inventoryResponse.getDescriptions()) {
                    String key = desc.getClassid() + "_" + desc.getInstanceid();
                    descriptionMap.put(key, desc);
                }

                for (SteamItem asset : inventoryResponse.getAssets()) {
                    String key = asset.getClassid() + "_" + asset.getInstanceid();
                    SteamItemDescription description = descriptionMap.get(key);

                    if (description != null) {
                        asset.setMarket_hash_name(description.getMarket_hash_name());
                        asset.setIcon_url(description.getIcon_url());
                        System.out.println("Предмет: " + description.getMarket_hash_name());
                        itemsWithDetails.add(asset);
                    }
                }

                System.out.println("Всего предметов с описаниями: " + itemsWithDetails.size());
                return itemsWithDetails;

            } catch (Exception e) {
                System.err.println("Ошибка парсинга JSON: " + e.getMessage());
                // Выведем начало ответа для отладки
                if (response != null && response.length() > 200) {
                    System.out.println("Начало ответа: " + response.substring(0, 200));
                }
                throw e;
            }

        } catch (Exception e) {
            System.err.println("Ошибка в getInventoryItems: " + e.getMessage());
            throw e;
        }
    }


    public boolean validateApiKey() throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            return false;
        }

        try {
            // Пробуем получить информацию о известном аккаунте (SteamID Valve)
            SteamPlayer player = getPlayerSummary("76561197960287930");
            return player != null;
        } catch (Exception e) {
            System.err.println("Ошибка валидации API ключа: " + e.getMessage());
            return false;
        }
    }

    public boolean validateSteamId(String steamId) throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("API ключ не установлен");
        }

        try {
            SteamPlayer player = getPlayerSummary(steamId);
            return player != null && player.getSteamid() != null;
        } catch (Exception e) {
            System.err.println("Ошибка валидации SteamID: " + e.getMessage());
            return false;
        }
    }

    public Map<String, String> getSupportedGames() {
        Map<String, String> games = new LinkedHashMap<>();
        games.put("730", "Counter-Strike: Global Offensive");
        games.put("570", "Dota 2");
        games.put("440", "Team Fortress 2");
        games.put("753", "Steam");
        games.put("218620", "Payday 2");
        games.put("238960", "Path of Exile");
        return games;
    }

    public Map<String, String> getContextsForGame(int appId) {
        Map<String, String> contexts = new LinkedHashMap<>();

        switch (appId) {
            case 730: // CS:GO
                contexts.put("2", "Основной инвентарь");
                contexts.put("6", "Трейд-предложения");
                break;
            case 570: // Dota 2
                contexts.put("2", "Основной инвентарь");
                contexts.put("6", "Трейд-предложения");
                break;
            case 440: // TF2
                contexts.put("2", "Основной инвентарь");
                contexts.put("6", "Трейд-предложения");
                break;
            default:
                contexts.put("2", "Основной инвентарь");
                contexts.put("6", "Трейд-предложения");
                break;
        }

        return contexts;
    }

    private String executeGetRequest(String url) throws Exception {
        HttpGet request = new HttpGet(url);
        request.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        request.setHeader("Accept", "application/json, text/plain, */*");
        request.setHeader("Accept-Language", "en-US,en;q=0.9,ru;q=0.8");

        System.out.println("Выполняем запрос: " + url);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();

            System.out.println("HTTP Status: " + statusCode);

            if (statusCode == 403) {
                throw new Exception("Доступ запрещен. Проверьте настройки приватности профиля.");
            } else if (statusCode == 429) {
                throw new Exception("Слишком много запросов. Подождите перед повторной попыткой.");
            } else if (statusCode == 400) {
                // 400 Bad Request - часто означает что инвентарь пустой
                String responseBody = EntityUtils.toString(response.getEntity());
                System.out.println("Response body for 400: " + responseBody);

                if (responseBody.equals("null")) {
                    System.out.println("Инвентарь пустой (ответ: null)");
                    return "null";
                }
                throw new Exception("Инвентарь недоступен: " + responseBody);
            } else if (statusCode == 404) {
                throw new Exception("Инвентарь не найден");
            } else if (statusCode != 200) {
                throw new Exception("HTTP ошибка: " + statusCode);
            }

            String responseBody = EntityUtils.toString(response.getEntity());
            System.out.println("Успешный ответ, длина: " + responseBody.length());
            return responseBody;

        } catch (SocketTimeoutException e) {
            System.err.println("Таймаут при запросе к: " + url);
            throw new Exception("Таймаут соединения с Steam");
        } catch (ConnectException e) {
            System.err.println("Ошибка подключения к: " + url);
            throw new Exception("Ошибка подключения к Steam");
        } catch (Exception e) {
            System.err.println("Общая ошибка при запросе: " + e.getMessage());
            throw e;
        }
    }

    public void close() throws Exception {
        if (httpClient != null) {
            httpClient.close();
        }
    }

    // Метод для тестирования соединения
    public String testConnection() throws Exception {
        if (apiKey == null || apiKey.isEmpty()) {
            return "API ключ не установлен";
        }

        try {
            boolean isValidKey = validateApiKey();
            if (!isValidKey) {
                return "Неверный API ключ";
            }

            // Пробуем получить список друзей для тестового аккаунта
            List<SteamFriend> friends = getFriendList("76561197960287930");
            return "Соединение успешно. API ключ валиден. Найдено друзей в тестовом запросе: " + friends.size();
        } catch (Exception e) {
            return "Ошибка соединения: " + e.getMessage();
        }
    }
}
