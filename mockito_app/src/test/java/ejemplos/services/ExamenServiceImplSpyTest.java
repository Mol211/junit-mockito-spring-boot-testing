package ejemplos.services;

import ejemplos.Datos;
import ejemplos.models.Examen;
import ejemplos.repositories.ExamenRepository;
import ejemplos.repositories.ExamenRepositoryImpl;
import ejemplos.repositories.PreguntaRepository;
import ejemplos.repositories.PreguntaRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamenServiceImplSpyTest {
    //Given

    @Spy
    ExamenRepositoryImpl examenRepository;
    @Spy
    PreguntaRepositoryImpl preguntaRepository;
    @InjectMocks
    ExamenServiceImpl service;

    @Test
    void testSpy() {

        List<String> preguntas = Arrays.asList("aritmetica");
        doReturn(preguntas).when(preguntaRepository).findPreguntasPorExamenId(anyLong());
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(preguntas);

        Examen examen = service.findExamenPorNombreConPreguntas("Matematicas");
        assertEquals(1, examen.getId());
        assertEquals("Matematicas", examen.getNombre());
        assertEquals(1, examen.getPreguntas().size());
        assertTrue(examen.getPreguntas().contains("aritmetica"));
        verify(examenRepository).findAll();
        verify(preguntaRepository,atLeast(1)).findPreguntasPorExamenId(anyLong());

    }


    @Test
    void testOrdenInvocaciones() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
        service.findExamenPorNombreConPreguntas("Matematicas");
        service.findExamenPorNombreConPreguntas("Historia");

        InOrder inOrder = inOrder(preguntaRepository);

        inOrder.verify(preguntaRepository, times(2)).findPreguntasPorExamenId(1L);
        inOrder.verify(preguntaRepository,atLeast(2)).findPreguntasPorExamenId(2L);


    }

    @Test
    void testOrdenInvocaciones2() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
        service.findExamenPorNombreConPreguntas("Matematicas");
        service.findExamenPorNombreConPreguntas("Historia");

        InOrder inOrder = inOrder(examenRepository,preguntaRepository);

        inOrder.verify(examenRepository).findAll();
        inOrder.verify(preguntaRepository, times(2)).findPreguntasPorExamenId(1L);
        inOrder.verify(examenRepository).findAll();
        inOrder.verify(preguntaRepository, times(2)).findPreguntasPorExamenId(2L);


    }


    @Test
    void testNumeroInvocaciones() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
        service.findExamenPorNombreConPreguntas("Matematicas");

//        verify(preguntaRepository).findPreguntasPorExamenId(1L);
        verify(preguntaRepository, times(2)).findPreguntasPorExamenId(1L);
        verify(preguntaRepository, atLeast(2)).findPreguntasPorExamenId(1L);
        verify(preguntaRepository, atLeastOnce()).findPreguntasPorExamenId(1L);
        verify(preguntaRepository, atMost(10)).findPreguntasPorExamenId(1L);
//        verify(preguntaRepository, atMostOnce()).findPreguntasPorExamenId(1L);
    }
    @Test
    void testNumeroInvocaciones2() {
        when(examenRepository.findAll()).thenReturn(Collections.emptyList());
        service.findExamenPorNombreConPreguntas("Matematicas");

        verify(preguntaRepository,never()).findPreguntasPorExamenId(1L);
        verifyNoInteractions(preguntaRepository);
        verify(examenRepository,atLeastOnce()).findAll();
    }
}