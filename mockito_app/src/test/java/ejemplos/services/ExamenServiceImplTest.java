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

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamenServiceImplTest {
    //Given

    @Mock
    ExamenRepositoryImpl examenRepository;
    @Mock
    PreguntaRepositoryImpl preguntaRepository;

    @InjectMocks
    ExamenServiceImpl service;

    @Captor
    ArgumentCaptor<Long> captor;

    @BeforeEach
    void setUp() {
        //Given
//        examenRepository = mock(ExamenRepository.class);
//        preguntaRepository = mock(PreguntaRepository.class);
//        service = new ExamenServiceImpl(examenRepository, preguntaRepository);
//        MockitoAnnotations.openMocks(this);

    }

    @Test
    void findExamenPorNombre() {


        when(examenRepository.findAll())
                .thenReturn(Datos.EXAMENES);

        Optional<Examen> examenOptional = service.findExamenPorNombre("Sociales");
        assertTrue(examenOptional.isPresent());
        assertEquals(4L, examenOptional.orElseThrow().getId());
        assertEquals("Sociales",examenOptional.orElseThrow().getNombre());

    }
    @Test
    void findExamenPorNombreEmpty() {

        when(examenRepository.findAll())
                .thenReturn(Collections.EMPTY_LIST);

        Optional<Examen> examenOptional = service.findExamenPorNombre("Sociales");
        assertFalse(examenOptional.isPresent());


    }

    @Test
    void testPreguntasExamen() {
        when(examenRepository.findAll())
                .thenReturn(Datos.EXAMENES);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong()))
                .thenReturn(Datos.PREGUNTAS);

        Examen examen = service.findExamenPorNombreConPreguntas("Biología");
        assertEquals(5, examen.getPreguntas().size());
        assertTrue(examen.getPreguntas().contains("aritmética"));
    }
    @Test
    void testPreguntasExamenVerify() {
        when(examenRepository.findAll())
                .thenReturn(Datos.EXAMENES);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong()))
                .thenReturn(Datos.PREGUNTAS);

        Examen examen = service.findExamenPorNombreConPreguntas("Biología");
        assertEquals(5, examen.getPreguntas().size());
        assertTrue(examen.getPreguntas().contains("aritmética"));
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(anyLong());
    }
    @Test
    void testNoExisteExamenVerify() {
        //Given
        when(examenRepository.findAll())
                .thenReturn(Collections.emptyList());

        //When
        Examen examen = service.findExamenPorNombreConPreguntas("Biología");

        //Then
        assertNull(examen);
        verify(examenRepository).findAll();
    }

    @Test
    void testGuardarExamen() {
        //Given
        Examen newExamen = Datos.EXAMEN;
        newExamen.setPreguntas(Datos.PREGUNTAS);
        when(examenRepository.guardar(any(Examen.class)))
                .then(new Answer<Examen>(){
                    Long secuencia = 6L;

                    @Override
                    public Examen answer(InvocationOnMock invocationOnMock) throws Throwable {
                        Examen examen = invocationOnMock.getArgument(0);
                        examen.setId(secuencia++);
                        return examen;
                    }
                });

        //When
        Examen examen = service.guardar(newExamen);

        //Then
        assertNotNull(examen.getId());
        assertEquals(6L,examen.getId());
        assertEquals("Física", examen.getNombre());
        verify(examenRepository).guardar(any(Examen.class));
        verify(preguntaRepository).guardarVariasPreguntas(anyList());
    }

    @Test
    void testManejoException() {
        //Given
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES_ID_NULL);
        when(preguntaRepository.findPreguntasPorExamenId(isNull()))
                .thenThrow(IllegalArgumentException.class);

        //When


        //Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
