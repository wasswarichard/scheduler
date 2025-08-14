package com.paradigms.project.config;

import com.paradigms.project.exec.CommandRunner;
import com.paradigms.project.exec.DefaultCommandRunner;
import com.paradigms.project.ga.HaskellGAClient;
import com.paradigms.project.validation.PrologValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring configuration that wires dependencies and external process clients using application properties.
 */
@Configuration
public class AppConfig {

    /**
     * Provides the default CommandRunner implementation used to invoke external processes.
     */
    @Bean
    public CommandRunner commandRunner() {
        return new DefaultCommandRunner();
    }

    /**
     * Global CORS configuration to allow the frontend (localhost:3000) to access API endpoints.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer(
            @Value("${app.cors.allowed-origin:http://localhost:3000}") String allowedOrigin
    ) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(allowedOrigin)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }

    /**
     * Configures the Haskell GA client with command and timeout from properties.
     */
    @Bean
    public HaskellGAClient haskellGAClient(
            CommandRunner runner,
            @Value("${app.haskell.ga.command:haskell/ga-exec}") String gaCommand,
            @Value("${app.process.timeout.seconds:10}") long timeoutSeconds
    ) {
        List<String> command = splitCommand(gaCommand);
        return new HaskellGAClient(runner, command, Duration.ofSeconds(timeoutSeconds));
    }

    /**
     * Configures the Prolog validator client with command and timeout from properties.
     */
    @Bean
    public PrologValidator prologValidator(
            CommandRunner runner,
            @Value("${app.prolog.validator.command:swipl -q -s prolog/validator.pl -t main}") String validatorCommand,
            @Value("${app.process.timeout.seconds:10}") long timeoutSeconds
    ) {
        List<String> command = splitCommand(validatorCommand);
        return new PrologValidator(runner, command, Duration.ofSeconds(timeoutSeconds));
    }

    /**
     * Minimal whitespace-based command line splitter to convert a configured command string
     * into a list of tokens suitable for ProcessBuilder. For complex quoting, replace with a robust parser.
     */
    private static List<String> splitCommand(String commandLine) {
        if (commandLine == null || commandLine.isBlank()) return List.of();
        // Minimal splitting by whitespace; for complex quoting, consider a more robust parser.
        return Arrays.stream(commandLine.trim().split("\\s+")).collect(Collectors.toList());
    }
}
