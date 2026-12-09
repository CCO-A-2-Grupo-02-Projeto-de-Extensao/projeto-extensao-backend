package clube_tamoios.dto.response;

import java.time.LocalDate;

/** Item do histórico de chamadas: data e quantos estavam presentes. */
public class ChamadaResumoResponse {
    private Integer idChamada;
    private LocalDate dataChamada;
    private String titulo;
    private Integer presentes;
    private Integer total;

    public Integer getIdChamada() { return idChamada; }
    public void setIdChamada(Integer idChamada) { this.idChamada = idChamada; }
    public LocalDate getDataChamada() { return dataChamada; }
    public void setDataChamada(LocalDate dataChamada) { this.dataChamada = dataChamada; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getPresentes() { return presentes; }
    public void setPresentes(Integer presentes) { this.presentes = presentes; }
    public Integer getTotal() { return total; }
    public void setTotal(Integer total) { this.total = total; }
}
