package clube_tamoios.service.implementations;

import clube_tamoios.entity.Documento;
import clube_tamoios.entity.Pessoa;
import clube_tamoios.exception.EntidadeNaoEncontradaException;
import clube_tamoios.mapper.DocumentoMapper;
import clube_tamoios.repository.DocumentoRepository;
import clube_tamoios.repository.PessoaRepository;
import clube_tamoios.service.ArquivoUpload;
import clube_tamoios.service.DocumentoService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local")
public class DocumentoLocalServiceImpl implements DocumentoService {

    private final DocumentoRepository documentoRepository;
    private final PessoaRepository pessoaRepository;
    private final Path pastaBase;

    public DocumentoLocalServiceImpl(DocumentoRepository documentoRepository,
            PessoaRepository pessoaRepository,
            @Value("${app.storage.local.path:uploads}") String pastaBase) {
        this.documentoRepository = documentoRepository;
        this.pessoaRepository = pessoaRepository;
        this.pastaBase = Paths.get(pastaBase);
    }

    @Override
    public Documento salvar(ArquivoUpload arquivo, Integer idPessoa, String tipo) {
        Pessoa pessoa = idPessoa == null ? null : pessoaRepository.findById(idPessoa)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Pessoa não encontrada: " + idPessoa));

        Documento doc = DocumentoMapper.toEntity(arquivo, pessoa, tipo);
        String nomeFisico = UUID.randomUUID() + "_" + arquivo.nomeOriginal();
        Path destino = pastaBase.resolve(nomeFisico);

        try {
            Files.createDirectories(pastaBase);
            Files.write(destino, doc.getDados());
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar arquivo em disco", e);
        }

        doc.setDados(null);
        doc.setNomeGerado(destino.toString());
        return documentoRepository.save(doc);
    }

    @Override
    public Documento substituir(Integer id, ArquivoUpload novoArquivo) {
        Documento doc = buscarPorId(id);
        try {
            Files.deleteIfExists(Paths.get(doc.getNomeGerado()));

            String nomeFisico = UUID.randomUUID() + "_" + novoArquivo.nomeOriginal();
            Path destino = pastaBase.resolve(nomeFisico);
            Files.createDirectories(pastaBase);
            Files.write(destino, novoArquivo.conteudo());

            doc.setNomeOriginal(novoArquivo.nomeOriginal());
            doc.setMimeType(novoArquivo.mimeType());
            doc.setTamanho(novoArquivo.tamanho());
            doc.setNomeGerado(destino.toString());
        } catch (IOException e) {
            throw new RuntimeException("Erro ao substituir arquivo em disco", e);
        }
        return documentoRepository.save(doc);
    }

    @Override
    public List<Documento> listarPorPessoa(Integer idPessoa) {
        return documentoRepository.findByPessoaIdPessoa(idPessoa);
    }

    @Override
    public Documento buscarPorId(Integer id) {
        return documentoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Documento não encontrado: " + id));
    }

    @Override
    public byte[] obterDados(Integer id) {
        Documento doc = buscarPorId(id);
        try {
            return Files.readAllBytes(Paths.get(doc.getNomeGerado()));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler arquivo do disco", e);
        }
    }

    @Override
    public void deletarPorId(Integer id) {
        Documento doc = buscarPorId(id);
        try {
            Files.deleteIfExists(Paths.get(doc.getNomeGerado()));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao deletar arquivo do disco", e);
        }
        documentoRepository.delete(doc);
    }

    @Override
    public Documento atualizarEnquadramento(Integer id, Double posX, Double posY, Double zoom) {
        Documento doc = buscarPorId(id);
        doc.setPosX(posX);
        doc.setPosY(posY);
        doc.setZoom(zoom);
        return documentoRepository.save(doc);
    }

    @Override
    public List<Documento> listarPorTipo(String tipoDocumento) {
        return documentoRepository.findByTipo(tipoDocumento);
    }
}
