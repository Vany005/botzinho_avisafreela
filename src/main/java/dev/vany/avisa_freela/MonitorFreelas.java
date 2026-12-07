package dev.vany.avisa_freela;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class MonitorFreelas {

    private static final Logger log = LoggerFactory.getLogger(MonitorFreelas.class);

    private final FreelasScraper scraper;
    private final TelegramClient telegram;
    private final ProjetoVistoRepository vistos;
    private final List<String> palavras;
    private final List<String> ignorar;

    public MonitorFreelas(FreelasScraper scraper,
                          TelegramClient telegram,
                          ProjetoVistoRepository vistos,
                          @Value("${freelas.palavras}") String palavras,
                          @Value("${freelas.ignorar}") String ignorar) {
        this.scraper = scraper;
        this.telegram = telegram;
        this.vistos = vistos;
        this.palavras = paraLista(palavras);
        this.ignorar = paraLista(ignorar);
    }

    @Scheduled(fixedDelayString = "${freelas.intervalo-ms}", initialDelay = 5000)
    public void verificar() {
        try {
            List<Projeto> projetos = scraper.buscar();
            boolean primeiraVez = vistos.count() == 0;

            for (Projeto p : projetos) {
                if (vistos.existsById(p.id())) continue;

                if (!primeiraVez && interessa(p)) {
                    telegram.enviar(formatar(p));
                }
                vistos.save(new ProjetoVisto(p.id()));
            }

            if (primeiraVez && !projetos.isEmpty()) {
                telegram.enviar("🤖 Bot ligado! Marquei os " + projetos.size()
                        + " projetos atuais como vistos. A partir de agora, só aviso os novos.");
            }
            log.info("Verificação concluída: {} projetos lidos", projetos.size());

        } catch (Exception e) {
            log.error("Erro ao verificar projetos", e);
        }
    }

    private boolean interessa(Projeto p) {
        String titulo = p.titulo().toLowerCase();
        boolean temPalavra = palavras.isEmpty() || palavras.stream().anyMatch(titulo::contains);
        boolean temIgnorada = ignorar.stream().anyMatch(titulo::contains);
        return temPalavra && !temIgnorada;
    }

    private String formatar(Projeto p) {
        return "🆕 " + p.titulo()
                + "\n⏱ há " + p.minutosAtras() + " min · 📨 " + p.propostas() + " propostas"
                + "\n" + p.link();
    }

    private static List<String> paraLista(String valor) {
        return Arrays.stream(valor.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
