package clube_tamoios.repository;

import clube_tamoios.entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Integer> {
    List<Evento> findBySerie(String serie);
    List<Evento> findByRepeticaoIsNotNullAndRepetirAteIsNull();
    List<Evento> findByAvisoNovoPendenteTrue();
    List<Evento> findByDataInicioBetweenAndLembreteEnviadoEmIsNull(LocalDate de, LocalDate ate);
}