package clube_tamoios.service;

import clube_tamoios.config.CacheConfig;
import clube_tamoios.dto.request.PessoaCadastroRequest;
import clube_tamoios.dto.response.PaginaResponse;
import clube_tamoios.dto.response.PessoaResponse;
import clube_tamoios.dto.response.PessoasResumoResponse;
import clube_tamoios.entity.Cargo;
import clube_tamoios.entity.Classe;
import clube_tamoios.entity.Genero;
import clube_tamoios.entity.Pessoa;
import clube_tamoios.entity.Unidade;
import clube_tamoios.exception.EntidadeNaoEncontradaException;
import clube_tamoios.exception.RegraDeNegocioException;
import clube_tamoios.mapper.PessoaMapper;
import clube_tamoios.repository.CargoRepository;
import clube_tamoios.repository.ClasseRepository;
import clube_tamoios.repository.GeneroRepository;
import clube_tamoios.repository.PessoaRepository;
import clube_tamoios.repository.UnidadeRepository;
import clube_tamoios.repository.UsuarioRepository;
import jakarta.persistence.criteria.JoinType;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PessoaService {

    private static final Map<Integer, String> CLASSE_POR_IDADE = Map.of(
            10, "amigo",
            11, "companheiro",
            12, "pesquisador",
            13, "pioneiro",
            14, "excursionista",
            15, "guia");

    private static final String CARGO_ALUNO = "desbravador";

    public static final String VERSAO_TERMO_CONSENTIMENTO = "2026.1";
    private static final ZoneId FUSO_CLUBE = ZoneId.of("America/Sao_Paulo");

    private final PessoaRepository pessoaRepository;
    private final ClasseRepository classeRepository;
    private final GeneroRepository generoRepository;
    private final UnidadeRepository unidadeRepository;
    private final CargoRepository cargoRepository;
    private final UsuarioRepository usuarioRepository;

    public PessoaService(PessoaRepository pessoaRepository,
            ClasseRepository classeRepository,
            GeneroRepository generoRepository,
            UnidadeRepository unidadeRepository,
            CargoRepository cargoRepository,
            UsuarioRepository usuarioRepository) {
        this.pessoaRepository = pessoaRepository;
        this.classeRepository = classeRepository;
        this.generoRepository = generoRepository;
        this.unidadeRepository = unidadeRepository;
        this.cargoRepository = cargoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private void aplicarCampos(Pessoa pessoa, PessoaCadastroRequest request) {
        validarCpfUnico(request.getCpf(), pessoa.getIdPessoa());
        pessoa.setNome(request.getNome());
        pessoa.setCpf(request.getCpf());
        pessoa.setRg(request.getRg());
        pessoa.setDataNascimento(request.getDataNascimento());
        pessoa.setTelefone(request.getTelefone());
        pessoa.setDesbravador(request.getIsDesbravador());
        pessoa.setEscola(request.getEscola());
        pessoa.setSerieEscolar(request.getSerieEscolar());
        pessoa.setNomeResponsavel1(request.getNomeResponsavel1());
        pessoa.setTelefoneResponsavel1(request.getTelefoneResponsavel1());
        pessoa.setRgResponsavel1(request.getRgResponsavel1());
        pessoa.setCpfResponsavel1(request.getCpfResponsavel1());
        pessoa.setNomeResponsavel2(request.getNomeResponsavel2());
        pessoa.setTelefoneResponsavel2(request.getTelefoneResponsavel2());
        pessoa.setRgResponsavel2(request.getRgResponsavel2());
        pessoa.setCpfResponsavel2(request.getCpfResponsavel2());

        if (request.getIdClasse() != null) {
            Classe classe = classeRepository.findById(request.getIdClasse())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Classe não encontrada: " + request.getIdClasse()));
            pessoa.setClasse(classe);
        } else {
            pessoa.setClasse(null);
        }

        if (request.getIdGenero() != null) {
            Genero genero = generoRepository.findById(request.getIdGenero())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Gênero não encontrado: " + request.getIdGenero()));
            pessoa.setGenero(genero);
        } else {
            pessoa.setGenero(null);
        }

        if (request.getIdUnidade() != null) {
            Unidade unidade = unidadeRepository.findById(request.getIdUnidade())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Unidade não encontrada: " + request.getIdUnidade()));
            validarEntradaNaUnidade(pessoa, unidade);
            pessoa.setUnidade(unidade);
        } else {
            pessoa.setUnidade(null);
        }

        if (request.getIdCargo() != null) {
            Cargo cargo = cargoRepository.findById(request.getIdCargo())
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Cargo não encontrado: " + request.getIdCargo()));
            pessoa.setCargo(cargo);
        } else {
            pessoa.setCargo(null);
        }
    }

    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public Pessoa cadastrar(PessoaCadastroRequest request) {
        Pessoa pessoa = new Pessoa();
        pessoa.setAtivo(true);
        aplicarCampos(pessoa, request);

        if (pessoa.getClasse() == null && !Boolean.FALSE.equals(request.getIsDesbravador())) {
            classeDaIdade(request.getDataNascimento()).ifPresent(classe -> {
                pessoa.setClasse(classe);
                if (pessoa.getCargo() == null) {
                    cargoAluno().ifPresent(pessoa::setCargo);
                }
            });
        }

        return pessoaRepository.save(pessoa);
    }

    private static String soDigitos(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    // Compara só os dígitos: "123.456.789-00" e "12345678900" são o mesmo CPF.
    // Inclui inativos de propósito: quem volta ao clube deve ser reativado,
    // não cadastrado de novo.
    private void validarCpfUnico(String cpf, Integer idPessoaAtual) {
        String digitos = soDigitos(cpf);
        if (digitos.isEmpty()) {
            return;
        }

        pessoaRepository.findAll().stream()
                .filter(outra -> !outra.getIdPessoa().equals(idPessoaAtual))
                .filter(outra -> digitos.equals(soDigitos(outra.getCpf())))
                .findFirst()
                .ifPresent(outra -> {
                    throw new RegraDeNegocioException("Já existe um cadastro com este CPF: "
                            + outra.getNome()
                            + (Boolean.TRUE.equals(outra.getAtivo()) ? "." : " (inativo — reative o cadastro em vez de criar outro)."));
                });
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor == null ? "" : valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toLowerCase();
    }

    private Optional<Classe> classeDaIdade(String dataNascimento) {
        Integer idade = RegrasUnidade.idadeEm(dataNascimento);
        if (idade == null) {
            return Optional.empty();
        }

        String nomeDaClasse = CLASSE_POR_IDADE.get(idade);
        if (nomeDaClasse == null) {
            return Optional.empty();
        }

        return classeRepository.findAll().stream()
                .filter(classe -> normalizar(classe.getNome()).equals(nomeDaClasse))
                .findFirst();
    }

    private Optional<Cargo> cargoAluno() {
        return cargoRepository.findAll().stream()
                .filter(cargo -> normalizar(cargo.getNome()).equals(CARGO_ALUNO))
                .findFirst();
    }

    private void validarEntradaNaUnidade(Pessoa pessoa, Unidade unidade) {
        if (pessoa.getUnidade() != null
                && pessoa.getUnidade().getIdUnidade().equals(unidade.getIdUnidade())) {
            return;
        }

        long ocupacao = pessoaRepository.findAll().stream()
                .filter(outra -> Boolean.TRUE.equals(outra.getAtivo()))
                .filter(RegrasUnidade::contaComoDesbravador)
                .filter(outra -> outra.getUnidade() != null
                        && outra.getUnidade().getIdUnidade().equals(unidade.getIdUnidade()))
                .filter(outra -> !outra.getIdPessoa().equals(pessoa.getIdPessoa()))
                .count();

        RegrasUnidade.validarEntrada(pessoa, unidade, ocupacao);
    }

    @Cacheable(cacheNames = CacheConfig.PESSOAS, key = "'lista'")
    public List<PessoaResponse> listar() {
        return PessoaMapper.toResponse(pessoaRepository.findAll());
    }

    @Cacheable(cacheNames = CacheConfig.PESSOAS, condition = "#busca == null || #busca.isBlank()")
    public PaginaResponse<PessoaResponse> listarPaginado(String busca, Boolean ativo, String categoria,
            Integer idClasse, boolean semClasse, Pageable pageable) {
        return PaginaResponse.de(pessoaRepository.findAll(
                filtro(busca, ativo, categoria, idClasse, semClasse), pageable)
                .map(PessoaMapper::toResponse));
    }

    @Cacheable(cacheNames = CacheConfig.PESSOAS, key = "'resumo'")
    public PessoasResumoResponse resumir() {
        long total = pessoaRepository.count();
        long ativos = pessoaRepository.count(filtro(null, true, null, null, false));
        return new PessoasResumoResponse(
                total,
                ativos,
                total - ativos,
                pessoaRepository.count(filtro(null, true, "administrativo", null, false)),
                pessoaRepository.count(filtro(null, true, "instrutor", null, false)),
                pessoaRepository.count(filtro(null, true, "aluno", null, false)));
    }

    private Specification<Pessoa> filtro(String busca, Boolean ativo, String categoria,
            Integer idClasse, boolean semClasse) {
        Specification<Pessoa> filtro = Specification.where(null);

        if (busca != null && !busca.isBlank()) {
            String termo = "%" + busca.trim().toLowerCase() + "%";
            filtro = filtro.and((root, query, cb) -> cb.like(cb.lower(root.get("nome")), termo));
        }
        if (ativo != null) {
            filtro = filtro.and((root, query, cb) -> cb.equal(root.get("ativo"), ativo));
        }
        if (semClasse) {
            filtro = filtro.and((root, query, cb) -> cb.isNull(root.get("classe")));
        } else if (idClasse != null) {
            filtro = filtro.and((root, query, cb) ->
                    cb.equal(root.get("classe").get("idClasse"), idClasse));
        }
        if (categoria != null && !categoria.isBlank()) {
            filtro = filtro.and(daCategoria(categoria));
        }

        return filtro;
    }

    private Specification<Pessoa> daCategoria(String categoria) {
        List<Integer> idsCargo = cargoRepository.findAll().stream()
                .filter(cargo -> Cargo.categoriaDe(cargo).equals(categoria))
                .map(Cargo::getIdCargo)
                .toList();
        boolean incluiSemCargo = Cargo.categoriaDe(null).equals(categoria);

        return (root, query, cb) -> {
            var cargo = root.join("cargo", JoinType.LEFT);
            var doCargo = idsCargo.isEmpty() ? cb.disjunction() : cargo.get("idCargo").in(idsCargo);
            return incluiSemCargo ? cb.or(doCargo, cb.isNull(cargo)) : doCargo;
        };
    }

    @Cacheable(CacheConfig.PESSOAS)
    public PessoaResponse buscarPorId(Integer id) {
        return PessoaMapper.toResponse(buscar(id));
    }

    private Pessoa buscar(Integer id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Pessoa não encontrada: " + id));
    }

    @CacheEvict(cacheNames = {CacheConfig.PESSOAS, CacheConfig.DOCUMENTOS}, allEntries = true)
    public Pessoa atualizar(Integer id, PessoaCadastroRequest request) {
        Pessoa pessoa = buscar(id);
        aplicarCampos(pessoa, request);
        return pessoaRepository.save(pessoa);
    }

    // Desativar/reativar a Pessoa também alterna o Usuario vinculado (se
    // existir), já que perder o cadastro ativo deve derrubar o login também.
    // Vincular/desvincular sem passar pelo PessoaCadastroRequest inteiro: a tela
    // de classe só mexe nesse campo, e exigir o formulário completo faria a
    // remoção depender de dados que a tela não tem em mãos.
    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public Pessoa definirClasse(Integer idPessoa, Integer idClasse) {
        Pessoa pessoa = buscar(idPessoa);

        if (idClasse == null) {
            pessoa.setClasse(null);
        } else {
            pessoa.setClasse(classeRepository.findById(idClasse)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException(
                            "Classe não encontrada: " + idClasse)));
        }

        return pessoaRepository.save(pessoa);
    }

    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public Pessoa definirUnidade(Integer idPessoa, Integer idUnidade) {
        Pessoa pessoa = buscar(idPessoa);

        if (idUnidade == null) {
            pessoa.setUnidade(null);
        } else {
            Unidade unidade = unidadeRepository.findById(idUnidade)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException(
                            "Unidade não encontrada: " + idUnidade));
            validarEntradaNaUnidade(pessoa, unidade);
            pessoa.setUnidade(unidade);
        }

        return pessoaRepository.save(pessoa);
    }

    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public Pessoa registrarConsentimento(Integer id, String nomeResponsavel) {
        Pessoa pessoa = buscar(id);
        String nome = Stream.of(pessoa.getNomeResponsavel1(), pessoa.getNomeResponsavel2())
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(cadastrado -> cadastrado.equalsIgnoreCase(nomeResponsavel.trim()))
                .findFirst()
                .orElseThrow(() -> new RegraDeNegocioException(
                        "O consentimento precisa vir de um responsável cadastrado."));

        pessoa.setConsentimentoResponsavel(nome);
        pessoa.setConsentimentoEm(LocalDateTime.now(FUSO_CLUBE).truncatedTo(ChronoUnit.SECONDS));
        pessoa.setConsentimentoVersao(VERSAO_TERMO_CONSENTIMENTO);
        return pessoaRepository.save(pessoa);
    }

    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public Pessoa revogarConsentimento(Integer id) {
        Pessoa pessoa = buscar(id);
        pessoa.setConsentimentoResponsavel(null);
        pessoa.setConsentimentoEm(null);
        pessoa.setConsentimentoVersao(null);
        return pessoaRepository.save(pessoa);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public void desativar(Integer id) {
        Pessoa pessoa = buscar(id);
        pessoa.setAtivo(false);
        pessoaRepository.save(pessoa);

        usuarioRepository.findByPessoaIdPessoa(id).ifPresent(usuario -> {
            usuario.setAtivo(false);
            usuarioRepository.save(usuario);
        });
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.PESSOAS, allEntries = true)
    public void reativar(Integer id) {
        Pessoa pessoa = buscar(id);
        pessoa.setAtivo(true);
        pessoaRepository.save(pessoa);

        usuarioRepository.findByPessoaIdPessoa(id).ifPresent(usuario -> {
            usuario.setAtivo(true);
            usuarioRepository.save(usuario);
        });
    }
}
