package com.ticketrush.automation.hooks;

import io.cucumber.java.BeforeAll;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TestSetupHooks {

    private static final String API_BASE = "http://localhost:8002/api";
    private static final String EVENT_NAME = "[TEST] TicketRush Automation Event";
    private static final String STARTS_AT = "2099-12-31T20:00:00Z";

    @BeforeAll
    public static void seedTestEvent() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        deleteExistingTestEvent(client);
        createTestEvent(client);
    }

    private static void deleteExistingTestEvent(HttpClient client) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_BASE + "/events"))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request,
            HttpResponse.BodyHandlers.ofString());

        String body = response.body();
        int nameIndex = body.indexOf(EVENT_NAME);
        if (nameIndex == -1) {
            return;
        }

        int idKeyIndex = body.lastIndexOf("\"id\":", nameIndex);
        if (idKeyIndex == -1) {
            idKeyIndex = body.lastIndexOf("\"Id\":", nameIndex);
        }
        if (idKeyIndex == -1) {
            return;
        }

        int valueStart = body.indexOf(":", idKeyIndex) + 1;
        while (valueStart < body.length() && (body.charAt(valueStart) == ' '
            || body.charAt(valueStart) == '"')) {
            valueStart++;
        }
        int valueEnd = valueStart;
        while (valueEnd < body.length() && body.charAt(valueEnd) != ','
            && body.charAt(valueEnd) != '}'
            && body.charAt(valueEnd) != '"') {
            valueEnd++;
        }
        String eventId = body.substring(valueStart, valueEnd).trim();

        HttpRequest deleteRequest = HttpRequest.newBuilder()
            .uri(URI.create(API_BASE + "/events/" + eventId))
            .DELETE()
            .build();

        client.send(deleteRequest, HttpResponse.BodyHandlers.ofString());
    }

    private static void createTestEvent(HttpClient client) throws Exception {
        String jsonBody = String.format(
            "{\"name\":\"%s\",\"startsAt\":\"%s\"}", EVENT_NAME, STARTS_AT);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_BASE + "/events"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
