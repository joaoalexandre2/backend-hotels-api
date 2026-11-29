package com.example.Backend_hotels.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.Backend_hotels.dto.room.RoomResponseDTO;
import com.example.Backend_hotels.exception.GlobalExceptionHandler;
import com.example.Backend_hotels.exception.ResourceNotFoundException;
import com.example.Backend_hotels.service.ImageService;
import com.example.Backend_hotels.service.RoomService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Testa o RoomController isolado do contexto de segurança: validação,
 * status HTTP, upload e tratamento de erros.
 */
class RoomControllerTest {

    private RoomService servico;
    private ImageService imagens;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        servico = mock(RoomService.class);
        imagens = mock(ImageService.class);
        mvc = MockMvcBuilders
                .standaloneSetup(new RoomController(servico, imagens))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final String QUARTO_VALIDO = """
            {
              "roomNumber": 101,
              "type": "Standard",
              "beds": 2,
              "capacity": 2,
              "price": 300.0,
              "availability": true,
              "hotelId": 1
            }
            """;

    private RoomResponseDTO respostaDoQuarto(Long id) {
        return new RoomResponseDTO(id, 101, "Standard", 2, 2, 300.0, true, 1L, List.of());
    }

    @Test
    void criarQuartoValidoRetorna201() throws Exception {
        when(servico.createRoom(any())).thenReturn(respostaDoQuarto(10L));

        mvc.perform(post("/api/v1/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QUARTO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.hotelId").value(1));
    }

    @Test
    void criarQuartoSemTipoRetorna400() throws Exception {
        String semTipo = QUARTO_VALIDO.replace("\"type\": \"Standard\",", "");

        mvc.perform(post("/api/v1/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(semTipo))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarQuartoInexistenteRetorna404() throws Exception {
        when(servico.findById(anyLong()))
                .thenThrow(new ResourceNotFoundException("Quarto não encontrado"));

        mvc.perform(get("/api/v1/rooms/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listarQuartosDoHotelDevolveLista() throws Exception {
        when(servico.findByHotelId(1L)).thenReturn(List.of(respostaDoQuarto(10L)));

        mvc.perform(get("/api/v1/rooms/hotel/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].hotelId").value(1));
    }

    @Test
    void comPaginaDevolveUmaPaginaDoSpringData() throws Exception {
        when(servico.findByHotelId(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(respostaDoQuarto(10L)), PageRequest.of(0, 20), 1));

        mvc.perform(get("/api/v1/rooms/hotel/1").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void tamanhoDePaginaEhLimitadoACem() throws Exception {
        when(servico.findByHotelId(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 100), 0));

        mvc.perform(get("/api/v1/rooms/hotel/1").param("page", "0").param("size", "500"))
                .andExpect(status().isOk());

        verify(servico).findByHotelId(eq(1L), argThat(p -> p.getPageSize() == 100));
    }

    @Test
    void excluirQuartoRetorna204() throws Exception {
        mvc.perform(delete("/api/v1/rooms/3"))
                .andExpect(status().isNoContent());

        verify(servico).delete(3L);
    }

    @Test
    void enviarImagemSalvaAUrlNoQuarto() throws Exception {
        when(imagens.uploadImage(any(), eq("hotels/rooms/7")))
                .thenReturn("https://exemplo.test/quarto.jpg");
        MockMultipartFile arquivo =
                new MockMultipartFile("file", "quarto.jpg", "image/jpeg", new byte[] {1, 2, 3});

        mvc.perform(multipart("/api/v1/rooms/7/images").file(arquivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("https://exemplo.test/quarto.jpg"));

        verify(servico).addImage(7L, "https://exemplo.test/quarto.jpg");
    }
}
