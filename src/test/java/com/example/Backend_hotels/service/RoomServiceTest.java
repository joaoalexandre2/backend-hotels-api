package com.example.Backend_hotels.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.Backend_hotels.domain.Hotel;
import com.example.Backend_hotels.domain.Room;
import com.example.Backend_hotels.dto.room.RoomRequestDTO;
import com.example.Backend_hotels.dto.room.RoomResponseDTO;
import com.example.Backend_hotels.exception.ResourceNotFoundException;
import com.example.Backend_hotels.repository.HotelRepository;
import com.example.Backend_hotels.repository.RoomRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RoomServiceTest {

    private RoomRepository quartos;
    private HotelRepository hoteis;
    private RoomService servico;

    @BeforeEach
    void preparar() {
        quartos = mock(RoomRepository.class);
        hoteis = mock(HotelRepository.class);
        servico = new RoomService(quartos, hoteis);
    }

    private RoomRequestDTO dtoDoQuarto(Long hotelId) {
        RoomRequestDTO dto = new RoomRequestDTO();
        dto.setHotelId(hotelId);
        dto.setRoomNumber(101);
        dto.setType("Standard");
        dto.setBeds(2);
        dto.setCapacity(2);
        dto.setPrice(300.0);
        dto.setAvailability(true);
        return dto;
    }

    private Hotel hotel(Long id) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName("Hotel Sol");
        return hotel;
    }

    private Room quarto(Long id, Hotel hotel) {
        Room room = new Room();
        room.setId(id);
        room.setHotel(hotel);
        room.setRoomNumber(101);
        room.setType("Standard");
        room.setBeds(2);
        room.setCapacity(2);
        room.setPrice(300.0);
        room.setAvailability(true);
        return room;
    }

    @Test
    void criarQuartoEmHotelInexistenteLancaNaoEncontrado() {
        when(hoteis.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.createRoom(dtoDoQuarto(9L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void buscarQuartoInexistenteLancaNaoEncontrado() {
        // Regressão: antes lançava RuntimeException, que virava erro 500 em vez de 404.
        when(quartos.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.findById(4L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void atualizarQuartoInexistenteLancaNaoEncontrado() {
        when(quartos.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.update(4L, dtoDoQuarto(1L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void excluirQuartoInexistenteLancaNaoEncontrado() {
        when(quartos.existsById(4L)).thenReturn(false);

        assertThatThrownBy(() -> servico.delete(4L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listarQuartosDoHotelDevolveDTOsComOHotelCorreto() {
        Hotel hotel = hotel(1L);
        when(quartos.findByHotelId(1L)).thenReturn(List.of(quarto(10L, hotel), quarto(11L, hotel)));

        List<RoomResponseDTO> lista = servico.findByHotelId(1L);

        assertThat(lista).hasSize(2);
        assertThat(lista).allSatisfy(dto -> assertThat(dto.getHotelId()).isEqualTo(1L));
        assertThat(lista.get(0).getId()).isEqualTo(10L);
        assertThat(lista.get(0).getImages()).isEmpty();
    }

    @Test
    void buscarQuartoExistenteDevolveOsDados() {
        when(quartos.findById(10L)).thenReturn(Optional.of(quarto(10L, hotel(1L))));

        RoomResponseDTO resposta = servico.findById(10L);

        assertThat(resposta.getRoomNumber()).isEqualTo(101);
        assertThat(resposta.getType()).isEqualTo("Standard");
        assertThat(resposta.getAvailability()).isTrue();
    }

    @Test
    void criarQuartoAssociaAoHotelEncontrado() {
        Hotel hotel = hotel(1L);
        when(hoteis.findById(1L)).thenReturn(Optional.of(hotel));
        when(quartos.save(any(Room.class))).thenAnswer(chamada -> {
            Room room = chamada.getArgument(0);
            room.setId(55L);
            return room;
        });

        RoomResponseDTO resposta = servico.createRoom(dtoDoQuarto(1L));

        assertThat(resposta.getId()).isEqualTo(55L);
        assertThat(resposta.getHotelId()).isEqualTo(1L);
    }
}
