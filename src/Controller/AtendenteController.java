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

// CONTROLLER: ponte entre a tela e o DAO. Aqui ficam as regras de negocio.
public class AtendenteController {
    // tipo da INTERFACE, nao da classe concreta (polimorfismo):
    // trocar CSV por banco nao muda nada aqui
    private final IAtendente atendenteDAO;
    private final IAtendimento atendimentoDAO;

    // injecao de dependencia: os DAOs chegam prontos pelo construtor (ver Main)
    public AtendenteController(IAtendente atendenteDAO, IAtendimento atendimentoDAO) {
        this.atendenteDAO = atendenteDAO;
        this.atendimentoDAO = atendimentoDAO;
    }

    public void cadastrar(String nome, int guiche) throws IOException {

        // os setters da model ja validam nome e guiche aqui
        Atendente atendente = new Atendente(nome, guiche);

        // 0 = nenhum atendente para ignorar (cadastro novo)
        validarGuicheLivre(guiche, 0);

        atendenteDAO.salvar(atendente);
    }

    // tela recebe DTO, nunca a model
    public List<AtendenteDTO> listar() throws IOException {

        List<AtendenteDTO> lista = new ArrayList<>();

        for (Atendente atendente : atendenteDAO.listar()) {
            lista.add(paraDTO(atendente));
        }

        return lista;
    }

    public AtendenteDTO buscarPorId(int id) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(id);

        // trata o null que o DAO devolve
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

        // altera pelos setters = passa pela validacao da model
        atendente.setNome(nome);
        atendente.setGuiche(guiche);

        // passa o proprio id para ignorar: ele pode manter o mesmo guiche
        validarGuicheLivre(guiche, id);

        atendenteDAO.atualizar(atendente);
    }

    // REGRA DE NEGOCIO: dois atendentes nao podem ter o mesmo guiche
    private void validarGuicheLivre(int guiche, int idIgnorado) throws IOException {

        for (Atendente outro : atendenteDAO.listar()) {
            if (outro.getGuiche() == guiche && outro.getId() != idIgnorado) {
                throw new IllegalStateException("Guiche " + guiche + " ja pertence a " + outro.getNome() + "!");
            }
        }
    }

    public void excluir(int id) throws IOException {

        // 1) precisa existir
        Atendente atendente = atendenteDAO.buscarPorId(id);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        // 2) nao exclui quem esta atendendo (usa o enum StatusAtendente)
        if (atendente.getStatusAtendente() == StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente ocupado!");
        }

        // 3) nao exclui quem tem historico: quebraria atendimentos e indicadores
        for (Atendimento atendimento : atendimentoDAO.listar()) {
            if (atendimento.getIdAtendente() == id) {
                throw new IllegalStateException("Atendente possui atendimentos registrados!");
            }
        }

        // passou em tudo: agora sim o DAO exclui
        atendenteDAO.excluir(id);
    }

    // model -> DTO: so dados, sem regra nem setter.
    // A tela exibe, mas nao consegue alterar o atendente.
    private AtendenteDTO paraDTO(Atendente atendente) {

        return new AtendenteDTO(
                atendente.getId(),
                atendente.getNome(),
                atendente.getGuiche(),
                atendente.getStatusAtendente()
        );
    }
}
