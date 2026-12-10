package clube_tamoios.consumer;

import clube_tamoios.config.RabbitBeanConfiguration;
import clube_tamoios.dto.DocumentoAtualizadoMessage;
import clube_tamoios.service.NotificacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

@Component
public class AvisoListener {

    private static final Logger log = LoggerFactory.getLogger(AvisoListener.class);
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final String RODAPE = """

            Confira o documento na ficha do desbravador, no Arandu Digital.

            --
            Arandu Digital · Clube de Desbravadores Tamoios
            Você recebe este e-mail porque tem acesso ao Arandu Digital.
            """;

    private final NotificacaoService notificacaoService;

    public AvisoListener(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @RabbitListener(queues = RabbitBeanConfiguration.QUEUE_RESPONSAVEIS, messageConverter = "jsonMessageConverter")
    public void listenDocumentoResponsaveis(DocumentoAtualizadoMessage evento) {
        log.info("[CONSUMER] Aviso para responsáveis");
    }

    @RabbitListener(queues = RabbitBeanConfiguration.QUEUE_DIRETORIA, messageConverter = "jsonMessageConverter")
    public void listenDocumentoDiretoria(DocumentoAtualizadoMessage evento) {

        // Expressão regular para identificar e-mails
        Pattern pattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        Matcher matcher = pattern.matcher(evento.listaDiretoria());

        List<String> emails = new ArrayList<>();

        // Encontra todas as ocorrências na String
        while (matcher.find()) {
            emails.add(matcher.group());
        }
        try {
            notificacaoService.enviarParaDestinatarios(emails, assunto(evento), corpo(evento));
        } catch (Exception e) {
            log.warn("Falha ao enviar aviso para diretoria: {}", e.getMessage());
        }

    }

    static String assunto(DocumentoAtualizadoMessage evento) {
        return "Documento atualizado: " + nomeDoTipo(evento.tipoDocumento()) + " de " + nome(evento);
    }

    // Texto para quem lê o e-mail: o nome do documento como aparece na tela
    // e a data no formato brasileiro, sem o tipo interno nem o horário ISO.
    static String corpo(DocumentoAtualizadoMessage evento) {
        StringBuilder corpo = new StringBuilder("Olá!\n\n")
                .append("Um documento de ").append(nome(evento)).append(" foi atualizado no Arandu Digital.\n\n")
                .append("Nome: ").append(nome(evento)).append('\n')
                .append("Documento: ").append(nomeDoTipo(evento.tipoDocumento())).append('\n');
        if (evento.nomeArquivo() != null && !evento.nomeArquivo().isBlank()) {
            corpo.append("Arquivo: ").append(evento.nomeArquivo()).append('\n');
        }
        if (evento.dataAlteracao() != null) {
            corpo.append("Data: ").append(DATA_HORA.format(evento.dataAlteracao())).append('\n');
        }
        return corpo.append(RODAPE).toString();
    }

    private static String nome(DocumentoAtualizadoMessage evento) {
        return evento.nomePessoa() != null && !evento.nomePessoa().isBlank() ? evento.nomePessoa() : "um desbravador";
    }

    // Mesmos nomes da tela (utils/desbravadorForm.jsx no frontend).
    static String nomeDoTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) return "Documento";
        return switch (tipo) {
            case "certidaoNascimento" -> "Certidão de Nascimento";
            case "cartaoSus" -> "Cartão SUS";
            case "carteiraVacinacao" -> "Carteira de Vacinação";
            case "carteiraConvenio" -> "Carteira do Convênio";
            case "comprovanteEndereco" -> "Comprovante de Endereço";
            case "autorizacaoClube" -> "Autorização do Clube";
            case "fichaMedica" -> "Ficha Médica";
            case "foto" -> "Foto";
            case "termoConsentimento" -> "Termo de consentimento assinado";
            default -> tipo;
        };
    }
}