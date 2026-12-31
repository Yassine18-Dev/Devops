package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetDetailleControllerTest {

    private IProjetDetailleService service;
    private ProjetDetailleController controller;

    @BeforeEach
    void setUp() {
        service = mock(IProjetDetailleService.class);
        controller = new ProjetDetailleController(service);
    }

    private ProjetDetailleDTO createDto(Long id) {
        return new ProjetDetailleDTO(id, "CI/CD", "Docker", 1500.0, LocalDate.of(2026, 1, 10));
    }

    @Test
    void addProjetDetailleSuccess() {
        when(service.addProjetDetaille(any(ProjetDetaille.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ProjetDetaille result = controller.addProjetDetaille(createDto(null));

        assertNotNull(result);
        assertEquals("CI/CD", result.getDescription());
        assertEquals("Docker", result.getTechnologie());
        assertEquals(1500.0, result.getCoutProvisoire());
        assertEquals(LocalDate.of(2026, 1, 10), result.getDateDebut());

        verify(service).addProjetDetaille(same(result));
    }

    @Test
    void updateProjetDetailleSuccess() {
        ProjetDetaille existing = new ProjetDetaille();

        when(service.getProjetDetailleById(1L))
            .thenReturn(existing);

        when(service.updateProjetDetaille(same(existing)))
            .thenReturn(existing);

        ProjetDetaille result = controller.updateProjetDetaille(createDto(1L));

        assertSame(existing, result);
        assertEquals("CI/CD", result.getDescription());
        assertEquals("Docker", result.getTechnologie());
        assertEquals(1500.0, result.getCoutProvisoire());
        assertEquals(LocalDate.of(2026, 1, 10), result.getDateDebut());

        verify(service).updateProjetDetaille(same(existing));
    }

    @Test
    void updateWithoutIdReturnsBadRequest() {
        ProjetDetailleDTO dto = createDto(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateProjetDetaille(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                     exception.getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void updateUnknownIdReturnsNotFound() {
        ProjetDetailleDTO dto = createDto(99L);

        when(service.getProjetDetailleById(99L)).thenReturn(null);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.updateProjetDetaille(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND,
                     exception.getStatusCode());

        verify(service).getProjetDetailleById(99L);
        verify(service, never()).updateProjetDetaille(any());
    }

    @Test
    void deleteProjetDetailleSuccess() {
        controller.deleteProjetDetaille(1L);
        verify(service).deleteProjetDetaille(1L);
    }

    @Test
    void getProjetDetailleByIdSuccess() {
        ProjetDetaille entity = new ProjetDetaille();

        when(service.getProjetDetailleById(1L))
            .thenReturn(entity);

        assertSame(entity, controller.getProjetDetailleById(1L));
        verify(service).getProjetDetailleById(1L);
    }

    @Test
    void getAllSuccess() {
        List<ProjetDetaille> list = List.of(new ProjetDetaille());

        when(service.getAllProjetsDetailles()).thenReturn(list);

        assertSame(list, controller.getAllProjetsDetailles());
        verify(service).getAllProjetsDetailles();
    }

    @Test
    void getProjetDetaillesByProjet() {
        List<ProjetDetaille> list =
            List.of(new ProjetDetaille());

        when(service.getProjetDetaillesByProjet(1L))
            .thenReturn(list);

        assertSame(list,
            controller.getProjetDetaillesByProjet(1L));

        verify(service).getProjetDetaillesByProjet(1L);
    }

    @Test
    void assignProjetDetailleToProjet() {
        ProjetDetaille detail = new ProjetDetaille();

        when(service.assignProjetDetailleToProjet(1L, 2L))
            .thenReturn(detail);

        assertSame(detail,
            controller.assignProjetDetailleToProjet(1L, 2L));

        verify(service).assignProjetDetailleToProjet(1L, 2L);
    }

}
