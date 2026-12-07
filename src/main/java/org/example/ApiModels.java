package org.example;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

record CreateTicketRequest(@NotBlank String externalId, @Positive long serviceId, @NotBlank String description,
                           @NotBlank @jakarta.validation.constraints.Pattern(regexp="new") String status, @NotBlank String note) {}
record CloseRequest(@NotBlank @jakarta.validation.constraints.Pattern(regexp="closed") String status) {}
record AddNoteRequest(@NotBlank @Size(max=4000) String text) {}
record NoteResponse(String id,String text,Instant date) {}
record TicketResponse(String id,String externalId,long serviceId,String description,String status,List<NoteResponse> notes) {}
record TicketSummary(String externalId,long serviceId,String description,String status) {}
record ApiError(String code,String message,String requestId) {}
