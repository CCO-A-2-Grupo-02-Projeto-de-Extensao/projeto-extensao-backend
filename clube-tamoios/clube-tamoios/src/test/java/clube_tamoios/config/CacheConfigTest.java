package clube_tamoios.config;

import clube_tamoios.dto.response.PaginaResponse;
import clube_tamoios.dto.response.PessoaResponse;
import clube_tamoios.entity.Documento;
import clube_tamoios.entity.Especialidade;
import clube_tamoios.entity.EspecialidadeConcluida;
import clube_tamoios.entity.Pessoa;
import clube_tamoios.mapper.DocumentoMapper;
import clube_tamoios.mapper.EspecialidadeConcluidaMapper;
import clube_tamoios.mapper.EspecialidadeMapper;
import clube_tamoios.mapper.PessoaMapper;
import clube_tamoios.repository.CargoRepository;
import clube_tamoios.repository.ClasseRepository;
import clube_tamoios.repository.DocumentoRepository;
import clube_tamoios.repository.EspecialidadeRepository;
import clube_tamoios.repository.GeneroRepository;
import clube_tamoios.repository.PessoaRepository;
import clube_tamoios.repository.UnidadeRepository;
import clube_tamoios.repository.UsuarioRepository;
import clube_tamoios.service.ArquivoUpload;
import clube_tamoios.service.DocumentoService;
import clube_tamoios.service.EspecialidadeService;
import clube_tamoios.service.PessoaService;
import clube_tamoios.service.implementations.DocumentoBancoServiceImpl;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig({CacheConfig.class, CacheConfigTest.CacheEmMemoria.class, PessoaService.class,
        EspecialidadeService.class, DocumentoBancoServiceImpl.class})
class CacheConfigTest {

    static class CacheEmMemoria {

        @Bean
        CacheManager cacheManager() {
            return spy(new ConcurrentMapCacheManager());
        }
    }

    @MockBean
    private PessoaRepository pessoaRepository;
    @MockBean
    private ClasseRepository classeRepository;
    @MockBean
    private GeneroRepository generoRepository;
    @MockBean
    private UnidadeRepository unidadeRepository;
    @MockBean
    private CargoRepository cargoRepository;
    @MockBean
    private UsuarioRepository usuarioRepository;
    @MockBean
    private EspecialidadeRepository especialidadeRepository;
    @MockBean
    private DocumentoRepository documentoRepository;

    @Autowired
    private PessoaService pessoaService;
    @Autowired
    private EspecialidadeService especialidadeService;
    @Autowired
    private DocumentoService documentoService;
    @Autowired
    private CacheManager cacheManager;

    private Pessoa pessoa;

    @BeforeEach
    void setUp() {
        cacheManager.getCacheNames().forEach(nome -> cacheManager.getCache(nome).clear());

        pessoa = new Pessoa();
        pessoa.setIdPessoa(1);
        pessoa.setNome("Ana");
        pessoa.setAtivo(true);
        when(pessoaRepository.findById(1)).thenReturn(Optional.of(pessoa));
        when(pessoaRepository.save(any())).thenReturn(pessoa);
    }

    private Documento documento(String tipo) {
        Documento documento = new Documento();
        documento.setId(7);
        documento.setPessoa(pessoa);
        documento.setTipo(tipo);
        documento.setNomeOriginal("arquivo.png");
        documento.setMimeType("image/png");
        documento.setDados(new byte[] {1, 2, 3});
        when(documentoRepository.findById(7)).thenReturn(Optional.of(documento));
        when(documentoRepository.save(any())).thenReturn(documento);
        return documento;
    }

    @Test
    void pessoa_deveVirDoCache_naSegundaLeitura() {
        pessoaService.buscarPorId(1);
        PessoaResponse segunda = pessoaService.buscarPorId(1);

        assertEquals("Ana", segunda.getNome());
        verify(pessoaRepository, times(1)).findById(1);
    }

