package achadosperdidos.demo.service;

// DTOs utilizados para receber e devolver informações.
import achadosperdidos.demo.dto.AtualizacaoObjetoDTO;
import achadosperdidos.demo.dto.CadastroObjetoDTO;
import achadosperdidos.demo.dto.ObjetoRespostaDTO;

// Entidades e enums do sistema.
import achadosperdidos.demo.entity.Objeto;
import achadosperdidos.demo.entity.Usuario;
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;

// Exceções.
import achadosperdidos.demo.exception.RecursoNaoEncontradoException;
import achadosperdidos.demo.exception.RegraNegocioException;

// Repositórios.
import achadosperdidos.demo.repository.ObjetoRepository;
import achadosperdidos.demo.repository.UsuarioRepository;

// Recursos do Spring.
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

// Regras de negócio dos anúncios de objetos perdidos e encontrados.
//
// Regras principais:
// - Qualquer usuário logado vê os anúncios PENDENTES.
// - Anúncios DEVOLVIDOS ou ENCERRADOS só aparecem para o dono e para o admin.
// - Só o dono ou o admin pode editar, excluir e alterar o status/fotos.
// - Depois de DEVOLVIDO ou ENCERRADO, o anúncio não pode mais ser alterado
//   (só excluído).
@Service
public class ObjetoService {

    // Quantidade máxima de fotos por anúncio.
    private static final int MAX_FOTOS = 5;

    private final ObjetoRepository objetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final FotoService fotoService;

    public ObjetoService(
            ObjetoRepository objetoRepository,
            UsuarioRepository usuarioRepository,
            FotoService fotoService
    ) {
        this.objetoRepository = objetoRepository;
        this.usuarioRepository = usuarioRepository;
        this.fotoService = fotoService;
    }

    // Cadastra um objeto perdido ou encontrado.
    @Transactional
    public ObjetoRespostaDTO cadastrar(
            CadastroObjetoDTO dados,
            String emailUsuario
    ) {

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Usuário não encontrado.")
                );

        Objeto objeto = new Objeto();

        objeto.setNome(dados.nome().trim());
        objeto.setDescricao(dados.descricao().trim());
        objeto.setCor(dados.cor().trim());
        objeto.setCategoria(dados.categoria().trim());
        objeto.setTipo(dados.tipo());
        objeto.setDataOcorrencia(dados.dataOcorrencia());
        objeto.setLocalEntrega(dados.localEntrega());
        objeto.setOutroLocal(aparar(dados.outroLocal()));

        // Todo anúncio começa com status PENDENTE.
        objeto.setStatus(StatusObjeto.PENDENTE);

        // Associa o anúncio ao usuário que o cadastrou.
        objeto.setUsuario(usuario);

        // Valida o local de entrega e limpa campos que não se aplicam.
        ajustarLocalEntrega(objeto);

