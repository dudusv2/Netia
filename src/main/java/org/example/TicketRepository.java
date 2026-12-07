package org.example;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

interface TicketRepository extends JpaRepository<Ticket,String> {
    Optional<Ticket> findByTenantIdAndId(String tenantId,String id);
    Optional<Ticket> findByTenantIdAndExternalId(String tenantId,String externalId);
    List<Ticket> findAllByTenantIdOrderById(String tenantId);
}
