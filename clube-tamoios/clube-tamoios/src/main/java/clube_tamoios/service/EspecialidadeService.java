package clube_tamoios.service;

import clube_tamoios.config.CacheConfig;
import clube_tamoios.dto.request.EspecialidadeRequest;
import clube_tamoios.dto.response.EspecialidadeResponse;
import clube_tamoios.dto.response.PaginaResponse;
import clube_tamoios.entity.Especialidade;
import clube_tamoios.exception.EntidadeNaoEncontradaException;
import clube_tamoios.exception.RegraDeNegocioException;
import clube_tamoios.mapper.EspecialidadeMapper;
import clube_tamoios.repository.EspecialidadeRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class EspecialidadeService {

    private static final String TIPO_INSIGNIA = "insignia";
    private static final Set<String> FORMATOS_INSIGNIA = Set.of("image/png", "image/jpeg", "image/webp");

    private final EspecialidadeRepository repository;
    private final DocumentoService documentoService;

    public EspecialidadeService(EspecialidadeRepository repository, DocumentoService documentoService) {
        this.repository = repository;
        this.documentoService = documentoService;
    }

    @Cacheable(cacheNames = CacheConfig.ESPECIALIDADES, key = "'lista'")
    public List<EspecialidadeResponse> listar() {
        return EspecialidadeMapper.toResponse(repository.findAll());
    }

    @Cacheable(cacheNames = CacheConfig.ESPECIALIDADES, condition = "#busca == null || #busca.isBlank()")
    public PaginaResponse<EspecialidadeResponse> listarPaginado(String busca, String categoria, Pageable pageable) {
        Specification<Especialidade> filtro = Specification.where(null);

        if (busca != null && !busca.isBlank()) {
            String termo = "%" + busca.trim().toLowerCase() + "%";
            filtro = filtro.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }
        if (categoria != null && !categoria.isBlank()) {
            filtro = filtro.and((root, query, cb) -> cb.equal(root.get("categoria"), categoria));
        }

        return PaginaResponse.de(repository.findAll(filtro, pageable).map(EspecialidadeMapper::toResponse));
    }

    @Cacheable(CacheConfig.ESPECIALIDADES)
    public EspecialidadeResponse buscarPorId(Integer id) {
        return EspecialidadeMapper.toResponse(buscar(id));
    }

    private Especialidade buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Especialidade não encontrada: " + id));
    }

    @CacheEvict(cacheNames = CacheConfig.ESPECIALIDADES, allEntries = true)
    public Especialidade cadastrar(EspecialidadeRequest request) {
        Especialidade especialidade = new Especialidade();
        aplicar(especialidade, request);
        return repository.save(especialidade);
    }

    @CacheEvict(cacheNames = {CacheConfig.ESPECIALIDADES, CacheConfig.ESPECIALIDADES_CONCLUIDAS}, allEntries = true)
    public Especialidade atualizar(Integer id, EspecialidadeRequest request) {
        Especialidade especialidade = buscar(id);
        aplicar(especialidade, request);
        return repository.save(especialidade);
    }

    @CacheEvict(cacheNames = CacheConfig.ESPECIALIDADES, allEntries = true)
    public EspecialidadeResponse enviarInsignia(Integer id, ArquivoUpload arquivo) {
        Especialidade especialidade = buscar(id);
        if (arquivo.mimeType() == null || !FORMATOS_INSIGNIA.contains(arquivo.mimeType())) {
            throw new RegraDeNegocioException("A insígnia precisa ser uma imagem PNG, JPEG ou WebP.");
        }

        Integer anterior = especialidade.getIdInsignia();
        especialidade.setIdInsignia(documentoService.salvar(arquivo, null, TIPO_INSIGNIA).getId());
        EspecialidadeResponse resposta = EspecialidadeMapper.toResponse(repository.save(especialidade));
        apagarInsignia(anterior);
        return resposta;
    }

    private void apagarInsignia(Integer idInsignia) {
        if (idInsignia != null) {
            documentoService.deletarPorId(idInsignia);
        }
    }

    // Apagar a especialidade limpa os vínculos com as classes junto: a FK da
    // tabela Disciplina é ON DELETE CASCADE.
    @CacheEvict(cacheNames = {CacheConfig.ESPECIALIDADES, CacheConfig.ESPECIALIDADES_CONCLUIDAS}, allEntries = true)
    public void deletar(Integer id) {
        Especialidade especialidade = buscar(id);
        repository.delete(especialidade);
        apagarInsignia(especialidade.getIdInsignia());
    }

    private void aplicar(Especialidade especialidade, EspecialidadeRequest request) {
        especialidade.setNome(request.getNome().trim());
        especialidade.setCategoria(request.getCategoria());
        especialidade.setDescricao(request.getDescricao());
    }
}
