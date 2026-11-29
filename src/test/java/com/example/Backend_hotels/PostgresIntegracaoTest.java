package com.example.Backend_hotels;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.Backend_hotels.dto.hotel.HotelRequestDTO;
import com.example.Backend_hotels.dto.hotel.HotelResponseDTO;
import com.example.Backend_hotels.dto.room.RoomRequestDTO;
import com.example.Backend_hotels.dto.room.RoomResponseDTO;
import com.example.Backend_hotels.service.HotelService;
import com.example.Backend_hotels.service.RoomService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Roda a aplicação contra um PostgreSQL de verdade, em container, em vez do H2.
 * Confere que o esquema gerado pelo Hibernate e as consultas funcionam no banco de produção.
 *
 * Sem Docker disponível, a classe é pulada (não falha). No CI do GitHub Actions, roda.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect"
})
// Cada teste roda numa transação desfeita no fim, como a sessão aberta de uma requisição web.
@Transactional
class PostgresIntegracaoTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private HotelService hoteis;

    @Autowired
    private RoomService quartos;

    private HotelResponseDTO criarHotel(String nome, String cidade) {
        HotelRequestDTO dto = new HotelRequestDTO();
        dto.setName(nome);
        dto.setCity(cidade);
        dto.setPricePerNight(250.0);
        dto.setAddress("Rua A, 10");
        dto.setAmenities(List.of("Wi-Fi", "Café da manhã"));
        return hoteis.create(dto);
    }

    private RoomResponseDTO criarQuarto(Long hotelId, int numero) {
        RoomRequestDTO dto = new RoomRequestDTO();
        dto.setHotelId(hotelId);
        dto.setRoomNumber(numero);
        dto.setType("Standard");
        dto.setBeds(2);
        dto.setCapacity(2);
        dto.setPrice(300.0);
        dto.setAvailability(true);
        return quartos.createRoom(dto);
    }

    @Test
    void salvaHotelComComodidadesEImagensNoPostgres() {
        HotelResponseDTO hotel = criarHotel("Hotel Postgres", "Maringá");
        hoteis.addImage(hotel.getId(), "https://exemplo.test/fachada.jpg");

        HotelResponseDTO lido = hoteis.findById(hotel.getId());

        assertThat(lido.getAmenities()).containsExactlyInAnyOrder("Wi-Fi", "Café da manhã");
        assertThat(lido.getImages()).containsExactly("https://exemplo.test/fachada.jpg");
        assertThat(lido.getRating().getLabel()).isEqualTo("Novo");
    }

    @Test
    void buscaPorCidadeIgnoraMaiusculasNoPostgres() {
        criarHotel("Hotel Cascavel", "Cascavel");

        Page<HotelResponseDTO> pagina = hoteis.findByCity("cascavel", PageRequest.of(0, 10));

        assertThat(pagina.getContent())
                .extracting(HotelResponseDTO::getName)
                .contains("Hotel Cascavel");
    }

    @Test
    void paginaOsQuartosDoHotelNoPostgres() {
        HotelResponseDTO hotel = criarHotel("Hotel com quartos", "Londrina");
        criarQuarto(hotel.getId(), 101);
        criarQuarto(hotel.getId(), 102);
        criarQuarto(hotel.getId(), 103);

        Page<RoomResponseDTO> primeira = quartos.findByHotelId(hotel.getId(), PageRequest.of(0, 2));

        assertThat(primeira.getTotalElements()).isEqualTo(3);
        assertThat(primeira.getContent()).hasSize(2);
        assertThat(primeira.getContent()).allSatisfy(q -> assertThat(q.getHotelId()).isEqualTo(hotel.getId()));
    }
}
