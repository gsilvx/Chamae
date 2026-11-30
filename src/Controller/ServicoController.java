package Controller;

import dto.ServicoDTO;
import model.Senha;
import model.Servico;
import persistence.ISenha;
import persistence.IServico;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ServicoController {
    private final IServico servicoDAO;
    private final ISenha senhaDAO;

    public ServicoController(IServico servicoDAO, ISenha senhaDAO) {
        this.servicoDAO = servicoDAO;
        this.senhaDAO = senhaDAO;
    }

    public void cadastrar(String nome, String descricao) throws IOException {

        servicoDAO.salvar(new Servico(nome, descricao));
    }

    public List<ServicoDTO> listar() throws IOException {

        List<ServicoDTO> lista = new ArrayList<>();

        for (Servico servico : servicoDAO.listar()) {
            lista.add(paraDTO(servico));
        }

        return lista;
    }

    public ServicoDTO buscarPorId(int id) throws IOException {

        return paraDTO(buscarServico(id));
    }

    public void atualizar(int id, String nome, String descricao) throws IOException {

        Servico servico = buscarServico(id);

        servico.editarServico(nome, descricao);

        servicoDAO.atualizar(servico);
    }

    public void excluir(int id) throws IOException {

        buscarServico(id);

        // Senhas apontam para o servico pelo id; excluir quebraria a leitura do senhas.csv.
        for (Senha senha : senhaDAO.listar()) {
            if (senha.getServico().getId() == id) {
                throw new IllegalStateException("Servico possui senhas emitidas!");
            }
        }

        servicoDAO.excluir(id);
    }

    private Servico buscarServico(int id) throws IOException {

        Servico servico = servicoDAO.buscarPorId(id);

        if (servico == null) {
            throw new IllegalArgumentException("Servico nao encontrado!");
        }

        return servico;
    }

    private ServicoDTO paraDTO(Servico servico) {

        return new ServicoDTO(
                servico.getId(),
                servico.getNome(),
                servico.getDescricao()
        );
    }
}
