
//// Novo
//package com.example.Backend_hotels.controller;
//import com.example.Backend_hotels.dto.room.RoomRequestDTO;
//import com.example.Backend_hotels.dto.room.RoomResponseDTO;
//import com.example.Backend_hotels.service.RoomService;
//import com.example.Backend_hotels.service.ImageService;
//import jakarta.validation.Valid;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//import java.util.List;
//import com.example.Backend_hotels.dto.room.RoomResponseDTO;
//
//@RestController
//@RequestMapping("/api/v1/rooms")
//@CrossOrigin(origins = "*")
//public class RoomController {
//
//    private final RoomService roomService;
//    private final ImageService imageService;
//
//    public RoomController(RoomService roomService,
//                          ImageService imageService) {
//        this.roomService = roomService;
//        this.imageService = imageService;
//    }
//
//    // ============================
//    // CRIAR ROOM
//    // ============================
//    @PostMapping(
//            consumes = "application/json",
//            produces = "application/json"
//    )
//    public ResponseEntity<RoomResponseDTO> createRoom(
//            @Valid @RequestBody RoomRequestDTO dto) {
//
//        RoomResponseDTO createdRoom = roomService.createRoom(dto);
//
//        return ResponseEntity
//                .status(HttpStatus.CREATED)
//                .body(createdRoom);
//    }
//
//    // ============================
//    // BUSCAR ROOM POR ID
//    // ============================
//    @GetMapping("/{id}")
//    public ResponseEntity<RoomResponseDTO> getRoomById(
//            @PathVariable Long id) {
//
//        return ResponseEntity.ok(roomService.findById(id));
//    }
//
//    // ============================
//    // ATUALIZAR ROOM
//    // ============================
//    @PutMapping("/{id}")
//    public ResponseEntity<RoomResponseDTO> updateRoom(
//            @PathVariable Long id,
//            @Valid @RequestBody RoomRequestDTO dto) {
//
//        return ResponseEntity.ok(roomService.update(id, dto));
//    }
//
//    // ============================
//    // DELETAR ROOM
//    // ============================
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
//
//        roomService.delete(id);
//        return ResponseEntity.noContent().build();
//    }
//
//    // ============================
//    // UPLOAD IMAGEM DA ROOM
//    // ============================
//    @PostMapping("/{id}/images")
//    public ResponseEntity<String> uploadRoomImage(
//            @PathVariable Long id,
//            @RequestParam("file") MultipartFile file) {
//
//        String imageUrl = imageService.uploadImage(file, "hotels/rooms/" + id);
//        return ResponseEntity.ok(imageUrl);
//    }
//
//    // ============================
//// LISTAR QUARTOS DO HOTEL
//// ============================
//    @GetMapping("/{hotelId}/rooms")
//    public ResponseEntity<List<RoomResponseDTO>> getRoomsByHotel(
//            @PathVariable Long hotelId) {
//
//        return ResponseEntity.ok(roomService.findByHotelId(hotelId));
//    }
//}

// Novo 26/04/2026

package com.example.Backend_hotels.controller;

import com.example.Backend_hotels.dto.room.RoomRequestDTO;
import com.example.Backend_hotels.dto.room.RoomResponseDTO;
import com.example.Backend_hotels.service.RoomService;
import com.example.Backend_hotels.service.ImageService;

import jakarta.validation.Valid;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;
    private final ImageService imageService;

    public RoomController(RoomService roomService,
                          ImageService imageService) {
        this.roomService = roomService;
        this.imageService = imageService;
    }

    // ============================
    // CRIAR ROOM
    // ============================
    @PostMapping
    public ResponseEntity<RoomResponseDTO> createRoom(
            @Valid @RequestBody RoomRequestDTO dto) {

        RoomResponseDTO createdRoom = roomService.createRoom(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdRoom);
    }

    // ============================
    // BUSCAR ROOM POR ID
    // ============================
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> getRoomById(
            @PathVariable Long id) {

        return ResponseEntity.ok(roomService.findById(id));
    }

    // ============================
    // ATUALIZAR ROOM
    // ============================
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequestDTO dto) {

        return ResponseEntity.ok(roomService.update(id, dto));
    }

    // ============================
    // DELETAR ROOM
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {

        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ============================
    // UPLOAD IMAGEM DO QUARTO
    // ============================
    @PostMapping("/{id}/images")
    public ResponseEntity<String> uploadRoomImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        String imageUrl = imageService.uploadImage(file, "hotels/rooms/" + id);

        // 👉 se quiser salvar no banco, precisa de método no RoomService
         roomService.addImage(id, imageUrl);

        return ResponseEntity.ok(imageUrl);
    }

    // ============================
    // LISTAR QUARTOS POR HOTEL
    // ============================
    // Sem o parâmetro page, devolve a lista completa (formato usado pelo painel).
    // Com page, devolve uma página do Spring Data: ?page=0&size=20 (size no máximo 100).
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<?> getRoomsByHotel(
            @PathVariable Long hotelId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false, defaultValue = "20") int size) {

        if (page == null) {
            return ResponseEntity.ok(roomService.findByHotelId(hotelId));
        }

        int tamanho = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), tamanho, Sort.by("id"));
        return ResponseEntity.ok(roomService.findByHotelId(hotelId, pageable));
    }
}