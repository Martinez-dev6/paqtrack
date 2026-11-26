package co.edu.uts.forentrack.servicio;

import co.edu.uts.forentrack.modelo.Contador;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/** Genera consecutivos sin repetir, aunque dos usuarios registren al mismo tiempo. */
@Service
public class ContadorService {

    private final MongoTemplate mongo;

    public ContadorService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public long siguiente(String clave) {
        Query consulta = Query.query(Criteria.where("_id").is(clave));
        Update incremento = new Update().inc("valor", 1);
        Contador contador = mongo.findAndModify(consulta, incremento,
                FindAndModifyOptions.options().returnNew(true).upsert(true), Contador.class);
        if (contador == null) {
            throw new IllegalStateException("No se pudo generar el consecutivo " + clave);
        }
        return contador.getValor();
    }
}
