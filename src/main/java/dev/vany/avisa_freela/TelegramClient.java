package dev.vany.avisa_freela;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class TelegramClient {

    private final RestClient restClient;
    private final String chatId;

    public TelegramClient(RestClient.Builder builder,
                          @Value("${telegram.token}") String token,
                          @Value("${telegram.chat-id}") String chatId) {
        this.restClient = builder
                .baseUrl("https://api.telegram.org/bot" + token)
                .build();
        this.chatId = chatId;
    }

    public void enviar(String texto) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("chat_id", chatId);
        form.add("text", texto);

        restClient.post()
                .uri("/sendMessage")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }
}
