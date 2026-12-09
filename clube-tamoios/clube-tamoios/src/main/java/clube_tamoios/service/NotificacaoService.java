package clube_tamoios.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    private final SnsClient snsClient;
    private final EmailService emailService;

    @Value("${app.notifications.sns.enabled:true}")
    private boolean snsHabilitado;

    @Value("${app.notifications.sns.topic-arn:}")
    private String snsTopicArn;

    @Value("${spring.mail.username:}")
    private String usuarioSmtp;

    public NotificacaoService(SnsClient snsClient, EmailService emailService) {
        this.snsClient = snsClient;
        this.emailService = emailService;
    }

    // Há por onde mandar: o tópico SNS ou uma conta SMTP de verdade. Na
    // instalação local sem e-mail a conta vem vazia; em dev, com o exemplo
    // do application.properties.
    public boolean envioConfigurado() {
        if (snsHabilitado && snsTopicArn != null && !snsTopicArn.isBlank()) {
            return true;
        }
        return usuarioSmtp != null && !usuarioSmtp.isBlank() && !"usuario@exemplo.com".equals(usuarioSmtp.trim());
    }

    public void enviar(String para, String assunto, String mensagem) {
        if (publicarNoSns(para, assunto, mensagem)) {
            return;
        }

        emailService.sendSimpleEmail(para, assunto, mensagem);
        log.info("Notificacao enviada por SMTP para {}", para);
    }

    public void enviarParaDestinatarios(List<String> destinatarios, String assunto, String mensagem) {
        if (destinatarios == null || destinatarios.isEmpty()) {
            return;
        }

        List<String> emailsValidos = destinatarios.stream()
                .filter(email -> email != null && !email.isBlank())
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());

        if (emailsValidos.isEmpty()) {
            return;
        }

        String listaEmails = String.join(", ", emailsValidos);
        if (publicarNoSns(listaEmails, assunto, mensagem)) {
            return;
        }

        // Um endereço recusado não impede os outros. Só falha se nenhum saiu,
        // que é o caso de conta ou senha erradas.
        RuntimeException ultimaFalha = null;
        int enviados = 0;
        for (String email : emailsValidos) {
            try {
                emailService.sendSimpleEmail(email, assunto, mensagem);
                enviados++;
                log.info("Notificacao enviada por SMTP para {}", email);
            } catch (RuntimeException e) {
                ultimaFalha = e;
                log.warn("Falha ao enviar notificação por SMTP para {}: {}", email, e.getMessage());
            }
        }
        if (enviados == 0 && ultimaFalha != null) {
            throw ultimaFalha;
        }
    }

    private boolean publicarNoSns(String para, String assunto, String mensagem) {
        if (!snsHabilitado || snsTopicArn == null || snsTopicArn.isBlank()) {
            return false;
        }

        String corpo = "Para: " + para + "\n\n" + mensagem;

        try {
            PublishRequest request = PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .subject(normalizarAssunto(assunto))
                    .message(corpo)
                    .build();

            snsClient.publish(request);
            log.info("Notificacao publicada no SNS para {}", para);
            return true;
        } catch (Exception e) {
            log.warn("Falha ao publicar notificação no SNS. Usando fallback SMTP: {}", e.getMessage());
            return false;
        }
    }

    private String normalizarAssunto(String assunto) {
        if (assunto == null || assunto.isBlank()) {
            return "Notificacao Arandu";
        }

        int limiteAssuntoSns = 100;
        return assunto.length() <= limiteAssuntoSns
                ? assunto
                : assunto.substring(0, limiteAssuntoSns);
    }
}
