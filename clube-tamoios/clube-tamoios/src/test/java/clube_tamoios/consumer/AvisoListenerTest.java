package clube_tamoios.consumer;

import clube_tamoios.dto.DocumentoAtualizadoMessage;
import clube_tamoios.service.NotificacaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AvisoListenerTest {

    private DocumentoAtualizadoMessage mensagem(String tipo) {
        return new DocumentoAtualizadoMessage(2, "Helena Teste Ribeiro", 5, tipo, "certidao.jpg",
                LocalDateTime.of(2026, 12, 10, 0, 54, 18, 845267990),
                "Diretor Teste - diretor@clube.com, Marcos - secretaria@clube.com",
                "diretoria", "Diretoria: a documentação do desbravador Helena Teste Ribeiro foi atualizada no sistema.",
                "diretoria", false, true);
    }

    @Test
    @DisplayName("E-mail de documento usa o nome da tela e a data brasileira")
    void corpoLegivel() {
        DocumentoAtualizadoMessage evento = mensagem("certidaoNascimento");

        assertEquals("Documento atualizado: Certidão de Nascimento de Helena Teste Ribeiro", AvisoListener.assunto(evento));
        String corpo = AvisoListener.corpo(evento);
        assertTrue(corpo.contains("Documento: Certidão de Nascimento\n"));
        assertTrue(corpo.contains("Arquivo: certidao.jpg\n"));
        assertTrue(corpo.contains("Data: 10/12/2026 às 00:54\n"));
        assertFalse(corpo.contains("certidaoNascimento"));
        assertFalse(corpo.contains("2026-12-10T"));
    }

    @Test
    @DisplayName("Tipo desconhecido aparece como veio; sem tipo vira Documento")
    void tiposForaDaLista() {
        assertEquals("Ficha Médica", AvisoListener.nomeDoTipo("fichaMedica"));
        assertEquals("historico", AvisoListener.nomeDoTipo("historico"));
        assertEquals("Documento", AvisoListener.nomeDoTipo(null));
    }

    @Test
    @DisplayName("Manda para todos os e-mails da lista da diretoria")
    void mandaParaTodos() {
        NotificacaoService notificacao = mock(NotificacaoService.class);
        new AvisoListener(notificacao).listenDocumentoDiretoria(mensagem("cartaoSus"));

        verify(notificacao).enviarParaDestinatarios(eq(List.of("diretor@clube.com", "secretaria@clube.com")),
                eq("Documento atualizado: Cartão SUS de Helena Teste Ribeiro"), anyString());
    }
}
