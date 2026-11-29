package com.example.Backend_hotels.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.Backend_hotels.dto.hotel.HotelResponseDTO;
import com.example.Backend_hotels.exception.GlobalExceptionHandler;
import com.example.Backend_hotels.exception.ResourceNotFoundException;
import com.example.Backend_hotels.service.HotelService;
import com.example.Backend_hotels.service.ImageService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Testa o controller isolado do contexto de segurança: foca em validação,
 * status HTTP e tratamento de erros. A autenticação tem testes próprios.
 */
class HotelControllerTest {

    private HotelService servico;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        servico = mock(HotelService.class);
        ImageService imagens = mock(ImageService.class);
        mvc = MockMvcBuilders
                .standaloneSetup(new HotelController(servico, imagens))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final String HOTEL_VALIDO = """
            {
              "name": "Hotel Sol",
              "city": "Curitiba",
              "pricePerNight": 250.0,
              "address": "Rua A, 10"
            }
            """;

    @Test
    void criarHotelValidoRetorna201() throws Exception {
        when(servico.create(any())).thenReturn(
                new HotelResponseDTO(1L, "Hotel Sol", "Curitiba", 250.0, "Rua A, 10",
                        null, null, null, List.of(), List.of(), null));

        mvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HOTEL_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Hotel Sol"));
    }

    @Test
    void criarHotelSemNomeRetorna400() throws Exception {
        String semNome = HOTEL_VALIDO.replace("\"name\": \"Hotel Sol\",", "");

        mvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(semNome))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criarHotelComPrecoNaoPositivoRetorna400() throws Exception {
        String precoZero = HOTEL_VALIDO.replace("250.0", "0");

        mvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(precoZero))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarHotelInexistenteRetorna404() throws Exception {
        when(servico.findById(anyLong()))
                .thenThrow(new ResourceNotFoundException("Hotel não encontrado com id: 99"));

        mvc.perform(get("/api/v1/hotels/99"))
                .andExpect(status().isNotFound());
    }
}