//            service.findExamenPorNombre("Matemáticas");
            service.findExamenPorNombreConPreguntas("Matematicas");
        });
        assertEquals(IllegalArgumentException.class, exception.getClass());
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(null);



    }

    @Test
    void testArgumentMatchers() {
        //Given
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);
        //When
        service.findExamenPorNombreConPreguntas("Historia");
        //Then
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(argThat(arg -> arg != null && arg >=2L));
//        verify(preguntaRepository).findPreguntasPorExamenId(eq(1L));
    }
    @Test
    void testArgumentMatchers2() {
        //Given
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES_ID_NEGATIVOS);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);
        //When
        service.findExamenPorNombreConPreguntas("Historia");
        //Then
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(argThat(new MiArgsMatchers()));

    }
    @Test
    void testArgumentMatchers3() {
        //Given
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES_ID_NEGATIVOS);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);
        //When
        service.findExamenPorNombreConPreguntas("Historia");
        //Then
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(argThat( (argument)->argument != null && argument > 0));

    }

    public static class MiArgsMatchers implements ArgumentMatcher<Long>{
        private Long argument;

        @Override
        public boolean matches(Long argument) {
            this.argument = argument;
            return argument != null && argument>0;
        }
        @Override
        public String toString() {
            return "es un mensaje personalizado de error " +
                    "que imprime mockito en caso que falle el test, " +
                    argument+" debe ser positivo y distinto que null.";
        }
    }

    @Test
    void testArgumentCaptor() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);

        service.findExamenPorNombreConPreguntas("Matematicas");

//        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);

        verify(preguntaRepository).findPreguntasPorExamenId(captor.capture());


        assertEquals(1L, captor.getValue());
    }

    @Test
    void testDoThrow() {
        Examen examen = Datos.EXAMEN;
        examen.setPreguntas(Datos.PREGUNTAS);
        doThrow(IllegalArgumentException.class).when(preguntaRepository).guardarVariasPreguntas(anyList());

        assertThrows(IllegalArgumentException.class,()->{
            service.guardar(examen);
        });
    }

    @Test
    void testDoAnswer() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
//        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);
        doAnswer(invocation -> {
           Long id = invocation.getArgument(0);
           return id == 1L ? Datos.PREGUNTAS : Collections.emptyList();
        }).when(preguntaRepository).findPreguntasPorExamenId(anyLong());

        Examen examen = service.findExamenPorNombreConPreguntas("Matematicas");
        assertEquals(5, examen.getPreguntas().size());
        assertEquals(1L, examen.getId());
        assertEquals("Matematicas",examen.getNombre());
        assertTrue(examen.getPreguntas().contains("geometría"));

        verify(preguntaRepository).findPreguntasPorExamenId(anyLong());
    }

    @Test
    void testDoAnswwerGuardarExamen() {
        //Given
        Examen newExamen = Datos.EXAMEN;
        newExamen.setPreguntas(Datos.PREGUNTAS);
        doAnswer(new Answer<Examen>(){

                    Long secuencia = 6L;

                    @Override
                    public Examen answer(InvocationOnMock invocationOnMock) throws Throwable {
                        Examen examen = invocationOnMock.getArgument(0);
                        examen.setId(secuencia++);
                        return examen;
                    }
                }).when(examenRepository).guardar(any(Examen.class));

        //When
        Examen examen = service.guardar(newExamen);

        //Then
        assertNotNull(examen.getId());
        assertEquals(6L,examen.getId());
        assertEquals("Física", examen.getNombre());
        verify(examenRepository).guardar(any(Examen.class));
        verify(preguntaRepository).guardarVariasPreguntas(anyList());
    }

    //doCallRealMethod -> Invocar el método real del mock!


    @Test
    void testDoCallRealMethod() {
        when(examenRepository.findAll()).thenReturn(Datos.EXAMENES);
//        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(Datos.PREGUNTAS);
        doCallRealMethod().when(preguntaRepository).findPreguntasPorExamenId(anyLong());
        Examen examen = service.findExamenPorNombreConPreguntas("Matematicas");
        assertEquals(1L, examen.getId());
        assertEquals("Matematicas", examen.getNombre());

    }

    @Test
    void testSpy() {
        ExamenRepository examenRepository = spy(ExamenRepositoryImpl.class);
        PreguntaRepository preguntaRepository = spy(PreguntaRepositoryImpl.class);
        ExamenService examenService = new ExamenServiceImpl(examenRepository, preguntaRepository);

        List<String> preguntas = Arrays.asList("aritmetica");
        doReturn(preguntas).when(preguntaRepository).findPreguntasPorExamenId(anyLong());
        when(preguntaRepository.findPreguntasPorExamenId(anyLong())).thenReturn(preguntas);

        Examen examen = examenService.findExamenPorNombreConPreguntas("Matematicas");
        assertEquals(1, examen.getId());
        assertEquals("Matematicas", examen.getNombre());
        assertEquals(1, examen.getPreguntas().size());
        assertTrue(examen.getPreguntas().contains("aritmetica"));
        verify(examenRepository).findAll();
        verify(preguntaRepository).findPreguntasPorExamenId(anyLong());

    }
}