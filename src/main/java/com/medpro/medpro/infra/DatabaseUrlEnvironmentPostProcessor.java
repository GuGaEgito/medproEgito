package com.medpro.medpro.infra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * O Render entrega a URL do banco no formato postgresql://usuario:senha@host:porta/banco.
 * O driver JDBC precisa de jdbc:postgresql://host:porta/banco. Se DB_URL vier no formato
 * do Render, esta classe converte para o formato JDBC. Se já vier em JDBC, nada muda.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        var dbUrl = environment.getProperty("DB_URL");
        if (dbUrl == null || !(dbUrl.startsWith("postgres://") || dbUrl.startsWith("postgresql://"))) {
            return;
        }

        var uri = URI.create(dbUrl);
        var porta = uri.getPort() == -1 ? 5432 : uri.getPort();
        var props = new HashMap<String, Object>();
        props.put("spring.datasource.url", "jdbc:postgresql://" + uri.getHost() + ":" + porta + uri.getPath());

        var userInfo = uri.getUserInfo();
        if (userInfo != null) {
            var partes = userInfo.split(":", 2);
            if (environment.getProperty("DB_USER") == null) {
                props.put("spring.datasource.username", partes[0]);
            }
            if (partes.length > 1 && environment.getProperty("DB_PASSWORD") == null) {
                props.put("spring.datasource.password", partes[1]);
            }
        }

        environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", Map.copyOf(props)));
    }
}
