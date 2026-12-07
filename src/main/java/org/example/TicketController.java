package org.example;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/troubleTicket")
class TicketController {
    private final TicketRepository tickets;
    TicketController(TicketRepository tickets) { this.tickets=tickets; }
    @PostMapping
    @Transactional
    ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request, @AuthenticationPrincipal Jwt jwt) {
        String tenant=tenant(jwt);
        var existing=tickets.findByTenantIdAndExternalId(tenant,request.externalId());
        if(existing.isPresent()) return ResponseEntity.ok().location(location(existing.get().id)).body(view(existing.get()));
        Ticket t=new Ticket(tenant,request.externalId(),request.serviceId(),request.description()); t.addNote(request.note());
        t=tickets.saveAndFlush(t);
        return ResponseEntity.created(location(t.id)).body(view(t));
    }
    @GetMapping
    List<TicketSummary> list(@AuthenticationPrincipal Jwt jwt) {
        return tickets.findAllByTenantIdOrderById(tenant(jwt)).stream().map(t->new TicketSummary(t.externalId,t.serviceId,t.description,status(t.status))).toList();
    }
    @GetMapping("/{id}")
    TicketResponse get(@PathVariable("id") String id,@AuthenticationPrincipal Jwt jwt) { return view(find(tenant(jwt),id)); }
    @PatchMapping("/{id}") @Transactional
    TicketResponse close(@PathVariable("id") String id,@Valid @RequestBody CloseRequest request,@AuthenticationPrincipal Jwt jwt) {
        Ticket t=find(tenant(jwt),id); t.status=Status.closed; return view(t);
    }
    @PostMapping("/{id}/note") @Transactional
    ResponseEntity<NoteResponse> addNote(@PathVariable("id") String id,@Valid @RequestBody AddNoteRequest request,@AuthenticationPrincipal Jwt jwt) {
        TicketNote note=find(tenant(jwt),id).addNote(request.text()); tickets.flush();
        return ResponseEntity.status(HttpStatus.CREATED).body(noteView(note));
    }
    private Ticket find(String tenant,String id) { return tickets.findByTenantIdAndId(tenant,id).orElseThrow(()->new ApiException("TROUBLE_TICKET_NOT_FOUND","Zgłoszenie nie istnieje albo nie jest widoczne w tenant scope użytkownika.")); }
    private String tenant(Jwt jwt) {
        Object value=jwt.getClaims().get("tenant_id");
        if(value==null || value.toString().isBlank()) throw new ApiException("FORBIDDEN","Token nie zawiera tenant_id.");
        return value.toString();
    }
    private URI location(String id) { return URI.create("/api/v1/troubleTicket/"+id); }
    private TicketResponse view(Ticket t) { return new TicketResponse(t.id,t.externalId,t.serviceId,t.description,status(t.status),t.notes.stream().map(this::noteView).toList()); }
    private NoteResponse noteView(TicketNote n) { return new NoteResponse(n.id,n.text,n.createdAt); }
    private String status(Status status) { return status==Status.new_ ? "new" : status.name(); }
}
