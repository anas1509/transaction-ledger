package rs2.assignment.transaction_ledger.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityConstants(String JWT_SECRET_KEY,
                                String JWT_SECRET_DEFAULT_VALUE,
                                String JWT_HEADER) {

}