        return converterParaDTO(objetoRepository.save(objeto));
    }

    // Lista os anúncios pendentes, do mais recente para o mais antigo.
    @Transactional(readOnly = true)
    public List<ObjetoRespostaDTO> listarTodos() {

        return objetoRepository
                .findByStatusOrderByDataPublicacaoDesc(StatusObjeto.PENDENTE)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Lista todos os anúncios do usuário logado, em qualquer status.
    @Transactional(readOnly = true)
    public List<ObjetoRespostaDTO> listarMeus(String emailUsuario) {

        return objetoRepository
                .findByUsuarioEmailOrderByDataPublicacaoDesc(emailUsuario)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Pesquisa anúncios pendentes pelo nome, cor ou categoria.
    @Transactional(readOnly = true)
    public List<ObjetoRespostaDTO> pesquisar(String termo) {

        String termoLimpo = termo == null ? "" : termo.trim();

        return objetoRepository
                .pesquisarPorStatus(termoLimpo, StatusObjeto.PENDENTE)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Busca um objeto pelo ID.
    // Anúncios que não estão pendentes só são visíveis para o dono e o admin.
    @Transactional(readOnly = true)
    public ObjetoRespostaDTO buscarPorId(
            Long id,
            String emailUsuario,
            boolean administrador
    ) {

        Objeto objeto = buscarObjeto(id);

        if (objeto.getStatus() != StatusObjeto.PENDENTE
                && !podeGerenciar(objeto, emailUsuario, administrador)) {
            throw new RecursoNaoEncontradoException("Objeto não encontrado.");
        }

        return converterParaDTO(objeto);
    }

    // Atualiza as informações de um objeto (inclusive o status).
    @Transactional
    public ObjetoRespostaDTO atualizar(
            Long id,
            AtualizacaoObjetoDTO dados,
            String emailUsuario,
            boolean administrador
    ) {

        Objeto objeto = buscarObjeto(id);

        verificarPermissao(objeto, emailUsuario, administrador, "editar");
        verificarAberto(objeto);

        // Atualiza somente os campos enviados.
        if (dados.nome() != null) objeto.setNome(dados.nome().trim());
        if (dados.descricao() != null) objeto.setDescricao(dados.descricao().trim());
        if (dados.cor() != null) objeto.setCor(dados.cor().trim());
        if (dados.categoria() != null) objeto.setCategoria(dados.categoria().trim());
        if (dados.tipo() != null) objeto.setTipo(dados.tipo());
        if (dados.dataOcorrencia() != null) {
            objeto.setDataOcorrencia(dados.dataOcorrencia());
        }
        if (dados.status() != null) objeto.setStatus(dados.status());
        if (dados.localEntrega() != null) {
            objeto.setLocalEntrega(dados.localEntrega());
        }
        if (dados.outroLocal() != null) {
            objeto.setOutroLocal(aparar(dados.outroLocal()));
        }

        // Valida o resultado final, considerando também os valores antigos.
        ajustarLocalEntrega(objeto);

        return converterParaDTO(objetoRepository.save(objeto));
    }

    // Exclui um anúncio e as fotos dele.
    @Transactional
    public void excluir(
            Long id,
            String emailUsuario,
            boolean administrador
    ) {

        Objeto objeto = buscarObjeto(id);

        verificarPermissao(objeto, emailUsuario, administrador, "excluir");

        List<String> fotos = new ArrayList<>(objeto.getFotos());

        objetoRepository.delete(objeto);

        // Apaga os arquivos das fotos do disco.
        fotos.forEach(fotoService::excluir);
    }

    // Adiciona uma foto ao anúncio.
    @Transactional
    public ObjetoRespostaDTO adicionarFoto(
            Long id,
            MultipartFile arquivo,
            String emailUsuario,
            boolean administrador
    ) {

        Objeto objeto = buscarObjeto(id);

        verificarPermissao(objeto, emailUsuario, administrador, "alterar");
        verificarAberto(objeto);

        if (objeto.getFotos().size() >= MAX_FOTOS) {
            throw new RegraNegocioException(
                    "Cada anúncio pode ter no máximo " + MAX_FOTOS + " fotos."
            );
        }

        String nomeArquivo = fotoService.salvar(arquivo);
        objeto.getFotos().add(nomeArquivo);

        return converterParaDTO(objeto);
    }

    // Remove uma foto do anúncio.
    @Transactional
    public ObjetoRespostaDTO removerFoto(
            Long id,
            String nomeArquivo,
            String emailUsuario,
            boolean administrador
    ) {

        Objeto objeto = buscarObjeto(id);

        verificarPermissao(objeto, emailUsuario, administrador, "alterar");
        verificarAberto(objeto);

        if (!objeto.getFotos().remove(nomeArquivo)) {
            throw new RecursoNaoEncontradoException(
                    "Foto não encontrada neste anúncio."
            );
        }

        fotoService.excluir(nomeArquivo);

        return converterParaDTO(objeto);
    }

    // ------------------------------------------------------------------
    // Métodos auxiliares
    // ------------------------------------------------------------------

    // Procura um objeto pelo identificador.
    private Objeto buscarObjeto(Long id) {

        return objetoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Objeto não encontrado.")
                );
    }

    // O dono do anúncio e o administrador podem gerenciá-lo.
    private boolean podeGerenciar(
            Objeto objeto,
            String emailUsuario,
            boolean administrador
    ) {
        return administrador
                || objeto.getUsuario().getEmail().equals(emailUsuario);
    }

    // Lança erro 403 se o usuário não puder gerenciar o anúncio.
    private void verificarPermissao(
            Objeto objeto,
            String emailUsuario,
            boolean administrador,
            String acao
    ) {
        if (!podeGerenciar(objeto, emailUsuario, administrador)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para " + acao + " este anúncio."
            );
        }
    }

    // Anúncios devolvidos ou encerrados não podem mais ser alterados.
    private void verificarAberto(Objeto objeto) {

        if (objeto.getStatus() != StatusObjeto.PENDENTE) {
            throw new RegraNegocioException(
                    "Anúncios devolvidos ou encerrados não podem mais ser alterados."
            );
        }
    }

    // Valida o local de entrega e remove dados que não se aplicam.
    // - PERDIDO: não tem local de entrega.
    // - ENCONTRADO: precisa de um local; se for OUTRO, precisa descrevê-lo.
    private void ajustarLocalEntrega(Objeto objeto) {

        if (objeto.getTipo() == TipoObjeto.PERDIDO) {
            objeto.setLocalEntrega(null);
            objeto.setOutroLocal(null);
            return;
        }

        if (objeto.getLocalEntrega() == null) {
            throw new RegraNegocioException(
                    "Informe onde o objeto foi deixado."
            );
        }

        if (objeto.getLocalEntrega() == LocalEntrega.OUTRO) {

            if (objeto.getOutroLocal() == null
                    || objeto.getOutroLocal().isBlank()) {
                throw new RegraNegocioException("Informe qual é o outro local.");
            }

        } else {
            // O campo "outro local" só faz sentido quando o local é OUTRO.
            objeto.setOutroLocal(null);
        }
    }

    // Remove espaços das pontas, mantendo null.
    private String aparar(String texto) {
        return texto == null ? null : texto.trim();
    }

    // Converte a entidade em uma resposta para a API.
    private ObjetoRespostaDTO converterParaDTO(Objeto objeto) {

        List<String> fotos = objeto.getFotos().stream()
                .map(nome -> "/fotos/" + nome)
                .toList();

        return new ObjetoRespostaDTO(
                objeto.getId(),
                objeto.getNome(),
                objeto.getDescricao(),
                objeto.getCor(),
                objeto.getCategoria(),
                objeto.getTipo(),
                objeto.getStatus(),
                objeto.getDataOcorrencia(),
                objeto.getDataPublicacao(),
                objeto.getLocalEntrega(),
                objeto.getOutroLocal(),
                fotos,
                objeto.getUsuario().getId(),
                objeto.getUsuario().getNome()
        );
    }
}
