package achadosperdidos.demo.repository;

import achadosperdidos.demo.entity.Objeto;
import achadosperdidos.demo.enums.StatusObjeto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Repositório responsável pelas operações com objetos no banco.
public interface ObjetoRepository extends JpaRepository<Objeto, Long> {

    // Lista os anúncios de um status, do mais recente para o mais antigo.
    List<Objeto> findByStatusOrderByDataPublicacaoDesc(StatusObjeto status);

    // Lista todos os anúncios de um usuário, em qualquer status.
    List<Objeto> findByUsuarioEmailOrderByDataPublicacaoDesc(String email);

    // Pesquisa anúncios de um status pelo nome, cor ou categoria.
    @Query("""
            SELECT o FROM Objeto o
            WHERE o.status = :status
            AND (
                LOWER(o.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
                OR LOWER(o.cor) LIKE LOWER(CONCAT('%', :termo, '%'))
                OR LOWER(o.categoria) LIKE LOWER(CONCAT('%', :termo, '%'))
            )
            ORDER BY o.dataPublicacao DESC
            """)
    List<Objeto> pesquisarPorStatus(
            @Param("termo") String termo,
            @Param("status") StatusObjeto status
    );
}
