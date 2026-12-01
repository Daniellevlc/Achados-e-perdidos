package achadosperdidos.demo.service;

import achadosperdidos.demo.dto.UsuarioRespostaDTO;
import achadosperdidos.demo.entity.Usuario;
import achadosperdidos.demo.exception.RecursoNaoEncontradoException;
import achadosperdidos.demo.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Lista todos os usuários sem expor suas senhas.
    @Transactional(readOnly = true)
    public List<UsuarioRespostaDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::converterParaDTO)
                .toList();
    }

    // Busca um usuário pelo ID.
    @Transactional(readOnly = true)
    public UsuarioRespostaDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Usuário não encontrado.")
                );

        return converterParaDTO(usuario);
    }

    // Busca o usuário logado pelo e-mail.
    @Transactional(readOnly = true)
    public UsuarioRespostaDTO buscarPorEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Usuário não encontrado.")
                );

        return converterParaDTO(usuario);
    }

    // Converte o usuário para uma resposta segura.
    private UsuarioRespostaDTO converterParaDTO(Usuario usuario) {
        return new UsuarioRespostaDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRole()
        );
    }
}
