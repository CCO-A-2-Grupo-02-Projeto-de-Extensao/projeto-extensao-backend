package clube_tamoios.service;

import clube_tamoios.entity.Evento;
import clube_tamoios.entity.Usuario;
import clube_tamoios.repository.ChamadaRepository;
import clube_tamoios.repository.EventoRepository;
import clube_tamoios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Avisa por e-mail os usuários ativos do Arandu sobre a agenda do clube: evento
 * novo marcado para uma data futura e lembrete na véspera (ou no próprio dia,
 * se o sistema ficou desligado na véspera).
 *
 * Roda a cada 5 minutos, só das 7h às 21h55 de Brasília, para ninguém receber
 * e-mail de madrugada. O que falta mandar fica marcado no próprio evento
 * ({@code aviso_novo_pendente} e {@code lembrete_enviado_em}), então nada se
 * perde com o sistema desligado, e um envio que falhou é tentado de novo uma
 * hora depois.
 */
@Service
public class AvisoEventoService {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private static final Logger log = LoggerFactory.getLogger(AvisoEventoService.class);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter POR_EXTENSO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", PT_BR);
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM", PT_BR);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy", PT_BR);
    private static final Duration ESPERA_APOS_FALHA = Duration.ofHours(1);
    private static final String RODAPE = """
            A agenda completa fica na página inicial do Arandu Digital.

            --
            Arandu Digital · Clube de Desbravadores Tamoios
            Você recebe este e-mail porque tem acesso ao Arandu Digital.
            """;

    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;
    private final ChamadaRepository chamadaRepository;

    @Value("${app.notifications.eventos.enabled:true}")
    private boolean habilitado = true;

    private Clock relogio = Clock.system(FUSO);
    private Instant proximaTentativa = Instant.MIN;

    public AvisoEventoService(EventoRepository eventoRepository,
                              UsuarioRepository usuarioRepository,
                              NotificacaoService notificacaoService,
                              ChamadaRepository chamadaRepository) {
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoService = notificacaoService;
        this.chamadaRepository = chamadaRepository;
    }

    // Para os testes fixarem o dia e a hora.
    void usarRelogio(Clock relogio) {
        this.relogio = relogio;
    }

    @Scheduled(cron = "${app.notifications.eventos.cron:0 */5 7-21 * * *}", zone = "America/Sao_Paulo")
    public void enviarAvisos() {
        if (!habilitado) return;
        Instant agora = relogio.instant();
        if (agora.isBefore(proximaTentativa)) return;

        LocalDate hoje = LocalDate.now(relogio);
        LocalDateTime agoraLocal = LocalDateTime.now(relogio);
        List<Evento> pendentes = eventoRepository.findByAvisoNovoPendenteTrue();

        if (!notificacaoService.envioConfigurado()) {
            // Sem e-mail configurado o aviso de evento novo não fica guardado:
            // quando ligarem o e-mail, valem os lembretes dali em diante.
            descartar(pendentes);
            return;
        }

        List<String> destinatarios = destinatarios();
        if (destinatarios.isEmpty()) return;

        try {
            avisarNovos(pendentes, hoje, agoraLocal, destinatarios);
            lembrar(hoje, agoraLocal, destinatarios);
        } catch (RuntimeException e) {
            proximaTentativa = agora.plus(ESPERA_APOS_FALHA);
            log.warn("Aviso de eventos por e-mail não enviado; nova tentativa em 1 hora: {}", e.getMessage());
        }
    }

    private void avisarNovos(List<Evento> pendentes, LocalDate hoje, LocalDateTime agora, List<String> destinatarios) {
        if (pendentes.isEmpty()) return;

        // O que já passou (sistema desligado até depois do evento) não vira aviso.
        List<Evento> validos = pendentes.stream()
                .filter(evento -> evento.getDataInicio() != null && !evento.getDataInicio().isBefore(hoje))
                .sorted(Comparator.comparing(Evento::getDataInicio))
                .toList();

        if (!validos.isEmpty()) {
            // Uma série repetida vira um aviso só, pela primeira data.
            List<Evento> principais = umPorSerie(validos);
            Evento primeiro = principais.get(0);
            String assunto = principais.size() == 1
                    ? "Novo evento no Clube Tamoios: " + primeiro.getNome() + " (" + DIA_MES.format(primeiro.getDataInicio()) + ")"
                    : "Novos eventos no Clube Tamoios (" + principais.size() + ")";
            StringBuilder corpo = new StringBuilder("Olá!\n\n").append(principais.size() == 1
                    ? "Um novo evento foi marcado na agenda do Clube Tamoios.\n\n"
                    : "Novos eventos foram marcados na agenda do Clube Tamoios.\n\n");
            principais.forEach(evento -> corpo.append(bloco(evento, hoje, true)).append('\n'));
            corpo.append(RODAPE);
            notificacaoService.enviarParaDestinatarios(destinatarios, assunto, corpo.toString());
        }

        LocalDate amanha = hoje.plusDays(1);
        for (Evento evento : pendentes) {
            evento.setAvisoNovoPendente(false);
            // Quem acabou de saber de um evento de hoje ou amanhã não precisa do lembrete também.
            if (validos.contains(evento) && !evento.getDataInicio().isAfter(amanha)) {
                evento.setLembreteEnviadoEm(agora);
            }
        }
        eventoRepository.saveAll(pendentes);
    }

    private void lembrar(LocalDate hoje, LocalDateTime agora, List<String> destinatarios) {
        LocalDate amanha = hoje.plusDays(1);
        List<Evento> candidatos = eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(hoje, amanha).stream()
                .filter(evento -> !Boolean.TRUE.equals(evento.getAvisoNovoPendente()))
                .toList();

        // Evento com chamada registrada já está acontecendo (ou é o que a tela
        // de Chamada criou): fica sem lembrete.
        List<Evento> comChamada = candidatos.stream().filter(this::temChamada).toList();
        if (!comChamada.isEmpty()) {
            comChamada.forEach(evento -> evento.setLembreteEnviadoEm(agora));
            eventoRepository.saveAll(comChamada);
        }

        List<Evento> proximos = candidatos.stream()
                .filter(evento -> !comChamada.contains(evento))
                .sorted(Comparator.comparing(Evento::getDataInicio)
                        .thenComparing(Evento::getNome, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        if (proximos.isEmpty()) return;

        boolean temHoje = proximos.stream().anyMatch(evento -> evento.getDataInicio().equals(hoje));
        boolean temAmanha = proximos.stream().anyMatch(evento -> evento.getDataInicio().equals(amanha));
        String quando = temHoje && temAmanha ? "hoje e amanhã" : temHoje ? "hoje" : "amanhã";
        Evento primeiro = proximos.get(0);
        String assunto = proximos.size() == 1
                ? "Lembrete: " + primeiro.getNome() + " " + quando + " (" + DIA_MES.format(primeiro.getDataInicio()) + ")"
                : "Lembrete: " + proximos.size() + " eventos do Clube Tamoios " + quando;

        StringBuilder corpo = new StringBuilder("Olá!\n\nLembrete da agenda do Clube Tamoios:\n\n");
        proximos.forEach(evento -> corpo.append(bloco(evento, hoje, false)).append('\n'));
        corpo.append(RODAPE);
        notificacaoService.enviarParaDestinatarios(destinatarios, assunto, corpo.toString());

        proximos.forEach(evento -> evento.setLembreteEnviadoEm(agora));
        eventoRepository.saveAll(proximos);
    }

    // Texto de um evento no e-mail. No aviso de evento novo, a série mostra a
    // primeira data e a regra de repetição; no lembrete, só a data daquela vez.
    private String bloco(Evento evento, LocalDate hoje, boolean novo) {
        boolean serie = novo && evento.getRepeticao() != null;
        StringBuilder texto = new StringBuilder(evento.getNome()).append('\n')
                .append(serie ? "Primeira data: " : "Data: ")
                .append(quando(evento.getDataInicio(), hoje));
        if (evento.getDataFim() != null && evento.getDataFim().isAfter(evento.getDataInicio())) {
            texto.append(" até ").append(POR_EXTENSO.format(evento.getDataFim()));
        }
        texto.append('\n');
        if (temTexto(evento.getTipo())) texto.append("Tipo: ").append(evento.getTipo().trim()).append('\n');
        if (serie) texto.append("Repete: ").append(repeticao(evento)).append('\n');
        if (temTexto(evento.getDescricao())) texto.append(evento.getDescricao().trim()).append('\n');
        return texto.toString();
    }

    private String quando(LocalDate data, LocalDate hoje) {
        String extenso = POR_EXTENSO.format(data);
        if (data.equals(hoje)) return "hoje, " + extenso;
        if (data.equals(hoje.plusDays(1))) return "amanhã, " + extenso;
        return extenso;
    }

    private String repeticao(Evento evento) {
        String frequencia = switch (evento.getRepeticao()) {
            case "SEMANAL" -> "toda semana";
            case "QUINZENAL" -> "a cada 2 semanas";
            case "MENSAL" -> "todo mês";
            default -> evento.getRepeticao().toLowerCase(PT_BR);
        };
        return evento.getRepetirAte() != null
                ? frequencia + ", até " + DATA.format(evento.getRepetirAte())
                : frequencia + ", sem data para terminar";
    }

    private boolean temChamada(Evento evento) {
        return evento.getIdEvento() != null && !chamadaRepository.findByEventoIdEvento(evento.getIdEvento()).isEmpty();
    }

    private List<Evento> umPorSerie(List<Evento> eventos) {
        Set<String> series = new HashSet<>();
        return eventos.stream()
                .filter(evento -> evento.getSerie() == null || series.add(evento.getSerie()))
                .toList();
    }

    private List<String> destinatarios() {
        return usuarioRepository.findAllByAtivoTrue().stream()
                .map(Usuario::getEmail)
                .filter(Objects::nonNull)
                .toList();
    }

    private void descartar(List<Evento> pendentes) {
        if (pendentes.isEmpty()) return;
        pendentes.forEach(evento -> evento.setAvisoNovoPendente(false));
        eventoRepository.saveAll(pendentes);
    }

    private boolean temTexto(String texto) {
        return texto != null && !texto.isBlank();
    }
}
