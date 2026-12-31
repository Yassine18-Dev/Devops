package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeControllerTest {

    private IEquipeService service;
    private EquipeController controller;

    @BeforeEach
    void setUp() {
        service = mock(IEquipeService.class);
        controller = new EquipeController(service);
    }

    private EquipeDTO createDto(Long id) {
        return new EquipeDTO(id, "DevOps", "Cloud");
    }

    @Test
    void addEquipeSuccess() {
        when(service.addEquipe(any(Equipe.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Equipe result = controller.addEquipe(createDto(null));

        assertNotNull(result);
        assertEquals("DevOps", result.getNom());
        assertEquals("Cloud", result.getSpecialite());

        verify(service).addEquipe(same(result));
    }

    @Test
    void updateEquipeSuccess() {
        Equipe existing = new Equipe();

        when(service.getEquipeById(1L))
            .thenReturn(existing);

        when(service.updateEquipe(same(existing)))
            .thenReturn(existing);

        Equipe result = controller.updateEquipe(createDto(1L));

        assertSame(existing, result);
        assertEquals("DevOps", result.getNom());
        assertEquals("Cloud", result.getSpecialite());

        verify(service).updateEquipe(same(existing));
    }

    @Test
    void updateWithoutIdReturnsBadRequest() {
        EquipeDTO dto = createDto(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateEquipe(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                     exception.getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void updateUnknownIdReturnsNotFound() {
        EquipeDTO dto = createDto(99L);

        when(service.getEquipeById(99L)).thenReturn(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateEquipe(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND,
                     exception.getStatusCode());

        verify(service).getEquipeById(99L);
        verify(service, never()).updateEquipe(any());
    }

    @Test
    void deleteEquipeSuccess() {
        controller.deleteEquipe(1L);
        verify(service).deleteEquipe(1L);
    }

    @Test
    void getEquipeByIdSuccess() {
        Equipe entity = new Equipe();

        when(service.getEquipeById(1L))
            .thenReturn(entity);

        assertSame(entity, controller.getEquipeById(1L));
        verify(service).getEquipeById(1L);
    }

    @Test
    void getAllSuccess() {
        List<Equipe> list = List.of(new Equipe());

        when(service.getAllEquipes()).thenReturn(list);

        assertSame(list, controller.getAllEquipes());
        verify(service).getAllEquipes();
    }

    @Test
    void getEquipesByEntreprise() {
        List<Equipe> list = List.of(new Equipe());
        when(service.getEquipesByEntreprise(1L)).thenReturn(list);

        assertSame(list, controller.getEquipesByEntreprise(1L));
        verify(service).getEquipesByEntreprise(1L);
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe equipe = new Equipe();
        when(service.assignEquipeToEntreprise(1L, 2L))
            .thenReturn(equipe);

        assertSame(equipe,
            controller.assignEquipeToEntreprise(1L, 2L));

        verify(service).assignEquipeToEntreprise(1L, 2L);
    }

    @Test
    void assignEquipeToProjet() {
        Equipe equipe = new Equipe();
        when(service.assignEquipeToProjet(1L, 2L))
            .thenReturn(equipe);

        assertSame(equipe,
            controller.assignEquipeToProjet(1L, 2L));

        verify(service).assignEquipeToProjet(1L, 2L);
    }

}
