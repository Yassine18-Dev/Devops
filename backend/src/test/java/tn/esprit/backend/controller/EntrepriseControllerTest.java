package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseControllerTest {

    private IEntrepriseService service;
    private EntrepriseController controller;

    @BeforeEach
    void setUp() {
        service = mock(IEntrepriseService.class);
        controller = new EntrepriseController(service);
    }

    private EntrepriseDTO createDto(Long id) {
        return new EntrepriseDTO(id, "ESPRIT", "Tunis");
    }

    @Test
    void addEntrepriseSuccess() {
        when(service.addEntreprise(any(Entreprise.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Entreprise result = controller.addEntreprise(createDto(null));

        assertNotNull(result);
        assertEquals("ESPRIT", result.getNom());
        assertEquals("Tunis", result.getAdresse());

        verify(service).addEntreprise(same(result));
    }

    @Test
    void updateEntrepriseSuccess() {
        Entreprise existing = new Entreprise();

        when(service.getEntrepriseById(1L))
            .thenReturn(existing);

        when(service.updateEntreprise(same(existing)))
            .thenReturn(existing);

        Entreprise result = controller.updateEntreprise(createDto(1L));

        assertSame(existing, result);
        assertEquals("ESPRIT", result.getNom());
        assertEquals("Tunis", result.getAdresse());

        verify(service).updateEntreprise(same(existing));
    }

    @Test
    void updateWithoutIdReturnsBadRequest() {
        EntrepriseDTO dto = createDto(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateEntreprise(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                     exception.getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void updateUnknownIdReturnsNotFound() {
        EntrepriseDTO dto = createDto(99L);

        when(service.getEntrepriseById(99L)).thenReturn(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateEntreprise(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND,
                     exception.getStatusCode());

        verify(service).getEntrepriseById(99L);
        verify(service, never()).updateEntreprise(any());
    }

    @Test
    void deleteEntrepriseSuccess() {
        controller.deleteEntreprise(1L);
        verify(service).deleteEntreprise(1L);
    }

    @Test
    void getEntrepriseByIdSuccess() {
        Entreprise entity = new Entreprise();

        when(service.getEntrepriseById(1L))
            .thenReturn(entity);

        assertSame(entity, controller.getEntrepriseById(1L));
        verify(service).getEntrepriseById(1L);
    }

    @Test
    void getAllSuccess() {
        List<Entreprise> list = List.of(new Entreprise());

        when(service.getAllEntreprises()).thenReturn(list);

        assertSame(list, controller.getAllEntreprises());
        verify(service).getAllEntreprises();
    }

}
