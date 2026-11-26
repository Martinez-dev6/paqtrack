package co.edu.uts.paqtrack.repositorio;

import co.edu.uts.paqtrack.modelo.Movimiento;
import org.springframework.data.mongodb.core.MongoTemplate;

/** Implementacion de MovimientoInsercion: usa insert, que falla si el documento ya existe (nunca reemplaza). */
class MovimientoInsercionImpl implements MovimientoInsercion {

    private final MongoTemplate mongo;

    MovimientoInsercionImpl(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Movimiento insertar(Movimiento movimiento) {
        if (movimiento.getId() != null) {
            throw new IllegalArgumentException("Un movimiento del historial no se puede modificar");
        }
        return mongo.insert(movimiento);
    }
}
