package com.acsousa.gerenciador_de_rotinas.domain.financialentry.controllers;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.FinancialEntryStatus;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.enums.OperationType;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryCreateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryResponseRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.records.FinancialEntryUpdateRecord;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.services.FinancialEntryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@WebMvcTest(FinancialEntryController.class)
@DisplayName("Testes de Controller - FinancialEntryController")
public class FinancialEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FinancialEntryService financialEntryService;

    private FinancialEntryResponseRecord sampleResponseRecord(Long id, FinancialEntryStatus status) {
        return new FinancialEntryResponseRecord(
                id,
                OperationType.CREDIT,
                "Crédito",
                1L,
                "Conta Corrente Principal",
                1L,
                "Bruce Wayne",
                1L,
                "PIX",
                1L,
                "Doação",
                1L,
                "Doação Espontânea",
                1L,
                "Projeto Acolher",
                new BigDecimal("250.00"),
                LocalDate.now(),
                LocalDate.now(),
                "DOC-12345",
                "Doação recebida para campanha",
                status,
                status.getDescription(),
                Instant.now(),
                Instant.now(),
                1L
        );
    }

    @Test
    @DisplayName("Deve retornar HTTP 201 com Location e corpo quando cadastrar lançamento válido")
    void shouldReturnCreatedWhenCreateFinancialEntryIsValid() throws Exception {
        // given
        FinancialEntryCreateRecord createRecord = new FinancialEntryCreateRecord(
                OperationType.CREDIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                1L,
                new BigDecimal("250.00"),
                LocalDate.now(),
                LocalDate.now(),
                "DOC-12345",
                "Doação recebida para campanha",
                1L
        );
        FinancialEntryResponseRecord responseRecord = sampleResponseRecord(1L, FinancialEntryStatus.CONFIRMED);
        when(financialEntryService.create(any(FinancialEntryCreateRecord.class))).thenReturn(responseRecord);

        // when & then
        mockMvc.perform(post("/api/v1/financial-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRecord)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.amount").value(250.00))
                .andExpect(jsonPath("$.operationType").value("CREDIT"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 422 quando criar lançamento com campos obrigatórios nulos")
    void shouldReturnUnprocessableEntityWhenCreateFinancialEntryHasNullFields() throws Exception {
        // given - record with null amount and missing mandatory fields
        FinancialEntryCreateRecord invalidRecord = new FinancialEntryCreateRecord(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "   ",
                1L
        );

        // when & then
        mockMvc.perform(post("/api/v1/financial-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRecord)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Validation exception"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 200 quando atualizar lançamento com sucesso")
    void shouldReturnOkWhenUpdateFinancialEntryIsValid() throws Exception {
        // given
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT,
                1L,
                1L,
                1L,
                1L,
                1L,
                1L,
                new BigDecimal("300.00"),
                LocalDate.now(),
                LocalDate.now(),
                "DOC-12345-REV",
                "Descrição atualizada",
                1L
        );
        FinancialEntryResponseRecord updated = sampleResponseRecord(1L, FinancialEntryStatus.CONFIRMED);
        when(financialEntryService.update(eq(1L), any(FinancialEntryUpdateRecord.class))).thenReturn(updated);

        // when & then
        mockMvc.perform(put("/api/v1/financial-entries/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRecord)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("Deve retornar HTTP 404 quando atualizar lançamento inexistente")
    void shouldReturnNotFoundWhenUpdateFinancialEntryNotFound() throws Exception {
        // given
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT,
                1L, 1L, 1L, 1L, 1L, 1L,
                new BigDecimal("300.00"),
                LocalDate.now(), LocalDate.now(),
                "DOC-999", "Descrição", 1L
        );
        when(financialEntryService.update(eq(999L), any(FinancialEntryUpdateRecord.class)))
                .thenThrow(new ResourceNotFoundException("Lançamento financeiro não encontrado com id 999"));

        // when & then
        mockMvc.perform(put("/api/v1/financial-entries/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRecord)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 422 quando tentar atualizar lançamento já cancelado")
    void shouldReturnUnprocessableEntityWhenUpdateCancelledFinancialEntry() throws Exception {
        // given
        FinancialEntryUpdateRecord updateRecord = new FinancialEntryUpdateRecord(
                OperationType.CREDIT,
                1L, 1L, 1L, 1L, 1L, 1L,
                new BigDecimal("300.00"),
                LocalDate.now(), LocalDate.now(),
                "DOC-12345", "Descrição", 1L
        );
        when(financialEntryService.update(eq(1L), any(FinancialEntryUpdateRecord.class)))
                .thenThrow(new BusinessValidationException("Lançamentos cancelados não podem ser editados."));

        // when & then
        mockMvc.perform(put("/api/v1/financial-entries/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRecord)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Lançamentos cancelados não podem ser editados."));
    }

    @Test
    @DisplayName("Deve retornar HTTP 200 quando cancelar lançamento financeiro com sucesso")
    void shouldReturnOkWhenCancelFinancialEntryIsValid() throws Exception {
        // given
        FinancialEntryResponseRecord cancelledRecord = sampleResponseRecord(1L, FinancialEntryStatus.CANCELLED);
        when(financialEntryService.cancel(eq(1L), any())).thenReturn(cancelledRecord);

        // when & then
        mockMvc.perform(patch("/api/v1/financial-entries/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 404 quando cancelar lançamento inexistente")
    void shouldReturnNotFoundWhenCancelFinancialEntryNotFound() throws Exception {
        // given
        when(financialEntryService.cancel(eq(999L), any()))
                .thenThrow(new ResourceNotFoundException("Lançamento financeiro não encontrado com id 999"));

        // when & then
        mockMvc.perform(patch("/api/v1/financial-entries/999/cancel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 200 ao buscar lançamento por ID existente")
    void shouldReturnOkWhenFindByIdExists() throws Exception {
        // given
        FinancialEntryResponseRecord record = sampleResponseRecord(1L, FinancialEntryStatus.CONFIRMED);
        when(financialEntryService.findById(1L)).thenReturn(record);

        // when & then
        mockMvc.perform(get("/api/v1/financial-entries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.description").value("Doação recebida para campanha"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 404 ao buscar lançamento por ID inexistente")
    void shouldReturnNotFoundWhenFindByIdDoesNotExist() throws Exception {
        // given
        when(financialEntryService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Lançamento financeiro não encontrado com id 999"));

        // when & then
        mockMvc.perform(get("/api/v1/financial-entries/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 200 e página de lançamentos na listagem")
    void shouldReturnOkWhenFindAllWithFilters() throws Exception {
        // given
        FinancialEntryResponseRecord record = sampleResponseRecord(1L, FinancialEntryStatus.CONFIRMED);
        PageImpl<FinancialEntryResponseRecord> page = new PageImpl<>(List.of(record), PageRequest.of(0, 10), 1);
        when(financialEntryService.findAll(any(), any())).thenReturn(page);

        // when & then
        mockMvc.perform(get("/api/v1/financial-entries")
                        .param("page", "0")
                        .param("size", "10")
                        .param("operationType", "CREDIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
