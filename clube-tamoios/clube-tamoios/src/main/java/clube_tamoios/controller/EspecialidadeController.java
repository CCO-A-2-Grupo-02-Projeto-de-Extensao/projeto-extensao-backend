package clube_tamoios.controller;

import clube_tamoios.dto.request.EspecialidadeRequest;
import clube_tamoios.dto.response.EspecialidadeResponse;
import clube_tamoios.dto.response.PaginaResponse;
import clube_tamoios.mapper.EspecialidadeMapper;
import clube_tamoios.service.EspecialidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/especialidades")
@Tag(name = "Especialidades", description = "Cadastro das especialidades do clube")
@SecurityRequirement(name = "bearerAuth")
public class EspecialidadeController {

    private final EspecialidadeService service;

    public EspecialidadeController(EspecialidadeService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas as especialidades")
    public ResponseEntity<List<EspecialidadeResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/pagina")
    @Operation(summary = "Listar especialidades paginadas, com filtros de nome e categoria")
    public ResponseEntity<PaginaResponse<EspecialidadeResponse>> listarPaginado(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.listarPaginado(busca, categoria, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar especialidade por ID")
    public ResponseEntity<EspecialidadeResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar especialidade")
    public ResponseEntity<EspecialidadeResponse> cadastrar(@RequestBody @Valid EspecialidadeRequest request) {
        EspecialidadeResponse criada = EspecialidadeMapper.toResponse(service.cadastrar(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar especialidade")
    public ResponseEntity<EspecialidadeResponse> atualizar(@PathVariable Integer id,
                                                           @RequestBody @Valid EspecialidadeRequest request) {
        return ResponseEntity.ok(EspecialidadeMapper.toResponse(service.atualizar(id, request)));
    }

    @PostMapping(value = "/{id}/insignia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Enviar ou trocar a imagem da insígnia")
    public ResponseEntity<EspecialidadeResponse> enviarInsignia(@PathVariable Integer id,
                                                                @RequestParam("arquivo") MultipartFile arquivo) {
        return ResponseEntity.ok(service.enviarInsignia(id, DocumentoController.paraUpload(arquivo)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar especialidade")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
