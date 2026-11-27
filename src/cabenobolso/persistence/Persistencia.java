package cabenobolso.persistence;

import cabenobolso.model.Planejamento;

import java.io.File;

/** Contrato de persistência usado pelo controlador (independente do formato). */
public interface Persistencia {

    void salvar(Planejamento planejamento, File arquivo) throws PersistenciaException;

    Planejamento carregar(File arquivo) throws PersistenciaException;
}
