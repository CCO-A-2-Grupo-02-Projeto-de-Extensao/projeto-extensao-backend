package clube_tamoios.config;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.lettuce.core.ClientOptions.DisconnectedBehavior;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.autoconfigure.data.redis.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

@Configuration
@EnableCaching(order = Ordered.LOWEST_PRECEDENCE - 1)
public class CacheConfig implements CachingConfigurer {

    public static final String PESSOAS = "pessoas";
    public static final String DOCUMENTOS = "documentos";
    public static final String IMAGENS = "imagens";
    public static final String ESPECIALIDADES = "especialidades";
    public static final String ESPECIALIDADES_CONCLUIDAS = "especialidades-concluidas";

    @Bean
    public RedisCacheManagerBuilderCustomizer valoresEmJson() {
        var json = new GenericJackson2JsonRedisSerializer()
                .configure(mapper -> mapper.registerModule(new JavaTimeModule()));

        return builder -> {
            var padrao = builder.cacheDefaults();
            builder.withCacheConfiguration(IMAGENS, padrao)
                    .cacheDefaults(padrao.serializeValuesWith(SerializationPair.fromSerializer(json)));
        };
    }

    @Bean
    public LettuceClientConfigurationBuilderCustomizer rejeitarComandosSemConexao() {
        return builder -> builder.clientOptions(builder.build().getClientOptions().orElseThrow().mutate()
                .disconnectedBehavior(DisconnectedBehavior.REJECT_COMMANDS)
                .build());
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }
}
