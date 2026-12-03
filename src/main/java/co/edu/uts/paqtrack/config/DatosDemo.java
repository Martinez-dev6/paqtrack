package co.edu.uts.paqtrack.config;

import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.modelo.TipoPaquete;
import co.edu.uts.paqtrack.modelo.Usuario;
import co.edu.uts.paqtrack.repositorio.ContadorRepository;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import co.edu.uts.paqtrack.repositorio.UsuarioRepository;
import co.edu.uts.paqtrack.util.Fechas;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Year;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos de demostracion para la version publicada en linea (paqtrack.datos-demo=true).
 * Crea tres ordenes en distintos estados, con paquetes que siguen la maquina de estados y su
 * historial completo, para que quien visite el demo vea el sistema con informacion.
 * En el equipo local esta desactivado. Todos los datos son ficticios (Ley 1581 de 2012).
 */
@Component
@Order(2)
public class DatosDemo implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosDemo.class);

    private final OrdenRepository ordenes;
    private final PaqueteRepository paquetes;
    private final MovimientoRepository movimientos;
    private final UsuarioRepository usuarios;
    private final ContadorRepository contadores;
    private final boolean activo;

    private Instant reloj;

    public DatosDemo(OrdenRepository ordenes, PaqueteRepository paquetes, MovimientoRepository movimientos,
                     UsuarioRepository usuarios, ContadorRepository contadores,
                     @Value("${paqtrack.datos-demo:false}") boolean activo) {
        this.ordenes = ordenes;
        this.paquetes = paquetes;
        this.movimientos = movimientos;
        this.usuarios = usuarios;
        this.contadores = contadores;
        this.activo = activo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!activo || ordenes.count() > 0 || usuarios.count() == 0) {
            return;
        }
        Usuario asesor = usuario("asesor1@paqtrack.test");
        Usuario bodega = usuario("bodega1@paqtrack.test");
        Usuario mensajero = usuario("mensajero1@paqtrack.test");
        Usuario jefe = usuario("jefe1@paqtrack.test");
        reloj = Instant.now().minus(Duration.ofDays(2));

        // 1) Orden entregada y cerrada, con el historial completo.
        Orden o1 = orden(asesor, "Carlos Ruiz", "3014567890", "Laura Mejía", "Carrera 7 # 45-12, oficina 302",
                "Bogotá", "3157654321", "Entregar en horario de oficina");
        Paquete p1 = paquete(o1, asesor, TipoPaquete.SOBRE, "Documentos contractuales firmados", "0.30", 50_000L);
        mover(p1, bodega, TipoMovimiento.RECEPCION, "Mostrador", "BOD-001 · Bodega Central (Bucaramanga)",
                EstadoPaquete.EN_BODEGA, null);
        p1.setBodegaCodigo("BOD-001");
        mover(p1, bodega, TipoMovimiento.DESPACHO, "BOD-001 · Bodega Central (Bucaramanga)", "Ruta",
                EstadoPaquete.EN_RUTA, "Sale en la ruta de la mañana");
        p1.setRecibidoPor("Laura Mejía");
        mover(p1, mensajero, TipoMovimiento.ENTREGA, "Ruta", "Destinatario", EstadoPaquete.ENTREGADO, null);
        p1.setUbicacion("Entregado a Laura Mejía");
        cambiarEstado(o1, jefe, EstadoOrden.EN_PROCESO);
        cambiarEstado(o1, jefe, EstadoOrden.CERRADA);

        // 2) Orden en proceso: un paquete guardado en estante y otro en traslado.
        Orden o2 = orden(asesor, "Diana Torres", "3023456789", "Andrés Pinto", "Calle 36 # 27-50, barrio Cabecera",
                "Cúcuta", "3176543210", null);
        Paquete p2 = paquete(o2, asesor, TipoPaquete.CAJA, "Repuestos de computador", "4.80", 420_000L);
        mover(p2, bodega, TipoMovimiento.RECEPCION, "Mostrador", "BOD-001 · Bodega Central (Bucaramanga)",
                EstadoPaquete.EN_BODEGA, null);
        mover(p2, bodega, TipoMovimiento.ALMACENAMIENTO, "BOD-001 · Zona de recepción", "BOD-001 · Estante B-01",
                EstadoPaquete.EN_BODEGA, null);
        p2.setBodegaCodigo("BOD-001");
        p2.setUbicacionInterna("Estante B-01");
        p2.setUbicacion("BOD-001 · Bodega Central (Bucaramanga) · Estante B-01");

        Paquete p3 = paquete(o2, asesor, TipoPaquete.FRAGIL, "Monitor de 24 pulgadas", "6.20", 780_000L);
        mover(p3, bodega, TipoMovimiento.RECEPCION, "Mostrador", "BOD-001 · Bodega Central (Bucaramanga)",
                EstadoPaquete.EN_BODEGA, null);
        mover(p3, bodega, TipoMovimiento.TRASLADO, "BOD-001 · Bodega Central (Bucaramanga)",
                "BOD-002 · Bodega Norte (Cúcuta)", EstadoPaquete.EN_TRASLADO, "Sale en el camión de las 14:00");
        p3.setBodegaCodigo("BOD-001");
        p3.setBodegaDestinoCodigo("BOD-002");
        p3.setUbicacion("En traslado hacia BOD-002");
        cambiarEstado(o2, jefe, EstadoOrden.EN_PROCESO);

        // 3) Orden recien abierta con un paquete en el mostrador.
        Orden o3 = orden(asesor, "Jorge Silva", "6076341122", "Sofía Herrera", "Avenida 0 # 12-34, Caobos",
                "Cúcuta", "3201239876", null);
        paquete(o3, asesor, TipoPaquete.CAJA, "Libros universitarios", "6.50", 280_000L);

        paquetes.saveAll(java.util.List.of(p1, p2, p3));
        LOG.info("Se crearon 3 órdenes de demostración con sus paquetes e historial");
    }

    private Usuario usuario(String correo) {
        return usuarios.findByCorreo(correo).orElseThrow();
    }

    private Instant tic() {
        reloj = reloj.plus(Duration.ofMinutes(47));
        return reloj;
    }

    private Orden orden(Usuario creador, String remitente, String telRemitente, String destinatario, String direccion,
                        String ciudad, String telDestinatario, String observaciones) {
        int anio = Year.now(Fechas.ZONA).getValue();
        Orden o = new Orden();
        o.setCodigo(String.format("ORD-%d-%04d", anio, contadores.siguiente("orden-" + anio)));
        o.setRemitenteNombre(remitente);
        o.setRemitenteTelefono(telRemitente);
        o.setDestinatarioNombre(destinatario);
        o.setDestinatarioDireccion(direccion);
        o.setDestinatarioCiudad(ciudad);
        o.setDestinatarioTelefono(telDestinatario);
        o.setObservaciones(observaciones);
        o.setEstado(EstadoOrden.ABIERTA);
        o.setCreadoPor(creador.getCorreo());
        o.setCreadoPorNombre(creador.getNombre());
        o.setCreadoEn(tic());
        return ordenes.save(o);
    }

    private Paquete paquete(Orden orden, Usuario registrador, TipoPaquete tipo, String descripcion, String peso,
                            long valor) {
        Paquete p = new Paquete();
        p.setCodigo(String.format("%s-PQ-%03d", orden.getCodigo(), contadores.siguiente("paquetes-" + orden.getCodigo())));
        p.setOrden(orden);
        p.setTipo(tipo);
        p.setDescripcion(descripcion);
        p.setPesoKg(new BigDecimal(peso));
        p.setValorDeclarado(valor);
        Instant ahora = tic();
        p.setFechaRecepcion(LocalDateTime.ofInstant(ahora.minus(Duration.ofMinutes(10)), Fechas.ZONA));
        p.setRegistradoPor(registrador.getCorreo());
        p.setRegistradoPorNombre(registrador.getNombre());
        p.setRegistradoEn(ahora);
        p.setEstado(EstadoPaquete.REGISTRADO);
        p.setUbicacion(Paquete.UBICACION_INICIAL);
        paquetes.save(p);

        Movimiento registro = new Movimiento();
        registro.setPaquete(p);
        registro.setSecuencia(1);
        registro.setTipo(TipoMovimiento.REGISTRO);
        registro.setEstadoNuevo(EstadoPaquete.REGISTRADO);
        registro.setDestino(Paquete.UBICACION_INICIAL);
        registro.setUsuario(registrador.getCorreo());
        registro.setUsuarioNombre(registrador.getNombre());
        registro.setRol(registrador.getRol());
        registro.setFechaHora(ahora);
        movimientos.save(registro);
        return p;
    }

    private Movimiento mover(Paquete p, Usuario quien, TipoMovimiento tipo, String origen, String destino,
                             EstadoPaquete nuevo, String observacion) {
        Movimiento m = new Movimiento();
        m.setPaquete(p);
        m.setSecuencia((int) movimientos.countByPaquete_Codigo(p.getCodigo()) + 1);
        m.setTipo(tipo);
        m.setEstadoAnterior(p.getEstado());
        m.setEstadoNuevo(nuevo);
        m.setOrigen(origen);
        m.setDestino(destino);
        m.setUsuario(quien.getCorreo());
        m.setUsuarioNombre(quien.getNombre());
        m.setRol(quien.getRol());
        m.setFechaHora(tic());
        m.setObservacion(observacion);
        if (tipo == TipoMovimiento.ENTREGA) {
            m.setRecibidoPor(p.getRecibidoPor());
        }
        p.setEstado(nuevo);
        if (nuevo == EstadoPaquete.EN_BODEGA) {
            p.setUbicacionInterna("Zona de recepción");
            p.setUbicacion(destino + " · Zona de recepción");
        } else if (nuevo == EstadoPaquete.EN_RUTA) {
            p.setUbicacionInterna(null);
            p.setUbicacion("En ruta");
        }
        return movimientos.save(m);
    }

    private void cambiarEstado(Orden o, Usuario jefe, EstadoOrden nuevo) {
        o.setEstado(nuevo);
        o.setEstadoCambiadoPor(jefe.getCorreo());
        o.setEstadoCambiadoPorNombre(jefe.getNombre());
        o.setEstadoCambiadoEn(tic());
        ordenes.save(o);
    }
}
