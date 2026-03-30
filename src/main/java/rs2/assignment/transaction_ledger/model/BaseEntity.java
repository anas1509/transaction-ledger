package rs2.assignment.transaction_ledger.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
public class BaseEntity {

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Version
    private Long version; // optimistic locking

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();

        String username = "SYSTEM";
        try {
            var context = SecurityContextHolder.getContext();
            if (context != null) {
                Authentication auth = context.getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    username = auth.getName();
                }
            }
        } catch (Exception ignored) {
            // keep fallback SYSTEM
        }

        createdBy = username;
        updatedAt = createdAt;
        updatedBy = username;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        String username = "SYSTEM";
        try {
            var context = SecurityContextHolder.getContext();
            if (context != null) {
                Authentication auth = context.getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    username = auth.getName();
                }
            }
        } catch (Exception ignored) {
            // keep fallback SYSTEM
        }

        updatedBy = username;
    }
}
