package clube_tamoios.repository;

import java.time.LocalDate;

/**
 * Uma linha do histórico de chamadas: a chamada e a contagem das presenças
 * dela, já somadas pelo banco. Projeção do Spring Data, preenchida pelos
 * aliases da consulta em {@link ChamadaRepository#resumirHistorico}.
 */
public interface ChamadaResumo {
    Integer getIdChamada();
    LocalDate getDataChamada();
    String getTitulo();
    Long getPresentes();
    Long getTotal();
}