    @Test
    void pessoa_deveSairDoCache_quandoDesativada() {
        pessoaService.buscarPorId(1);
        pessoaService.desativar(1);

        assertFalse(pessoaService.buscarPorId(1).getAtivo());
    }

    @Test
    void especialidade_deveSairDoCache_quandoDeletada() {
        Especialidade especialidade = new Especialidade();
        especialidade.setIdEspecialidade(3);
        when(especialidadeRepository.findAll()).thenReturn(List.of(especialidade));
        when(especialidadeRepository.findById(3)).thenReturn(Optional.of(especialidade));

        especialidadeService.listar();
        especialidadeService.listar();
        verify(especialidadeRepository, times(1)).findAll();

        especialidadeService.deletar(3);
        especialidadeService.listar();
        verify(especialidadeRepository, times(2)).findAll();
    }

    @Test
    void foto_deveVirDoCache_eSerRenovadaAoSubstituir() {
        documento("foto");

        documentoService.obterArquivo(7);
        documentoService.obterArquivo(7);
        verify(documentoRepository, times(2)).findById(7);

        documentoService.substituir(7, new ArquivoUpload(new byte[] {9}, "nova.png", "image/png"));
        assertArrayEquals(new byte[] {9}, documentoService.obterArquivo(7).conteudo());
    }

    @Test
    void insignia_deveVirDoCache() {
        documento("insignia");

        documentoService.obterArquivo(7);
        documentoService.obterArquivo(7);

        verify(documentoRepository, times(2)).findById(7);
    }

    @Test
    void documentoQueNaoEFoto_naoDeveIrParaOCache() {
        documento("rg");

        documentoService.obterArquivo(7);
        documentoService.obterArquivo(7);

        verify(documentoRepository, times(4)).findById(7);
    }

    @Test
    @DirtiesContext
    void leitura_deveFuncionar_quandoOCacheEstaForaDoAr() {
        Cache foraDoAr = spy(cacheManager.getCache(CacheConfig.PESSOAS));
        doThrow(new IllegalStateException("sem conexão")).when(foraDoAr).get(any());
        when(cacheManager.getCache(CacheConfig.PESSOAS)).thenReturn(foraDoAr);

        assertEquals("Ana", pessoaService.buscarPorId(1).getNome());
        verify(foraDoAr).get(any());
    }

    private Object idaEVoltaEmJson(Object valor) {
        var builder = RedisCacheManager.builder(mock(RedisConnectionFactory.class));
        new CacheConfig().valoresEmJson().customize(builder);
        var json = builder.cacheDefaults().getValueSerializationPair();
        return json.read(json.write(valor));
    }

    @Test
    void pagina_deveIrEVoltarEmJson() {
        PessoaResponse resposta = PessoaMapper.toResponse(pessoa);
        resposta.setConsentimentoEm(LocalDateTime.of(2026, 11, 22, 10, 30));

        var lida = (PaginaResponse<?>) idaEVoltaEmJson(new PaginaResponse<>(List.of(resposta), 0, 10, 1L, 1));

        PessoaResponse pessoaLida = (PessoaResponse) lida.conteudo().getFirst();
        assertEquals("Ana", pessoaLida.getNome());
        assertEquals(resposta.getConsentimentoEm(), pessoaLida.getConsentimentoEm());
    }

    @Test
    void listasDosMappers_devemIrEVoltarEmJson() {
        Especialidade especialidade = new Especialidade();
        EspecialidadeConcluida concluida = new EspecialidadeConcluida();
        concluida.setPessoa(pessoa);
        concluida.setEspecialidade(especialidade);

        Stream.of(PessoaMapper.toResponse(List.of(pessoa)),
                        EspecialidadeMapper.toResponse(List.of(especialidade)),
                        EspecialidadeConcluidaMapper.toResponse(List.of(concluida)),
                        DocumentoMapper.toResponse(List.of(documento("foto"))),
                        PessoaMapper.toResponse(List.of()))
                .forEach(lista -> assertThat(idaEVoltaEmJson(lista))
                        .usingRecursiveComparison().isEqualTo(lista));
    }
}
