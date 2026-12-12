package achadosperdidos.demo.service;

import achadosperdidos.demo.dto.AtualizacaoObjetoDTO;
import achadosperdidos.demo.dto.CadastroObjetoDTO;
import achadosperdidos.demo.dto.ObjetoRespostaDTO;
import achadosperdidos.demo.entity.Objeto;
import achadosperdidos.demo.entity.Usuario;
import achadosperdidos.demo.enums.LocalEntrega;
import achadosperdidos.demo.enums.RoleUsuario;
import achadosperdidos.demo.enums.StatusObjeto;
import achadosperdidos.demo.enums.TipoObjeto;
import achadosperdidos.demo.exception.RecursoNaoEncontradoException;
import achadosperdidos.demo.exception.RegraNegocioException;
import achadosperdidos.demo.repository.ObjetoRepository;
import achadosperdidos.demo.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testes das regras de negócio do ObjetoService (sem banco de dados).
@ExtendWith(MockitoExtension.class)
class ObjetoServiceTest {

    private static final String DONO = "dono@teste.com";
    private static final String OUTRO = "outro@teste.com";

    @Mock
    private ObjetoRepository objetoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private FotoService fotoService;

    @InjectMocks
    private ObjetoService objetoService;

    // ---------- Métodos auxiliares ----------

