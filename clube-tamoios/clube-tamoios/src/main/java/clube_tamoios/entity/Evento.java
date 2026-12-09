package clube_tamoios.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "evento")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEvento")
    private Integer idEvento;

    @Column(name = "nome", length = 100)
    private String nome;

    @Column(name = "tipo", length = 50)
    private String tipo;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "serie", length = 36)
    private String serie;

    @Column(name = "repeticao", length = 20)
    private String repeticao;

    @Column(name = "repetir_ate")
    private LocalDate repetirAte;

    // Aviso por e-mail de evento novo ainda não enviado (ver AvisoEventoService).
    // Nulo nos eventos anteriores a esse recurso e nos criados por edição ou extensão de série.
    @Column(name = "aviso_novo_pendente")
    private Boolean avisoNovoPendente;

    // Quando saiu o lembrete da véspera. Volta a nulo se a data do evento mudar.
    @Column(name = "lembrete_enviado_em")
    private LocalDateTime lembreteEnviadoEm;

    // Getters e Setters
    public Integer getIdEvento() { return idEvento; }
    public void setIdEvento(Integer idEvento) { this.idEvento = idEvento; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public String getRepeticao() { return repeticao; }
    public void setRepeticao(String repeticao) { this.repeticao = repeticao; }
    public LocalDate getRepetirAte() { return repetirAte; }
    public void setRepetirAte(LocalDate repetirAte) { this.repetirAte = repetirAte; }
    public Boolean getAvisoNovoPendente() { return avisoNovoPendente; }
    public void setAvisoNovoPendente(Boolean avisoNovoPendente) { this.avisoNovoPendente = avisoNovoPendente; }
    public LocalDateTime getLembreteEnviadoEm() { return lembreteEnviadoEm; }
    public void setLembreteEnviadoEm(LocalDateTime lembreteEnviadoEm) { this.lembreteEnviadoEm = lembreteEnviadoEm; }
}