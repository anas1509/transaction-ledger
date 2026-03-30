package rs2.assignment.transaction_ledger.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import rs2.assignment.transaction_ledger.model.UserAuthorities;

import java.util.UUID;

public interface UserAuthoritiesRepository extends JpaRepository<UserAuthorities, UUID> {
}
