package com.example.Backend_hotels.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.Backend_hotels.domain.Hotel;
import com.example.Backend_hotels.dto.hotel.HotelRequestDTO;
import com.example.Backend_hotels.dto.hotel.HotelResponseDTO;
import com.example.Backend_hotels.exception.ResourceNotFoundException;
import com.example.Backend_hotels.repository.HotelRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class HotelServiceTest {

    private HotelRepository repositorio;
    private HotelService servico;

    @BeforeEach
    void preparar() {
        repositorio = mock(HotelRepository.class);
        servico = new HotelService(repositorio);
    }

    private HotelRequestDTO dtoValido() {
        HotelRequestDTO dto = new HotelRequestDTO();
        dto.setName("Hotel Sol");
        dto.setCity("Curitiba");
        dto.setPricePerNight(250.0);
        dto.setAddress("Rua A, 10");
        dto.setDescription("Descrição");
        dto.setDescriptionHome("Resumo");
        dto.setImage("https://exemplo.test/capa.jpg");
        dto.setAmenities(List.of("Wi-Fi"));
        return dto;
    }

    private Hotel hotelSalvo(Long id) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setName("Hotel Sol");
        hotel.setCity("Curitiba");
        hotel.setPricePerNight(250.0);
        hotel.setImages(new ArrayList<>());
        return hotel;
    }

    @Test
    void criarCopiaOsCamposEAplicaAvaliacaoInicial() {
        when(repositorio.save(any(Hotel.class))).thenAnswer(chamada -> {
            Hotel hotel = chamada.getArgument(0);
            hotel.setId(1L);
            return hotel;
        });

        HotelResponseDTO resposta = servico.create(dtoValido());

        assertThat(resposta.getId()).isEqualTo(1L);
        assertThat(resposta.getName()).isEqualTo("Hotel Sol");
        assertThat(resposta.getCity()).isEqualTo("Curitiba");
        assertThat(resposta.getRating()).isNotNull();
        assertThat(resposta.getRating().getLabel()).isEqualTo("Novo");
        assertThat(resposta.getRating().getReviews()).isZero();
    }

    @Test
    void buscarPorIdInexistenteLancaNaoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void buscarPorIdExistenteDevolveOsDados() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(hotelSalvo(1L)));

        HotelResponseDTO resposta = servico.findById(1L);

        assertThat(resposta.getId()).isEqualTo(1L);
        assertThat(resposta.getCity()).isEqualTo("Curitiba");
    }

    @Test
    void atualizarInexistenteLancaNaoEncontrado() {
        when(repositorio.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.update(7L, dtoValido()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void excluirInexistenteLancaNaoEncontradoESemRemover() {
        when(repositorio.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.delete(7L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repositorio, org.mockito.Mockito.never()).delete(any(Hotel.class));
    }

    @Test
    void adicionarImagemInexistenteLancaNaoEncontrado() {
        // Regressão: antes lançava RuntimeException, que virava erro 500 em vez de 404.
        when(repositorio.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.addImage(5L, "https://exemplo.test/a.jpg"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void adicionarImagemAcrescentaAUrlNaLista() {
        Hotel hotel = hotelSalvo(2L);
        when(repositorio.findById(2L)).thenReturn(Optional.of(hotel));

        servico.addImage(2L, "https://exemplo.test/a.jpg");

        assertThat(hotel.getImages()).containsExactly("https://exemplo.test/a.jpg");
        verify(repositorio).save(hotel);
    }

    @Test
    void removerImagemTiraApenasAUrlInformada() {
        Hotel hotel = hotelSalvo(3L);
        hotel.setImages(new ArrayList<>(List.of("a.jpg", "b.jpg")));
        when(repositorio.findById(3L)).thenReturn(Optional.of(hotel));

        servico.removeImage(3L, "a.jpg");

        assertThat(hotel.getImages()).containsExactly("b.jpg");
    }

    @Test
    void buscarPorCidadeUsaFiltroSemDiferenciarMaiusculas() {
        PageRequest paginacao = PageRequest.of(0, 5);
        when(repositorio.findByCityIgnoreCase("curitiba", paginacao))
                .thenReturn(new PageImpl<>(List.of(hotelSalvo(1L))));

        var pagina = servico.findByCity("curitiba", paginacao);

        assertThat(pagina.getContent()).hasSize(1);
        assertThat(pagina.getContent().get(0).getCity()).isEqualTo("Curitiba");
    }
}
