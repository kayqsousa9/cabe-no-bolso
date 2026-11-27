package cabenobolso;

import cabenobolso.model.Planejamento;
import cabenobolso.persistence.ArquivoPersistencia;

import java.io.File;

/** Gera dados/passeio-turma.cnb com o caso de referência, para abrir na aplicação. */
public class GerarExemplo {

    public static void main(String[] args) throws Exception {
        File pasta = new File("dados");
        pasta.mkdirs();
        Planejamento p = TestesReferencia.casoPrincipal();
        File f = new File(pasta, "passeio-turma.cnb");
        new ArquivoPersistencia().salvar(p, f);
        System.out.println("Arquivo gerado: " + f.getPath());
    }
}
