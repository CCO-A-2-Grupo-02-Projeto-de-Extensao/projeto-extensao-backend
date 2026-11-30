package clube_tamoios.config;

import clube_tamoios.entity.Cargo;
import clube_tamoios.entity.Pessoa;
import clube_tamoios.entity.Usuario;
import clube_tamoios.repository.CargoRepository;
import clube_tamoios.repository.PessoaRepository;
import clube_tamoios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria o primeiro usuário (Diretor) quando o banco ainda não tem nenhum.
 *
 * Os dados vêm de app.admin.* (variáveis APP_ADMIN_NOME, APP_ADMIN_EMAIL e
 * APP_ADMIN_SENHA). Na instalação local quem preenche é o painel (Instalar Arandu.bat), que
 * pergunta ao usuário e apaga a senha do .env depois que o sistema sobe.
 *
 * Só cria com o banco vazio de usuários. Com app.admin.redefinir=true faz
 * outra coisa: troca a senha (e reativa) do usuário de app.admin.email. É a
 * saída do clube se o único admin esquecer a senha; quem roda isso já tem
 * acesso ao PC e ao .env, ou seja, ao banco inteiro.
 */
@Component
@Order(2)
public class AdminInicialRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicialRunner.class);

    /** Id do cargo Diretor no data.sql. */
    private static final int CARGO_DIRETOR = 1;

    private final UsuarioRepository usuarioRepository;
    private final PessoaRepository pessoaRepository;
    private final CargoRepository cargoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.nome:Administrador}")
    private String nome;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.senha:}")
    private String senha;

    @Value("${app.admin.redefinir:false}")
    private boolean redefinir;

    public AdminInicialRunner(UsuarioRepository usuarioRepository, PessoaRepository pessoaRepository,
                              CargoRepository cargoRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.pessoaRepository = pessoaRepository;
        this.cargoRepository = cargoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (redefinir) {
            redefinirSenha();
            return;
        }

        if (usuarioRepository.count() > 0) {
            return;
        }

        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            log.warn("Nenhum usuário cadastrado e APP_ADMIN_EMAIL/APP_ADMIN_SENHA não informados: "
                    + "ninguém consegue entrar no sistema até que um admin seja criado.");
            return;
        }

        Cargo diretor = cargoRepository.findById(CARGO_DIRETOR)
                .orElseThrow(() -> new IllegalStateException("Cargo Diretor (id 1) não encontrado; o data.sql rodou?"));

        Pessoa pessoa = new Pessoa();
        pessoa.setNome(nome == null || nome.isBlank() ? "Administrador" : nome.trim());
        pessoa.setCargo(diretor);
        pessoa.setDesbravador(false);
        pessoa.setAtivo(true);
        pessoa = pessoaRepository.save(pessoa);

        Usuario usuario = new Usuario();
        usuario.setPessoa(pessoa);
        usuario.setCargo(diretor);
        usuario.setEmail(email.trim().toLowerCase());
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        log.info("Usuário administrador inicial criado: {}", usuario.getEmail());
    }

    private void redefinirSenha() {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            log.warn("APP_ADMIN_REDEFINIR=true sem APP_ADMIN_EMAIL/APP_ADMIN_SENHA: nada foi alterado.");
            return;
        }

        usuarioRepository.findByEmail(email.trim().toLowerCase()).ifPresentOrElse(usuario -> {
            usuario.setSenha(passwordEncoder.encode(senha));
            usuario.setAtivo(true);
            usuarioRepository.save(usuario);
            log.warn("Senha redefinida pelo instalador para o usuário {}.", usuario.getEmail());
        }, () -> log.warn("APP_ADMIN_REDEFINIR: usuário {} não encontrado; nada foi alterado.", email));
    }
}
