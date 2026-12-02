package Controller;
    import model.Atendente;
    import model.Atendimento;
    import model.Senha;
    import dto.AtendimentoDTO;
    import enums.StatusAtendente;
    import enums.StatusSenha;

    import persistence.IAtendente;
    import persistence.IAtendimento;
    import persistence.ISenha;
    import service.SistemaFila;

    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;

public class AtendimentoController {
    private final IAtendente atendenteDAO;
    private final IAtendimento atendimentoDAO;
    private final ISenha senhaDAO;
    private final SistemaFila sistemaFila;

    public AtendimentoController(IAtendente atendenteDAO,
                                 IAtendimento atendimentoDAO,
                                 ISenha senhaDAO,
                                 SistemaFila sistemaFila) {

        this.atendenteDAO = atendenteDAO;
        this.atendimentoDAO = atendimentoDAO;
        this.senhaDAO = senhaDAO;
        this.sistemaFila = sistemaFila;
    }

    // Chama a proxima senha da fila (na estrategia atual) para este atendente.
    // Confere o atendente ANTES de tirar a senha da fila: se ele nao puder
    // atender, a senha continua aguardando. Retorna null se a fila estiver vazia.
    public AtendimentoDTO chamarProximo(int idAtendente) throws IOException {

        Atendente atendente = atendenteDAO.buscarPorId(idAtendente);

        if (atendente == null) {
            throw new IllegalArgumentException("Atendente nao encontrado!");
        }

        if (atendente.getStatusAtendente() == StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente ocupado!");
        }

        for (Atendimento existente : atendimentoDAO.listar()) {

            if (existente.getIdAtendente() == idAtendente
                    && existente.getFim() == null) {
                throw new IllegalStateException("Atendente ja possui atendimento ativo!");
            }
        }

        Senha senha = sistemaFila.chamarProximo();

        if (senha == null) {
            return null;
        }

        try {
            Atendimento atendimento = atendente.iniciarAtendimento(senha);

            atendimentoDAO.salvar(atendimento);

            atendenteDAO.atualizar(atendente);

            return paraDTO(atendimento);

        } catch (IOException | RuntimeException e) {
            // Nao conseguiu registrar o atendimento: a senha volta para a fila.
            sistemaFila.devolverSenha(senha);
            throw e;
        }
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

        // A senha tambem termina: passa de EM_ATENDIMENTO para CONCLUIDA.
        Senha senha = atendimento.getSenha();
        senha.alterarStatus(StatusSenha.CONCLUIDA);

        atendimentoDAO.atualizar(atendimento);

        senhaDAO.atualizar(senha);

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
                atendimento.getSenha().getCliente().getNome(),
                atendimento.getInicio(),
                atendimento.getFim(),
                atendimento.getDuracao()
        );
    }
}
