package org.ayazderaiya.assigment101.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class LuaScriptConfig {

    @Bean
    public DefaultRedisScript<Long> horizontalCapScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/horizontal-cap.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
