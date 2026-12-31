package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetControllerTest {

    private IProjetService service;
    private ProjetController controller;

    @BeforeEach
    void setUp() {
        service = mock(IProjetService.class);
        controller = new ProjetController(service);
    }

    private ProjetDTO createDto(Long id) {
        return new ProjetDTO(id, "Gestion des projets");
    }

    @Test
    void addProjetSuccess() {
        when(service.addProjet(any(Projet.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Projet result = controller.addProjet(createDto(null));

        assertNotNull(result);
        assertEquals("Gestion des projets", result.getSujet());

        verify(service).addProjet(same(result));
    }

    @Test
    void updateProjetSuccess() {
        Projet existing = new Projet();

        when(service.getProjetById(1L))
            .thenReturn(existing);

        when(service.updateProjet(same(existing)))
            .thenReturn(existing);

        Projet result = controller.updateProjet(createDto(1L));

        assertSame(existing, result);
        assertEquals("Gestion des projets", result.getSujet());

        verify(service).updateProjet(same(existing));
    }

    @Test
    void updateWithoutIdReturnsBadRequest() {
        ProjetDTO dto = createDto(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateProjet(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                     exception.getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void updateUnknownIdReturnsNotFound() {
        ProjetDTO dto = createDto(99L);

        when(service.getProjetById(99L)).thenReturn(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateProjet(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND,
                     exception.getStatusCode());

        verify(service).getProjetById(99L);
        verify(service, never()).updateProjet(any());
    }

    @Test
    void deleteProjetSuccess() {
        controller.deleteProjet(1L);
        verify(service).deleteProjet(1L);
    }

    @Test
    void getProjetByIdSuccess() {
        Projet entity = new Projet();

        when(service.getProjetById(1L))
            .thenReturn(entity);

        assertSame(entity, controller.getProjetById(1L));
        verify(service).getProjetById(1L);
    }

    @Test
    void getAllSuccess() {
        List<Projet> list = List.of(new Projet());

        when(service.getAllProjets()).thenReturn(list);

        assertSame(list, controller.getAllProjets());
        verify(service).getAllProjets();
    }

}
