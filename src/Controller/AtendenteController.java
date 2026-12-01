package Controller;
import model.Atendente;
import dto.AtendenteDTO;
import enums.StatusAtendente;
import persistence.IAtendente;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AtendenteController {
    private final IAtendente atendenteDAO;

    public AtendenteController(IAtendente atendenteDAO) {
        this.atendenteDAO = atendenteDAO;
    }

    public void cadastrar(String nome) throws IOException {

        Atendente atendente = new Atendente(nome);

        atendenteDAO.salvar(atendente);
    }

    public List<AtendenteDTO> listar() throws IOException {

        List<AtendenteDTO> lista = new ArrayList<>();

        for (Atendente atendente : atendenteDAO.listar()) {
            lista.add(paraDTO(atendente));
        }

        return lista;
    }

    public AtendenteDTO buscarPorId(int id) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        return paraDTO(atendente);
    }

    public void atualizar(int id, String nome) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        atendente.setNome(nome);

        atendenteDAO.atualizar(atendente);
    }

    public void excluir(int id) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        if (atendente.getStatusAtendente() == StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente ocupado!");
        }

        atendenteDAO.excluir(id);
    }

    private AtendenteDTO paraDTO(Atendente atendente) {

        return new AtendenteDTO(
                atendente.getId(),
                atendente.getNome(),
                atendente.getStatusAtendente()
        );
    }
}
