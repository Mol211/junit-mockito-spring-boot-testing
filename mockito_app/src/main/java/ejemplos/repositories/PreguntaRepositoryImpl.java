package ejemplos.repositories;

import ejemplos.Datos;

import java.util.List;

public class PreguntaRepositoryImpl implements PreguntaRepository{
    @Override
    public List<String> findPreguntasPorExamenId(Long id) {
        System.out.println("PreguntaRepositoryImpl.findPreguntasPorExamenId");
        return Datos.PREGUNTAS;
    }

    @Override
    public void guardarVariasPreguntas(List<String> listaPreguntas) {
        System.out.println("PreguntaRepositoryImpl.guardarVariasPreguntas");
    }
}
