package clube_tamoios.mapper;

import clube_tamoios.dto.response.ChamadaResponse;
import clube_tamoios.dto.response.ChamadaResumoResponse;
import clube_tamoios.entity.Chamada;
import clube_tamoios.entity.Evento;
import clube_tamoios.repository.ChamadaResumo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChamadaMapperTest {

    @Test
    @DisplayName("Deve converter Chamada (Entity) para ChamadaResponse (DTO)")
    void deveConverterEntityParaDto() {
        Evento evento = new Evento();
        evento.setIdEvento(10);
        evento.setNome("Reunião Regular");

        Chamada chamada = new Chamada();
        chamada.setIdChamada(1);
        chamada.setEvento(evento);
        chamada.setTitulo("Chamada Matinal");
        chamada.setDataChamada(LocalDate.of(2026, 5, 20));

        ChamadaResponse dto = ChamadaMapper.toResponse(chamada);

        assertEquals(1, dto.getIdChamada());
        assertEquals(10, dto.getIdEvento());
        assertEquals("Reunião Regular", dto.getNomeEvento());
        assertEquals("Chamada Matinal", dto.getTitulo());
        assertEquals(LocalDate.of(2026, 5, 20), dto.getDataChamada());
    }

    @Test
    @DisplayName("Deve converter lista de Chamadas para lista de DTOs")
    void deveConverterListaEntityParaListaDto() {
        Evento evento = new Evento();
        evento.setIdEvento(1);

        Chamada chamada = new Chamada();
        chamada.setIdChamada(5);
        chamada.setEvento(evento);

        List<ChamadaResponse> listaDto = ChamadaMapper.toResponse(List.of(chamada));

        assertEquals(1, listaDto.size());
        assertEquals(5, listaDto.get(0).getIdChamada());
    }

    @Test
    @DisplayName("Deve converter o resumo do histórico, com zero na chamada sem presenças")
    void deveConverterResumoDoHistorico() {
        ChamadaResumoResponse comPresencas =
                ChamadaMapper.toResumoResponse(resumo(7, LocalDate.of(2026, 12, 6), 45L, 50L));
        ChamadaResumoResponse semPresencas =
                ChamadaMapper.toResumoResponse(resumo(8, LocalDate.of(2026, 12, 13), null, 0L));

        assertEquals(7, comPresencas.getIdChamada());
        assertEquals(LocalDate.of(2026, 12, 6), comPresencas.getDataChamada());
        assertEquals("Chamada - 2026-12-06", comPresencas.getTitulo());
        assertEquals(45, comPresencas.getPresentes());
        assertEquals(50, comPresencas.getTotal());
        assertEquals(0, semPresencas.getPresentes());
        assertEquals(0, semPresencas.getTotal());
    }

    private static ChamadaResumo resumo(Integer id, LocalDate data, Long presentes, Long total) {
        return new ChamadaResumo() {
            public Integer getIdChamada() { return id; }
            public LocalDate getDataChamada() { return data; }
            public String getTitulo() { return "Chamada - " + data; }
            public Long getPresentes() { return presentes; }
            public Long getTotal() { return total; }
        };
    }
}