    private Usuario criarUsuario(String email) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Fulano");
        usuario.setEmail(email);
        usuario.setRole(RoleUsuario.USER);
        return usuario;
    }

    private Objeto criarObjeto(TipoObjeto tipo, StatusObjeto status) {
        Objeto objeto = new Objeto();
        objeto.setId(10L);
        objeto.setNome("Mochila");
        objeto.setDescricao("Mochila azul");
        objeto.setCor("Azul");
        objeto.setCategoria("Bolsas");
        objeto.setTipo(tipo);
        objeto.setStatus(status);
        objeto.setDataOcorrencia(LocalDateTime.now().minusDays(1));
        objeto.setUsuario(criarUsuario(DONO));
        objeto.setContato("(84) 99999-0000");

        if (tipo == TipoObjeto.ENCONTRADO) {
            objeto.setLocalEntrega(LocalEntrega.APOIO);
        }

        return objeto;
    }

    private AtualizacaoObjetoDTO atualizacaoSoComNome(String nome) {
        return new AtualizacaoObjetoDTO(
                nome, null, null, null, null, null, null, null, null
        );
    }

    // ---------- Cadastro ----------

    @Test
    void cadastrar_encontradoSemLocal_lancaErro() {
        when(usuarioRepository.findByEmail(DONO))
                .thenReturn(Optional.of(criarUsuario(DONO)));

        CadastroObjetoDTO dados = new CadastroObjetoDTO(
                "Chave", "Chave de casa", "Prata", "Chaves",
                TipoObjeto.ENCONTRADO, LocalDateTime.now().minusHours(1),
                null, null
        );

        assertThrows(RegraNegocioException.class,
                () -> objetoService.cadastrar(dados, DONO));

        verify(objetoRepository, never()).save(any());
    }

    @Test
    void cadastrar_encontradoComOutro_guardaOContatoInformado() {
        when(usuarioRepository.findByEmail(DONO))
                .thenReturn(Optional.of(criarUsuario(DONO)));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        CadastroObjetoDTO dados = new CadastroObjetoDTO(
                "Chave", "Chave de casa", "Prata", "Chaves",
                TipoObjeto.ENCONTRADO, LocalDateTime.now().minusHours(1),
                LocalEntrega.OUTRO, "  @maria  "
        );

        ObjetoRespostaDTO resposta = objetoService.cadastrar(dados, DONO);

        assertEquals(LocalEntrega.OUTRO, resposta.localEntrega());
        assertEquals("@maria", resposta.contato());
    }

    @Test
    void cadastrar_perdidoIgnoraLocalEComecaPendente() {
        when(usuarioRepository.findByEmail(DONO))
                .thenReturn(Optional.of(criarUsuario(DONO)));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        CadastroObjetoDTO dados = new CadastroObjetoDTO(
                "Carteira", "Carteira preta", "Preta", "Carteiras",
                TipoObjeto.PERDIDO, LocalDateTime.now().minusHours(2),
                LocalEntrega.APOIO, "(84) 99999-0000"
        );

        ObjetoRespostaDTO resposta = objetoService.cadastrar(dados, DONO);

        assertNull(resposta.localEntrega());
        assertEquals(StatusObjeto.PENDENTE, resposta.status());
        assertEquals("(84) 99999-0000", resposta.contato());
    }

    // ---------- Pesquisa ----------

    @Test
    void pesquisar_buscaSomenteAnunciosPendentes() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);

        when(objetoRepository.pesquisarPorStatus("mochila", StatusObjeto.PENDENTE))
                .thenReturn(List.of(objeto));

        List<ObjetoRespostaDTO> resultado = objetoService.pesquisar("  mochila ");

        assertEquals(1, resultado.size());
        assertEquals("Mochila", resultado.get(0).nome());
    }

    // ---------- Consulta por id ----------

    @Test
    void buscarPorId_devolvidoNaoApareceParaOutroUsuario() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.DEVOLVIDO);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(RecursoNaoEncontradoException.class,
                () -> objetoService.buscarPorId(10L, OUTRO, false));
    }

    @Test
    void buscarPorId_devolvidoApareceParaODono() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.DEVOLVIDO);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        ObjetoRespostaDTO resposta = objetoService.buscarPorId(10L, DONO, false);

        assertEquals(StatusObjeto.DEVOLVIDO, resposta.status());
    }

    // ---------- Atualização ----------

    @Test
    void atualizar_usuarioQueNaoEDonoNemAdmin_lancaAcessoNegado() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(AccessDeniedException.class,
                () -> objetoService.atualizar(
                        10L, atualizacaoSoComNome("Novo"), OUTRO, false));
    }

    @Test
    void atualizar_adminPodeEditarAnuncioDeOutroUsuario() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        ObjetoRespostaDTO resposta = objetoService.atualizar(
                10L, atualizacaoSoComNome("Mochila verde"), OUTRO, true);

        assertEquals("Mochila verde", resposta.nome());
    }

    @Test
    void atualizar_donoPodeMarcarComoDevolvido() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        AtualizacaoObjetoDTO dados = new AtualizacaoObjetoDTO(
                null, null, null, null, null, null,
                StatusObjeto.DEVOLVIDO, null, null
        );

        ObjetoRespostaDTO resposta = objetoService.atualizar(10L, dados, DONO, false);

        assertEquals(StatusObjeto.DEVOLVIDO, resposta.status());
    }

    @Test
    void atualizar_anuncioDevolvidoNaoPodeSerAlterado() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.DEVOLVIDO);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(RegraNegocioException.class,
                () -> objetoService.atualizar(
                        10L, atualizacaoSoComNome("Novo"), DONO, false));
    }

    @Test
    void atualizar_anuncioEncerradoNaoPodeSerAlterado() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.ENCERRADO);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(RegraNegocioException.class,
                () -> objetoService.atualizar(
                        10L, atualizacaoSoComNome("Novo"), DONO, false));
    }

    @Test
    void atualizar_mudarParaPerdidoLimpaLocalDeEntrega() {
        Objeto objeto = criarObjeto(TipoObjeto.ENCONTRADO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        AtualizacaoObjetoDTO dados = new AtualizacaoObjetoDTO(
                null, null, null, null, TipoObjeto.PERDIDO,
                null, null, null, null
        );

        ObjetoRespostaDTO resposta = objetoService.atualizar(10L, dados, DONO, false);

        assertEquals(TipoObjeto.PERDIDO, resposta.tipo());
        assertNull(resposta.localEntrega());
    }

    @Test
    void atualizar_mudarParaEncontradoSemLocal_lancaErro() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        AtualizacaoObjetoDTO dados = new AtualizacaoObjetoDTO(
                null, null, null, null, TipoObjeto.ENCONTRADO,
                null, null, null, null
        );

        assertThrows(RegraNegocioException.class,
                () -> objetoService.atualizar(10L, dados, DONO, false));

        verify(objetoRepository, never()).save(any());
    }

    @Test
    void atualizar_alteraOContatoSemMexerNoRestante() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));
        when(objetoRepository.save(any(Objeto.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        AtualizacaoObjetoDTO dados = new AtualizacaoObjetoDTO(
                null, null, null, null, null, null, null, null, " @novo "
        );

        ObjetoRespostaDTO resposta = objetoService.atualizar(10L, dados, DONO, false);

        assertEquals("@novo", resposta.contato());
        assertEquals("Mochila", resposta.nome());
    }

    // ---------- Exclusão ----------

    @Test
    void excluir_usuarioQueNaoEDonoNemAdmin_lancaAcessoNegado() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(AccessDeniedException.class,
                () -> objetoService.excluir(10L, OUTRO, false));

        verify(objetoRepository, never()).delete(any());
    }

    @Test
    void excluir_apagaOAnuncioEAsFotos() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        objeto.setFotos(new ArrayList<>(List.of("foto-1.jpg")));
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        objetoService.excluir(10L, DONO, false);

        verify(objetoRepository).delete(objeto);
        verify(fotoService).excluir("foto-1.jpg");
    }

    // ---------- Fotos ----------

    @Test
    void adicionarFoto_acimaDoLimite_lancaErro() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        objeto.setFotos(new ArrayList<>(List.of("1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg")));
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(RegraNegocioException.class,
                () -> objetoService.adicionarFoto(10L, null, DONO, false));

        verify(fotoService, never()).salvar(any());
    }

    @Test
    void removerFoto_fotoQueNaoPertenceAoAnuncio_lancaNaoEncontrado() {
        Objeto objeto = criarObjeto(TipoObjeto.PERDIDO, StatusObjeto.PENDENTE);
        when(objetoRepository.findById(10L)).thenReturn(Optional.of(objeto));

        assertThrows(RecursoNaoEncontradoException.class,
                () -> objetoService.removerFoto(10L, "inexistente.jpg", DONO, false));

        verify(fotoService, never()).excluir(any());
    }
}
