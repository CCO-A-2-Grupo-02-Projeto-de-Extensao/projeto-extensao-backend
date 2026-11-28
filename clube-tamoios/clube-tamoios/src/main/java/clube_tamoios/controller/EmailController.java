package clube_tamoios.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import clube_tamoios.service.NotificacaoService;

@RestController
@RequestMapping("/email")
@Tag(name = "Email", description = "Envio de emails do clube")
@SecurityRequirement(name = "bearerAuth")
public class EmailController {

    @Autowired
    private NotificacaoService notificacaoService;

    @PostMapping("/enviar-email")
    @Operation(summary = "Enviar email simples")
    public String sendEmail(@RequestParam String to, @RequestParam String subject, @RequestParam String text) {
        notificacaoService.enviar(to, subject, text);
        return "Email enviado com sucesso";
    }
}
