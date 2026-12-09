package clube_tamoios.mapper;

import clube_tamoios.dto.response.ChamadaResponse;
import clube_tamoios.dto.response.ChamadaResumoResponse;
import clube_tamoios.entity.Chamada;
import clube_tamoios.repository.ChamadaResumo;
import java.util.List;

public class ChamadaMapper {
    public static ChamadaResponse toResponse(Chamada entity) {
        ChamadaResponse dto = new ChamadaResponse();
        dto.setIdChamada(entity.getIdChamada());
        dto.setIdEvento(entity.getEvento().getIdEvento());
        dto.setNomeEvento(entity.getEvento().getNome());
        dto.setDataChamada(entity.getDataChamada());
        dto.setTitulo(entity.getTitulo());
        return dto;
    }

    public static List<ChamadaResponse> toResponse(List<Chamada> entities) {
        return entities.stream().map(ChamadaMapper::toResponse).toList();
    }

    public static ChamadaResumoResponse toResumoResponse(ChamadaResumo resumo) {
        ChamadaResumoResponse dto = new ChamadaResumoResponse();
        dto.setIdChamada(resumo.getIdChamada());
        dto.setDataChamada(resumo.getDataChamada());
        dto.setTitulo(resumo.getTitulo());
        dto.setPresentes(paraInt(resumo.getPresentes()));
        dto.setTotal(paraInt(resumo.getTotal()));
        return dto;
    }

    public static List<ChamadaResumoResponse> toResumoResponse(List<ChamadaResumo> resumos) {
        return resumos.stream().map(ChamadaMapper::toResumoResponse).toList();
    }

    // SUM de uma chamada sem presença nenhuma pode vir nulo do banco.
    private static Integer paraInt(Long valor) {
        return valor == null ? 0 : valor.intValue();
    }
}