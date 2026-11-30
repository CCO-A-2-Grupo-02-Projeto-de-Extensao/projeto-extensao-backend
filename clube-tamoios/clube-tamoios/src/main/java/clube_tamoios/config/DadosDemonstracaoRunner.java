package clube_tamoios.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

/**
 * Carrega o demo.sql (pessoas, usuários e eventos fictícios) quando
 * app.demo.enabled=true. Desligado por padrão: a instalação do clube nasce
 * só com os catálogos do data.sql e o admin criado pelo AdminInicialRunner.
 *
 * Roda antes do AdminInicialRunner: com o demo ligado já existem usuários,
 * e o admin inicial não é criado.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DadosDemonstracaoRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosDemonstracaoRunner.class);

    private final DataSource dataSource;

    public DadosDemonstracaoRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("demo.sql"));
        populator.setSqlScriptEncoding(StandardCharsets.UTF_8.name());
        populator.execute(dataSource);
        log.warn("Dados de DEMONSTRAÇÃO carregados (app.demo.enabled=true). Não use em produção: os usuários fictícios têm senha conhecida.");
    }
}
