package cabenobolso.persistence;

import cabenobolso.model.Planejamento;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Implementação por serialização de objetos. O Planejamento é gravado como um
 * único grafo, então as referências entre despesas e participantes são
 * preservadas (sem duplicar participantes). Fluxos fechados com try-with-resources.
 */
public class ArquivoPersistencia implements Persistencia {

    @Override
    public void salvar(Planejamento planejamento, File arquivo) throws PersistenciaException {
        if (planejamento == null || arquivo == null) {
            throw new PersistenciaException("Nada para salvar ou arquivo não informado.");
        }
        // Grava primeiro num arquivo temporário para não corromper o original em caso de falha
        File temp = new File(arquivo.getAbsoluteFile().getParentFile(), arquivo.getName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(temp)))) {
            out.writeObject(planejamento);
        } catch (IOException e) {
            temp.delete();
            throw new PersistenciaException("Não foi possível salvar o arquivo: " + e.getMessage(), e);
        }
        try {
            Files.move(temp.toPath(), arquivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível concluir o salvamento: " + e.getMessage(), e);
        }
    }

    @Override
    public Planejamento carregar(File arquivo) throws PersistenciaException {
        if (arquivo == null || !arquivo.isFile()) {
            throw new PersistenciaException("Arquivo não encontrado: "
                    + (arquivo == null ? "(nenhum)" : arquivo.getName()));
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(arquivo)))) {
            Object obj = in.readObject();
            if (!(obj instanceof Planejamento)) {
                throw new PersistenciaException("O arquivo não contém um planejamento válido.");
            }
            return (Planejamento) obj;
        } catch (FileNotFoundException e) {
            throw new PersistenciaException("Arquivo não encontrado: " + arquivo.getName(), e);
        } catch (StreamCorruptedException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("Arquivo inválido ou corrompido: " + arquivo.getName(), e);
        } catch (InvalidClassException e) {
            throw new PersistenciaException("Arquivo de versão incompatível: " + arquivo.getName(), e);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao ler o arquivo: " + e.getMessage(), e);
        }
    }
}
