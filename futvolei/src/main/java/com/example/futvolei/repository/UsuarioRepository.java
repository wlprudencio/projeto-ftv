package com.example.futvolei.repository;

import com.example.futvolei.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository para usuários do sistema
 * Responsável por operações no banco de dados para a entidade Usuario
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * ✅ CORRIGIDO: Método anterior era static - não pode ser em interface!
     * Busca usuário por email
     *
     * @param email Email do usuário
     * @return Optional<Usuario> contendo o usuário se encontrado
     */
    @Transactional(readOnly = true)
    Optional<Usuario> findByEmail(String email);

    /**
     * Verifica se email já existe no banco
     *
     * @param email Email a verificar
     * @return true se existe, false caso contrário
     */
    @Transactional(readOnly = true)
    boolean existsByEmail(String email);

    /**
     * Busca usuários por status
     * Exemplo: buscar todos os usuários ATIVOS
     *
     * @param status Status do usuário (ATIVO, INATIVO, SUSPENSO)
     * @return Lista de usuários com o status especificado
     */
    @Transactional(readOnly = true)
    List<Usuario> findByStatus(String status);

    /**
     * Busca usuários por role/papel
     * Exemplo: buscar todos os PROFESSORES
     *
     * @param role Role do usuário (USER, ADMIN, PROFESSOR)
     * @return Lista de usuários com o role especificado
     */
    @Transactional(readOnly = true)
    List<Usuario> findByRole(Usuario.Role role);

    /**
     * Query customizada: Busca usuário por email com transação somente leitura
     * Mais eficiente que findByEmail em cenários específicos
     *
     * @param email Email do usuário
     * @return Optional<Usuario>
     */
    @Query("SELECT u FROM Usuario u WHERE u.email = :email")
    @Transactional(readOnly = true)
    Optional<Usuario> buscarPorEmail(@Param("email") String email);

    /**
     * Conta usuários ativos no sistema
     * Útil para dashboard/relatórios
     *
     * @return Quantidade de usuários ativos
     */
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.status = 'ATIVO'")
    long countAtivos();
}