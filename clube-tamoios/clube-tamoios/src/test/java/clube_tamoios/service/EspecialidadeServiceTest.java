package clube_tamoios.service;

import clube_tamoios.entity.Documento;
import clube_tamoios.entity.Especialidade;
import clube_tamoios.exception.RegraDeNegocioException;
import clube_tamoios.repository.EspecialidadeRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EspecialidadeServiceTest {

    @Mock
    private EspecialidadeRepository repository;

    @Mock
    private DocumentoService documentoService;

    @InjectMocks
    private EspecialidadeService service;

    private final ArquivoUpload png = new ArquivoUpload(new byte[] {1}, "ceramica.png", "image/png");
    private Especialidade especialidade;

    @BeforeEach
    void setUp() {
        especialidade = new Especialidade();
        especialidade.setIdEspecialidade(1);
        when(repository.findById(1)).thenReturn(Optional.of(especialidade));
    }

    private void aceitarEnvio() {
        Documento documento = new Documento();
        documento.setId(20);
        when(documentoService.salvar(png, null, "insignia")).thenReturn(documento);
        when(repository.save(especialidade)).thenReturn(especialidade);
    }

    @Test
    void enviarInsignia_deveLigarODocumento_quandoEhAPrimeira() {
        aceitarEnvio();

        assertEquals(20, service.enviarInsignia(1, png).getIdInsignia());
        verify(documentoService, never()).deletarPorId(any());
    }

    @Test
    void enviarInsignia_deveApagarAAnterior_soDepoisDeSalvarANova() {
        especialidade.setIdInsignia(10);
        aceitarEnvio();

        assertEquals(20, service.enviarInsignia(1, png).getIdInsignia());
        InOrder ordem = inOrder(repository, documentoService);
        ordem.verify(documentoService).salvar(png, null, "insignia");
        ordem.verify(repository).save(especialidade);
        ordem.verify(documentoService).deletarPorId(10);
    }

    @Test
    void enviarInsignia_deveRecusar_quandoNaoEhImagemAceita() {
        ArquivoUpload svg = new ArquivoUpload(new byte[] {1}, "x.svg", "image/svg+xml");

        assertThrows(RegraDeNegocioException.class, () -> service.enviarInsignia(1, svg));
        verifyNoInteractions(documentoService);
    }

    @Test
    void deletar_deveApagarAInsigniaJunto() {
        especialidade.setIdInsignia(10);

        service.deletar(1);

        verify(repository).delete(especialidade);
        verify(documentoService).deletarPorId(10);
    }
}
