package clube_tamoios.service;

import java.io.Serializable;

public record ArquivoDocumento(String tipo, String nomeOriginal, String mimeType, byte[] conteudo)
        implements Serializable {
}
