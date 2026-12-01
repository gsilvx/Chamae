package Controller;
import model.Atendente;
import model.Atendimento;
import dto.AtendenteDTO;
import enums.StatusAtendente;
import persistence.IAtendente;
import persistence.IAtendimento;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AtendenteController {
    private final IAtendente atendenteDAO;
    private final IAtendimento atendimentoDAO;

    public AtendenteController(IAtendente atendenteDAO, IAtendimento atendimentoDAO) {
        this.atendenteDAO = atendenteDAO;
        this.atendimentoDAO = atendimentoDAO;
    }

    public void cadastrar(String nome, int guiche) throws IOException {

        Atendente atendente = new Atendente(nome, guiche);

        validarGuicheLivre(guiche, 0);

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

    public void atualizar(int id, String nome, int guiche) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        atendente.setNome(nome);
        atendente.setGuiche(guiche);

        validarGuicheLivre(guiche, id);

        atendenteDAO.atualizar(atendente);
    }

    // Cada atendente tem um guiche unico. idIgnorado = o proprio atendente
    // (ao editar, ele pode manter o mesmo guiche); 0 ao cadastrar um novo.
    private void validarGuicheLivre(int guiche, int idIgnorado) throws IOException {

        for (Atendente outro : atendenteDAO.listar()) {
            if (outro.getGuiche() == guiche && outro.getId() != idIgnorado) {
                throw new IllegalStateException("Guiche " + guiche + " ja pertence a " + outro.getNome() + "!");
            }
        }
    }

    public void excluir(int id) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        if (atendente.getStatusAtendente() == StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente ocupado!");
        }

        // Atendimentos apontam para o atendente pelo id; excluir quebraria o historico.
        for (Atendimento atendimento : atendimentoDAO.listar()) {
            if (atendimento.getIdAtendente() == id) {
                throw new IllegalStateException("Atendente possui atendimentos registrados!");
            }
        }

        atendenteDAO.excluir(id);
    }

    private AtendenteDTO paraDTO(Atendente atendente) {

        return new AtendenteDTO(
                atendente.getId(),
                atendente.getNome(),
                atendente.getGuiche(),
                atendente.getStatusAtendente()
        );
    }
}
