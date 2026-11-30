package clube_tamoios.controller;

import clube_tamoios.dto.request.LoginRequest;
import clube_tamoios.dto.response.LoginResponse;
import clube_tamoios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final String emailContato;

    public AuthController(UsuarioService usuarioService,
                          @Value("${app.contato.email}") String emailContato) {
        this.usuarioService = usuarioService;
        this.emailContato = emailContato;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        return usuarioService.login(request);
    }

    /**
     * E-mail para onde o "Esqueceu a senha" da tela de login manda o pedido.
     * Público (fica sob /auth/**) porque é usado antes do login.
     */
    @GetMapping("/contato")
    public Map<String, String> contato() {
        return Map.of("email", emailContato);
    }
}
