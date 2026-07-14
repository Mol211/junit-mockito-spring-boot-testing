package ejemplos;

import ejemplos.models.Examen;

import java.util.Arrays;
import java.util.List;

public class Datos{
    public final static List<Examen> EXAMENES = Arrays.asList(
            new Examen(1L,"Matematicas"),
            new Examen(2L, "Historia"),
            new Examen(3L, "Lengua"),
            new Examen(4L, "Sociales"),
            new Examen(5L, "Biología")
        );
    public final static List<Examen> EXAMENES_ID_NULL = Arrays.asList(
            new Examen(null,"Matematicas"),
            new Examen(null, "Historia"),
            new Examen(null, "Lengua"),
            new Examen(null, "Sociales"),
            new Examen(null, "Biología")
        );
    public final static List<Examen> EXAMENES_ID_NEGATIVOS = Arrays.asList(
            new Examen(-1L,"Matematicas"),
            new Examen(-2L, "Historia"),
            new Examen(-3L, "Lengua"),
            new Examen(-4L, "Sociales"),
            new Examen(-5L, "Biología")
        );
    public final static List<String> PREGUNTAS = Arrays.asList(
            "aritmética",
            "integrales",
            "derivadas",
            "trigonometría",
            "geometría"
        );
    public final static Examen EXAMEN = new Examen(null, "Física");
}
