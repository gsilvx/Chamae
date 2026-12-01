package Controller;
    import model.Atendente;
    import model.Atendimento;
    import model.Senha;
    import dto.AtendimentoDTO;

    import persistence.IAtendente;
    import persistence.IAtendimento;
    import persistence.ISenha;

    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;

public class AtendimentoController {
    private final IAtendente atendenteDAO;
    private final IAtendimento atendimentoDAO;
    private final ISenha senhaDAO;

    public AtendimentoController(IAtendente atendenteDAO,
                                 IAtendimento atendimentoDAO,
                                 ISenha senhaDAO) {

        this.atendenteDAO = atendenteDAO;
        this.atendimentoDAO = atendimentoDAO;
        this.senhaDAO = senhaDAO;
    }

    public AtendimentoDTO iniciarAtendimento(int idAtendente,
                                             String numeroSenha)
            throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(idAtendente);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        Senha senha = senhaDAO.buscarPorNumero(numeroSenha);

        if (senha == null) {
            throw new IllegalArgumentException("Senha nao encontrada!");
        }

        for (Atendimento existente : atendimentoDAO.listar()) {

            if (existente.getSenha().getNumero().equals(numeroSenha)) {
                throw new IllegalStateException("Senha ja possui atendimento!");
            }

            if (existente.getIdAtendente() == idAtendente
                    && existente.getFim() == null) {
                throw new IllegalStateException("Atendente ja possui atendimento ativo!");
            }
        }

        Atendimento atendimento = atendente.iniciarAtendimento(senha);

        atendimentoDAO.salvar(atendimento);

        atendenteDAO.atualizar(atendente);

        return paraDTO(atendimento);
    }

    public void finalizarAtendimento(int idAtendimento)
            throws IOException {

        Atendimento atendimento =
                atendimentoDAO.buscarPorId(idAtendimento);

        if (atendimento == null) {
            throw new IllegalArgumentException("Atendimento nao encontrado!");
        }

        Atendente atendente =
                atendenteDAO.buscarPorId(atendimento.getIdAtendente());

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        atendente.finalizarAtendimento(atendimento);

        atendimentoDAO.atualizar(atendimento);

        atendenteDAO.atualizar(atendente);
    }

    public List<AtendimentoDTO> listar() throws IOException {

        List<AtendimentoDTO> lista = new ArrayList<>();

        for (Atendimento atendimento : atendimentoDAO.listar()) {
            lista.add(paraDTO(atendimento));
        }

        return lista;
    }

    public AtendimentoDTO buscarPorId(int id) throws IOException {

        Atendimento atendimento = atendimentoDAO.buscarPorId(id);

        if (atendimento == null) {
            throw new IllegalArgumentException("Atendimento nao encontrado!");
        }

        return paraDTO(atendimento);
    }

    private AtendimentoDTO paraDTO(Atendimento atendimento) {

        return new AtendimentoDTO(
                atendimento.getId(),
                atendimento.getIdAtendente(),
                atendimento.getSenha().getNumero(),
                atendimento.getInicio(),
                atendimento.getFim(),
                atendimento.getDuracao()
        );
    }
}
