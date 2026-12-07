package dev.vany.avisa_freela;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class FreelasScraper {

    private static final Pattern PUBLICADO = Pattern.compile("Publicado:\\s*([^|]+)");
    private static final Pattern PROPOSTAS = Pattern.compile("Propostas:\\s*(\\d+)");

    private final String url;

    public FreelasScraper(@Value("${freelas.url}") String url) {
        this.url = url;
    }

    public List<Projeto> buscar() throws IOException {
        Document pagina = Jsoup.connect(url).timeout(10_000).get();

        List<Projeto> projetos = new ArrayList<>();
        for (Element item : pagina.select("li.result-item")) {
            String id = item.attr("data-id");
            String titulo = item.attr("data-nome");
            String link = item.select("h1.title a").attr("abs:href").split("\\?")[0];
            String info = item.select("p.information").text();

            String timestamp = item.select("b.datetime").attr("cp-datetime");
            Instant publicadoEm = timestamp.isEmpty() ? null : Instant.ofEpochMilli(Long.parseLong(timestamp));

            String numPropostas = extrair(PROPOSTAS, info);
            int propostas = numPropostas.isEmpty() ? 0 : Integer.parseInt(numPropostas);

            projetos.add(new Projeto(id, titulo, link, publicadoEm, propostas));
        }
        return projetos;
    }

    private String extrair(Pattern padrao, String texto) {
        Matcher m = padrao.matcher(texto);
        return m.find() ? m.group(1).trim() : "";
    }
}