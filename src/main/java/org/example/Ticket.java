package org.example;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="trouble_tickets", uniqueConstraints=@UniqueConstraint(columnNames={"tenant_id", "external_id"}))
class Ticket {
    @Id @Column(length=40) String id;
    @Column(name="tenant_id", nullable=false) String tenantId;
    @Column(name="external_id", nullable=false) String externalId;
    @Column(name="service_id", nullable=false) long serviceId;
    @Column(nullable=false) String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Status status;
    @OneToMany(mappedBy="ticket", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.EAGER)
    @OrderBy("createdAt ASC") List<TicketNote> notes = new ArrayList<>();
    protected Ticket() {}
    Ticket(String tenant, String ext, long service, String desc) {
        id="TT-"+java.util.UUID.randomUUID(); tenantId=tenant; externalId=ext; serviceId=service; description=desc; status=Status.acknowledged;
    }
    TicketNote addNote(String text) { TicketNote n=new TicketNote(this,text); notes.add(n); return n; }
}

enum Status { new_, acknowledged, inProgress, resolved, closed, rejected }

@Entity
@Table(name="ticket_notes")
class TicketNote {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long pk;
    @Column(nullable=false, unique=true) String id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="ticket_id") Ticket ticket;
    @Column(nullable=false, length=4000) String text;
    @Column(name="created_at", nullable=false) Instant createdAt;
    protected TicketNote() {}
    TicketNote(Ticket ticket,String text) { this.ticket=ticket; this.text=text; this.id="NOTE-"+java.util.UUID.randomUUID(); this.createdAt=Instant.now(); }
}
