package co.edu.uts.paqtrack.externo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.text.Collator;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * CR-003 (ADR-05): consume la API publica API Colombia (https://api-colombia.com), sin registro ni llave,
 * para ofrecer la lista oficial de municipios al registrar una orden.
 *
 * <p>La consulta la hace el servidor con {@link RestClient}; PaqTrack no publica ninguna API propia.
 * BR-PT-53: la lista se guarda en memoria 24 horas; si la API falla se reintenta a los 5 minutos.
 * BR-PT-54: si la API no responde se devuelve una lista vacia y el formulario permite escribir la ciudad.
 */
@Component
public class ApiColombia {

    private static final Logger LOG = LoggerFactory.getLogger(ApiColombia.class);
    private static final Duration VIGENCIA = Duration.ofHours(24);
    private static final Duration REINTENTO = Duration.ofMinutes(5);
    private static final Duration ESPERA = Duration.ofSeconds(5);

    private final RestClient cliente;
    private final boolean activa;

    private List<String> ciudades = List.of();
    private Instant proximaConsulta = Instant.MIN;

    @Autowired
    public ApiColombia(RestClient.Builder builder,
                       @Value("${paqtrack.api-colombia.url:https://api-colombia.com/api/v1}") String url) {
        this(conEspera(builder).baseUrl(url).build(), url != null && !url.isBlank());
    }

    /** Para las pruebas: recibe un cliente ya armado (por ejemplo, con un servidor simulado). */
    ApiColombia(RestClient cliente, boolean activa) {
        this.cliente = cliente;
        this.activa = activa;
    }

    /** REQ-PT-065: municipios como «Ciudad (Departamento)» en orden alfabetico; vacia si la API no responde. */
    public synchronized List<String> ciudades() {
        if (activa && Instant.now().isAfter(proximaConsulta)) {
            try {
                ciudades = consultar();
                proximaConsulta = Instant.now().plus(VIGENCIA);
                LOG.info("API Colombia: {} municipios cargados", ciudades.size());
            } catch (RuntimeException e) {
                proximaConsulta = Instant.now().plus(REINTENTO);
                LOG.warn("API Colombia no respondió: {}", e.getMessage());
            }
        }
        return ciudades;
    }

    /** Carga la lista en segundo plano al arrancar, para que el primer formulario abra rapido. */
    @EventListener(ApplicationReadyEvent.class)
    public void precargar() {
        if (activa) {
            Thread.ofVirtual().name("api-colombia").start(this::ciudades);
        }
    }

    /** REQ-PT-066: devuelve la ciudad tal como esta en la lista (sin importar mayusculas), si existe. */
    public Optional<String> buscar(String ciudad) {
        if (ciudad == null) {
            return Optional.empty();
        }
        String buscada = ciudad.trim();
        return ciudades().stream().filter(c -> c.equalsIgnoreCase(buscada)).findFirst();
    }

    private List<String> consultar() {
        Departamento[] departamentos = cliente.get().uri("/Department").retrieve().body(Departamento[].class);
        Ciudad[] municipios = cliente.get().uri("/City").retrieve().body(Ciudad[].class);
        if (departamentos == null || municipios == null || municipios.length == 0) {
            throw new IllegalStateException("respuesta vacía");
        }
        Map<Integer, String> nombres = Arrays.stream(departamentos)
                .collect(Collectors.toMap(Departamento::id, Departamento::name, (a, b) -> a));
        Collator orden = Collator.getInstance(Locale.forLanguageTag("es-CO"));
        return Arrays.stream(municipios)
                .filter(c -> c.name() != null && nombres.containsKey(c.departmentId()))
                .map(c -> c.name().trim() + " (" + nombres.get(c.departmentId()) + ")")
                .distinct()
                .sorted(orden)
                .toList();
    }

    private static RestClient.Builder conEspera(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(ESPERA);
        fabrica.setReadTimeout(ESPERA);
        return builder.requestFactory(fabrica);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ciudad(Integer id, String name, Integer departmentId) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Departamento(Integer id, String name) { }
}
