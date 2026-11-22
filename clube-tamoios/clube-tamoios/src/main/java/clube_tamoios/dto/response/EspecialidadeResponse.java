package clube_tamoios.dto.response;


public class EspecialidadeResponse {

    private Integer id;
    private String nome;
    private String categoria;
    private String descricao;
    private String imagem;
    private Integer idInsignia;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }

    public Integer getIdInsignia() { return idInsignia; }
    public void setIdInsignia(Integer idInsignia) { this.idInsignia = idInsignia; }
}
