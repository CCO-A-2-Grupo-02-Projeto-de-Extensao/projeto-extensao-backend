package clube_tamoios.service;

import clube_tamoios.entity.Chamada;
import clube_tamoios.entity.Evento;
import clube_tamoios.entity.Usuario;
import clube_tamoios.repository.ChamadaRepository;
import clube_tamoios.repository.EventoRepository;
import clube_tamoios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvisoEventoServiceTest {

    // Sábado, 12/12/2026, 8h em Brasília.
    private static final ZonedDateTime AGORA = ZonedDateTime.of(2026, 12, 12, 8, 0, 0, 0, AvisoEventoService.FUSO);
    private static final LocalDate HOJE = AGORA.toLocalDate();
    private static final LocalDate AMANHA = HOJE.plusDays(1);

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private NotificacaoService notificacaoService;

    @Mock
    private ChamadaRepository chamadaRepository;

    @InjectMocks
    private AvisoEventoService service;

    @BeforeEach
    void fixarRelogio() {
        service.usarRelogio(Clock.fixed(AGORA.toInstant(), AvisoEventoService.FUSO));
    }

    private void comEmailEUsuarios() {
        when(notificacaoService.envioConfigurado()).thenReturn(true);
        when(usuarioRepository.findAllByAtivoTrue()).thenReturn(List.of(usuario("diretora@clube.org"), usuario("secretaria@clube.org")));
    }

    private static Usuario usuario(String email) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        return usuario;
    }

    private static Evento evento(String nome, LocalDate data) {
        Evento evento = new Evento();
        evento.setNome(nome);
        evento.setTipo("Reunião");
        evento.setDataInicio(data);
        return evento;
    }

    @Test
    @DisplayName("Evento novo de data futura gera um e-mail para os usuários ativos")
    void eventoNovoFuturoGeraEmail() {
        comEmailEUsuarios();
        Evento campori = evento("Campori", LocalDate.of(2026, 12, 20));
        campori.setTipo("Acampamento");
        campori.setDataFim(LocalDate.of(2026, 12, 22));
        campori.setAvisoNovoPendente(true);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of(campori));
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of());

        service.enviarAvisos();

        ArgumentCaptor<String> corpo = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService).enviarParaDestinatarios(
                eq(List.of("diretora@clube.org", "secretaria@clube.org")),
                eq("Novo evento no Clube Tamoios: Campori (20/12)"),
                corpo.capture());
        assertTrue(corpo.getValue().contains("Data: domingo, 20 de dezembro de 2026 até terça-feira, 22 de dezembro de 2026"));
        assertTrue(corpo.getValue().contains("Tipo: Acampamento"));
        assertFalse(campori.getAvisoNovoPendente());
        assertNull(campori.getLembreteEnviadoEm(), "o lembrete da véspera ainda tem de sair");
    }

    @Test
    @DisplayName("Uma série repetida vira um aviso só, com a regra de repetição")
    void serieViraUmAvisoSo() {
        comEmailEUsuarios();
        List<Evento> serie = List.of(
                evento("Reunião semanal", LocalDate.of(2026, 12, 27)),
                evento("Reunião semanal", LocalDate.of(2026, 12, 20)),
                evento("Reunião semanal", LocalDate.of(2027, 1, 3)));
        serie.forEach(ocorrencia -> {
            ocorrencia.setSerie("serie-1");
            ocorrencia.setRepeticao("SEMANAL");
            ocorrencia.setRepetirAte(LocalDate.of(2027, 1, 3));
            ocorrencia.setAvisoNovoPendente(true);
        });
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(serie);
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of());

        service.enviarAvisos();

        ArgumentCaptor<String> corpo = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService, times(1)).enviarParaDestinatarios(anyList(),
                eq("Novo evento no Clube Tamoios: Reunião semanal (20/12)"), corpo.capture());
        assertTrue(corpo.getValue().contains("Primeira data: domingo, 20 de dezembro de 2026"));
        assertTrue(corpo.getValue().contains("Repete: toda semana, até 03/01/2027"));
        serie.forEach(ocorrencia -> assertFalse(ocorrencia.getAvisoNovoPendente()));
    }

    @Test
    @DisplayName("Evento que já passou não gera aviso de evento novo")
    void eventoPassadoNaoGeraAviso() {
        comEmailEUsuarios();
        Evento passado = evento("Reunião", HOJE.minusDays(2));
        passado.setAvisoNovoPendente(true);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of(passado));
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of());

        service.enviarAvisos();

        verify(notificacaoService, never()).enviarParaDestinatarios(anyList(), anyString(), anyString());
        assertFalse(passado.getAvisoNovoPendente());
        verify(eventoRepository).saveAll(List.of(passado));
    }

    @Test
    @DisplayName("Evento de amanhã gera o lembrete da véspera uma vez")
    void lembreteDaVespera() {
        comEmailEUsuarios();
        Evento reuniao = evento("Reunião", AMANHA);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of());
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of(reuniao));

        service.enviarAvisos();

        ArgumentCaptor<String> corpo = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService).enviarParaDestinatarios(anyList(), eq("Lembrete: Reunião amanhã (13/12)"), corpo.capture());
        assertTrue(corpo.getValue().contains("Data: amanhã, domingo, 13 de dezembro de 2026"));
        assertEquals(AGORA.toLocalDateTime(), reuniao.getLembreteEnviadoEm());
    }

    @Test
    @DisplayName("Lembrete junta os eventos de hoje e de amanhã num e-mail")
    void lembreteJuntaHojeEAmanha() {
        comEmailEUsuarios();
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of());
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA))
                .thenReturn(List.of(evento("Reunião", AMANHA), evento("Mutirão", HOJE)));

        service.enviarAvisos();

        verify(notificacaoService).enviarParaDestinatarios(anyList(), eq("Lembrete: 2 eventos do Clube Tamoios hoje e amanhã"), anyString());
    }

    @Test
    @DisplayName("Aviso de evento novo marcado para amanhã já vale como lembrete")
    void avisoNovoDeAmanhaValeComoLembrete() {
        comEmailEUsuarios();
        Evento reuniao = evento("Reunião extra", AMANHA);
        reuniao.setAvisoNovoPendente(true);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of(reuniao));
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of());

        service.enviarAvisos();

        verify(notificacaoService, times(1)).enviarParaDestinatarios(anyList(), anyString(), anyString());
        assertEquals(AGORA.toLocalDateTime(), reuniao.getLembreteEnviadoEm());
    }

    @Test
    @DisplayName("Falha no envio mantém o aviso pendente e só tenta de novo depois de uma hora")
    void falhaMantemPendenteEEspera() {
        comEmailEUsuarios();
        Evento campori = evento("Campori", LocalDate.of(2026, 12, 20));
        campori.setAvisoNovoPendente(true);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of(campori));
        doThrow(new RuntimeException("535 senha recusada"))
                .when(notificacaoService).enviarParaDestinatarios(anyList(), anyString(), anyString());

        service.enviarAvisos();
        assertTrue(campori.getAvisoNovoPendente());
        verify(eventoRepository, never()).saveAll(any());

        service.usarRelogio(Clock.fixed(AGORA.plusMinutes(30).toInstant(), AvisoEventoService.FUSO));
        service.enviarAvisos();
        verify(eventoRepository, times(1)).findByAvisoNovoPendenteTrue();

        service.usarRelogio(Clock.fixed(AGORA.plusMinutes(61).toInstant(), AvisoEventoService.FUSO));
        service.enviarAvisos();
        verify(eventoRepository, times(2)).findByAvisoNovoPendenteTrue();
    }

    @Test
    @DisplayName("Sem e-mail configurado, os avisos de evento novo são descartados")
    void semEmailDescartaAvisosNovos() {
        when(notificacaoService.envioConfigurado()).thenReturn(false);
        Evento campori = evento("Campori", LocalDate.of(2026, 12, 20));
        campori.setAvisoNovoPendente(true);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of(campori));

        service.enviarAvisos();

        verify(notificacaoService, never()).enviarParaDestinatarios(anyList(), anyString(), anyString());
        assertFalse(campori.getAvisoNovoPendente());
        verify(eventoRepository, never()).findByDataInicioBetweenAndLembreteEnviadoEmIsNull(any(), any());
    }

    @Test
    @DisplayName("Lembrete enviado guarda a hora local de Brasília")
    void lembreteGuardaHoraDeBrasilia() {
        comEmailEUsuarios();
        Evento reuniao = evento("Reunião", HOJE);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of());
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of(reuniao));

        service.enviarAvisos();

        assertEquals(LocalDateTime.of(2026, 12, 12, 8, 0), reuniao.getLembreteEnviadoEm());
        verify(notificacaoService).enviarParaDestinatarios(anyList(), eq("Lembrete: Reunião hoje (12/12)"), anyString());
    }

    @Test
    @DisplayName("Evento que já tem chamada registrada não ganha lembrete")
    void eventoComChamadaNaoGanhaLembrete() {
        comEmailEUsuarios();
        Evento chamadaDeHoje = evento("Chamada - 12/12/2026", HOJE);
        chamadaDeHoje.setIdEvento(13);
        when(eventoRepository.findByAvisoNovoPendenteTrue()).thenReturn(List.of());
        when(eventoRepository.findByDataInicioBetweenAndLembreteEnviadoEmIsNull(HOJE, AMANHA)).thenReturn(List.of(chamadaDeHoje));
        when(chamadaRepository.findByEventoIdEvento(13)).thenReturn(List.of(new Chamada()));

        service.enviarAvisos();

        verify(notificacaoService, never()).enviarParaDestinatarios(anyList(), anyString(), anyString());
        assertNotNull(chamadaDeHoje.getLembreteEnviadoEm());
    }
}
