package clube_tamoios.service;

import clube_tamoios.config.CacheConfig;
import clube_tamoios.dto.response.DocumentoResponse;
import clube_tamoios.entity.Documento;
import clube_tamoios.mapper.DocumentoMapper;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;

public interface DocumentoService {

    @CacheEvict(cacheNames = CacheConfig.DOCUMENTOS, key = "#idPessoa", condition = "#idPessoa != null")
    Documento salvar(ArquivoUpload arquivo, Integer idPessoa, String tipo);

    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCUMENTOS, allEntries = true),
            @CacheEvict(cacheNames = CacheConfig.IMAGENS, key = "#id")
    })
    Documento substituir(Integer id, ArquivoUpload novoArquivo);

    List<Documento> listarPorPessoa(Integer idPessoa);

    @Cacheable(CacheConfig.DOCUMENTOS)
    default List<DocumentoResponse> listarMetadadosPorPessoa(Integer idPessoa) {
        return DocumentoMapper.toResponse(listarPorPessoa(idPessoa));
    }

    Documento buscarPorId(Integer id);

    byte[] obterDados(Integer id);

    @Cacheable(cacheNames = CacheConfig.IMAGENS, unless = "!{'foto', 'insignia'}.contains(#result.tipo())")
    default ArquivoDocumento obterArquivo(Integer id) {
        Documento doc = buscarPorId(id);
        return new ArquivoDocumento(doc.getTipo(), doc.getNomeOriginal(), doc.getMimeType(), obterDados(id));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = CacheConfig.DOCUMENTOS, allEntries = true),
            @CacheEvict(cacheNames = CacheConfig.IMAGENS, key = "#id")
    })
    void deletarPorId(Integer id);

    /** Grava o enquadramento da imagem (object-position + zoom). */
    @CacheEvict(cacheNames = CacheConfig.DOCUMENTOS, allEntries = true)
    Documento atualizarEnquadramento(Integer id, Double posX, Double posY, Double zoom);

    List<Documento> listarPorTipo(String tipoDocumento);
}
