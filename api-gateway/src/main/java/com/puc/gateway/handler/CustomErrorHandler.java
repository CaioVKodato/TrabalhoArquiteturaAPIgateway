package com.puc.gateway.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
@Order(-2)
public class CustomErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomErrorHandler.class);

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        HttpStatus status = resolveStatus(ex);
        String message = resolveMessage(status);
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();

        String block = String.format(
                "---------- GATEWAY ----------%n>> %s %s%n<< Status %d | ERRO%n---------- GATEWAY ----------",
                method, path, status.value());
        log.info("{}", block);

        String body = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private HttpStatus resolveStatus(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof ResponseStatusException rse) {
                int code = rse.getStatusCode().value();
                if (code == 503 || code == 502 || code == 504) {
                    return HttpStatus.SERVICE_UNAVAILABLE;
                }
                return HttpStatus.valueOf(code);
            }

            String message = current.getMessage() != null ? current.getMessage().toLowerCase() : "";
            String className = current.getClass().getSimpleName().toLowerCase();

            if (isServiceUnavailable(message, className)) {
                return HttpStatus.SERVICE_UNAVAILABLE;
            }

            current = current.getCause();
        }

        return HttpStatus.SERVICE_UNAVAILABLE;
    }

    private boolean isServiceUnavailable(String message, String className) {
        return message.contains("connection refused")
                || message.contains("connection reset")
                || message.contains("failed to connect")
                || message.contains("no route to host")
                || message.contains("connection timed out")
                || message.contains("connect timed out")
                || message.contains("timeout")
                || message.contains("premature close")
                || message.contains("broken pipe")
                || className.contains("timeout")
                || className.contains("connectexception")
                || className.contains("unknownhost");
    }

    private String resolveMessage(HttpStatus status) {
        if (status == HttpStatus.SERVICE_UNAVAILABLE) {
            return "Servico interno indisponivel. O microsservico de destino nao esta respondendo.";
        }
        return "Erro ao comunicar com o microsservico interno.";
    }
}
