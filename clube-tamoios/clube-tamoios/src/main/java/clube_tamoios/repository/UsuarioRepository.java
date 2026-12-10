package clube_tamoios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import clube_tamoios.entity.Usuario;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findAllByAtivoTrue();

    boolean existsByEmail(String email);

    boolean existsByPessoaIdPessoa(Integer idPessoa);

    Optional<Usuario> findByPessoaIdPessoa(Integer idPessoa);
}
