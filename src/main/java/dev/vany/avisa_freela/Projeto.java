package dev.vany.avisa_freela;

import java.time.Duration;
import java.time.Instant;

public record Projeto(String id, String titulo, String link, Instant publicadoEm, int propostas) {

    public long minutosAtras() {
        if (publicadoEm == null) return -1;
        return Duration.between(publicadoEm, Instant.now()).toMinutes();
    }
}