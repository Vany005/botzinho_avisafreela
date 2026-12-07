package dev.vany.avisa_freela;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class ProjetoVisto {

    @Id
    private String id;
    private Instant vistoEm;

    protected ProjetoVisto() {}

    public ProjetoVisto(String id) {
        this.id = id;
        this.vistoEm = Instant.now();
    }
}