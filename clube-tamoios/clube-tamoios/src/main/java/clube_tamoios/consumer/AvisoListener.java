package clube_tamoios.consumer;

import clube_tamoios.config.RabbitBeanConfiguration;
import clube_tamoios.dto.DocumentoAtualizadoMessage;
import clube_tamoios.service.NotificacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

@Component
public class AvisoListener {

    private static final Logger log = LoggerFactory.getLogger(AvisoListener.class);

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
            notificacaoService.enviarParaDestinatarios(
                    emails,
                    "Atualização Documento de " + evento.nomePessoa(),
                    evento.mensagem() +
                            "\n\nNome da Pessoa: " + evento.nomePessoa() +
                            "\n\nNome do Arquivo: " + evento.nomeArquivo() +
                            "\n\nTipo de Arquivo: " + evento.tipoDocumento() +
                            "\n\nData da Alteração: " + evento.dataAlteracao()
            );
        } catch (Exception e) {
            log.warn("Falha ao enviar aviso para diretoria: {}", e.getMessage());
        }

    }
}