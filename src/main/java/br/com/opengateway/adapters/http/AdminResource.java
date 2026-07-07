package br.com.opengateway.adapters.http;

import br.com.opengateway.adapters.http.dto.ApiResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

@Path("/v1/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminResource {

    private static final List<String> MANAGED_KEYS = List.of(
        "ASAAS_API_KEY",
        "ABACATEPAY_API_KEY",
        "PAGBANK_API_KEY"
    );

    @ConfigProperty(name = "opengateway.env-file", defaultValue = ".env")
    String envFilePath;

    @GET
    @Path("/providers")
    public Response getProviders() {
        Map<String, String> envVars = readEnvFile();

        List<Map<String, String>> providers = new ArrayList<>();
        for (String key : MANAGED_KEYS) {
            String value = envVars.getOrDefault(key, "");
            providers.add(Map.of(
                "key", key,
                "value", maskToken(value)
            ));
        }

        return Response.ok(ApiResponse.success(providers)).build();
    }

    @PUT
    @Path("/providers")
    public Response updateProviders(List<ProviderTokenUpdate> updates) {
        Map<String, String> envVars = readEnvFile();

        for (ProviderTokenUpdate update : updates) {
            if (MANAGED_KEYS.contains(update.key()) && update.value() != null) {
                envVars.put(update.key(), update.value());
            }
        }

        writeEnvFile(envVars);

        return Response.ok(ApiResponse.success("Tokens atualizados. Reinicie a aplicação para aplicar.")).build();
    }

    private Map<String, String> readEnvFile() {
        java.nio.file.Path path = java.nio.file.Path.of(envFilePath);
        Map<String, String> result = new LinkedHashMap<>();

        if (!Files.exists(path)) {
            return result;
        }

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eqIndex = trimmed.indexOf('=');
                if (eqIndex > 0) {
                    String key = trimmed.substring(0, eqIndex).trim();
                    String value = trimmed.substring(eqIndex + 1).trim();
                    result.put(key, value);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read .env file", e);
        }

        return result;
    }

    private void writeEnvFile(Map<String, String> envVars) {
        java.nio.file.Path path = java.nio.file.Path.of(envFilePath);
        List<String> lines = new ArrayList<>();

        for (Map.Entry<String, String> entry : envVars.entrySet()) {
            lines.add(entry.getKey() + "=" + entry.getValue());
        }

        try {
            Files.writeString(path, String.join("\n", lines) + "\n");
        } catch (IOException e) {
            throw new RuntimeException("Failed to write .env file", e);
        }
    }

    private String maskToken(String token) {
        if (token == null || token.length() <= 8) {
            return token;
        }
        return token.substring(0, 4) + "****" + token.substring(token.length() - 4);
    }

    public record ProviderTokenUpdate(String key, String value) {}
}
