package clube_tamoios.repository;

import clube_tamoios.entity.Chamada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ChamadaRepository extends JpaRepository<Chamada, Integer> {
    List<Chamada> findByEventoIdEvento(Integer idEvento);
    Optional<Chamada> findByDataChamada(LocalDate dataChamada);

    // Uma consulta só para o histórico inteiro, em vez de buscar as presenças
    // chamada por chamada. O left join mantém a chamada sem presença nenhuma
    // (aparece com 0 de 0). Com ano nulo, devolve todos os anos.
    @Query("""
            select c.idChamada as idChamada,
                   c.dataChamada as dataChamada,
                   c.titulo as titulo,
                   sum(case when p.presente = true then 1 else 0 end) as presentes,
                   count(p) as total
            from Chamada c left join Presenca p on p.chamada = c
            where :ano is null or year(c.dataChamada) = :ano
            group by c.idChamada, c.dataChamada, c.titulo
            order by c.dataChamada
            """)
    List<ChamadaResumo> resumirHistorico(@Param("ano") Integer ano);
}
