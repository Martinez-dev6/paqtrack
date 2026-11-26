package co.edu.uts.forentrack.modelo;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Enlace de un solo uso para definir o recuperar la contrasena (HU-02, HU-03). */
@Document(collection = "tokens_contrasena")
public class TokenContrasena {

    @Id
    private String id;
    @Indexed(unique = true)
    private String token;
    @Indexed
    private String correo;
    private Instant creadoEn;
    private Instant expiraEn;
    private boolean usado;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Instant getCreadoEn() { return creadoEn; }
    public void setCreadoEn(Instant creadoEn) { this.creadoEn = creadoEn; }
    public Instant getExpiraEn() { return expiraEn; }
    public void setExpiraEn(Instant expiraEn) { this.expiraEn = expiraEn; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
