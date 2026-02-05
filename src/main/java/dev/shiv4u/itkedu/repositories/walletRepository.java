package dev.shiv4u.itkedu.repositories;

import dev.shiv4u.itkedu.models.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface walletRepository extends JpaRepository<Wallet, UUID> {
    Wallet findByUserId(UUID userId);
}
