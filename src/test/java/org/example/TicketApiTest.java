package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc
class TicketApiTest {
    @Autowired MockMvc mvc;
    @Autowired TicketRepository tickets;
    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor tenantA;
    @BeforeEach void setup() { tickets.deleteAll(); tenantA=jwt().jwt(j->j.claim("tenant_id","tenant-a")); }

    @Test void createsAndReturnsIdempotentTicketAndScopesByTenant() throws Exception {
        String body="""
                {"externalId":"client-1","serviceId":42,"description":"No connection","status":"new","note":"Opened"}
                """;
        mvc.perform(post("/api/v1/troubleTicket").with(tenantA).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("acknowledged")).andExpect(jsonPath("$.notes[0].text").value("Opened"));
        mvc.perform(post("/api/v1/troubleTicket").with(tenantA).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/troubleTicket").with(jwt().jwt(j->j.claim("tenant_id","tenant-b"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$",org.hamcrest.Matchers.hasSize(0)));
    }

    @Test void rejectsUnsupportedStatusAndRequiresAuthentication() throws Exception {
        mvc.perform(post("/api/v1/troubleTicket").with(tenantA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"externalId\":\"x\",\"serviceId\":1,\"description\":\"d\",\"status\":\"closed\",\"note\":\"n\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/troubleTicket")).andExpect(status().isUnauthorized());
    }

    @Test void closesTicketAndAddsNoteWithoutCrossTenantAccess() throws Exception {
        Ticket t=new Ticket("tenant-a","x",1,"desc"); tickets.save(t);
        mvc.perform(patch("/api/v1/troubleTicket/{id}",t.id).with(tenantA).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"closed\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("closed"));
        mvc.perform(post("/api/v1/troubleTicket/{id}/note",t.id).with(tenantA).contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"note\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.text").value("note"));
        mvc.perform(get("/api/v1/troubleTicket/{id}",t.id).with(jwt().jwt(j->j.claim("tenant_id","tenant-b"))))
                .andExpect(status().isNotFound());
    }
}
