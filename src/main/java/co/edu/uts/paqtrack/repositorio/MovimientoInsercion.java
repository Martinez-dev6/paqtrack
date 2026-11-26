package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Movimiento;

/** Unica operacion de escritura del historial: insertar un movimiento nuevo. */
public interface MovimientoInsercion {

    Movimiento insertar(Movimiento movimiento);
}
