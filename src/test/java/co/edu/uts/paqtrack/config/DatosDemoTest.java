package co.edu.uts.paqtrack.config;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.uts.paqtrack.dominio.ReglasMovimiento;
import co.edu.uts.paqtrack.modelo.EstadoOrden;
import co.edu.uts.paqtrack.modelo.EstadoPaquete;
import co.edu.uts.paqtrack.modelo.Movimiento;
import co.edu.uts.paqtrack.modelo.Orden;
import co.edu.uts.paqtrack.modelo.Paquete;
import co.edu.uts.paqtrack.modelo.TipoMovimiento;
import co.edu.uts.paqtrack.repositorio.MovimientoRepository;
import co.edu.uts.paqtrack.repositorio.OrdenRepository;
import co.edu.uts.paqtrack.repositorio.PaqueteRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Los datos de demostracion del sitio en linea respetan la maquina de estados y las reglas de la orden. */
@SpringBootTest(properties = {
    "paqtrack.datos-demo=true",
    "spring.datasource.url=jdbc:h2:mem:demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
})
class DatosDemoTest {

    @Autowired private OrdenRepository ordenes;
    @Autowired private PaqueteRepository paquetes;
    @Autowired private MovimientoRepository movimientos;

    @Test
    void creaTresOrdenesEnDistintosEstados() {
        List<Orden> todas = ordenes.findAllByOrderByCreadoEnDesc();
        assertThat(todas).extracting(Orden::getEstado)
                .containsExactlyInAnyOrder(EstadoOrden.CERRADA, EstadoOrden.EN_PROCESO, EstadoOrden.ABIERTA);
    }

    @Test
    void cadaMovimientoDelHistorialEsUnaTransicionPermitida() {
        List<Paquete> todos = paquetes.findAll();
        assertThat(todos).hasSize(4);
        for (Paquete p : todos) {
            List<Movimiento> historial = movimientos.findByPaquete_CodigoOrderBySecuenciaAsc(p.getCodigo());
            assertThat(historial.get(0).getTipo()).isEqualTo(TipoMovimiento.REGISTRO);
            for (Movimiento m : historial.subList(1, historial.size())) {
                assertThat(ReglasMovimiento.fila(m.getEstadoAnterior(), m.getTipo()))
                        .as("%s de %s", m.getTipo(), p.getCodigo()).isPresent()
                        .get().extracting(ReglasMovimiento.Fila::hacia).isEqualTo(m.getEstadoNuevo());
            }
            assertThat(historial.get(historial.size() - 1).getEstadoNuevo()).isEqualTo(p.getEstado());
        }
    }

    @Test
    void laOrdenCerradaTieneTodosSusPaquetesEntregados() {
        Orden cerrada = ordenes.findByEstadoOrderByCreadoEnDesc(EstadoOrden.CERRADA).get(0);
        assertThat(paquetes.countByOrden_CodigoAndEstadoNot(cerrada.getCodigo(), EstadoPaquete.ENTREGADO)).isZero();
    }
}
