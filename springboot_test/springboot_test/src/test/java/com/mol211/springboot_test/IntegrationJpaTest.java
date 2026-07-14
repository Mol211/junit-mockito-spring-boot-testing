package com.mol211.springboot_test;

import com.mol211.springboot_test.model.Cuenta;
import com.mol211.springboot_test.repository.CuentaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class IntegrationJpaTest {
    @Autowired
    CuentaRepository cuentaRepository;

    @Test
    void testFindById() {
//        cuentaRepository.findAll().forEach(cuenta -> System.out.println(
//                "id: "+ cuenta.getId()+
//                        ", persona : "+cuenta.getPersona()+
//                        ", saldo: "+cuenta.getSaldo())
//        );
        Optional<Cuenta> cuenta = cuentaRepository.findById(1L);
        assertAll(
                () -> assertTrue(cuenta.isPresent()),
                () -> assertEquals("Victor", cuenta.orElseThrow().getPersona())
        );

    }

    @Test
    void testFindByPersona() {
        Optional<Cuenta> cuenta = cuentaRepository.findByPersona("Victor");
        assertAll(
                () -> assertTrue(cuenta.isPresent()),
                () -> assertEquals("Victor", cuenta.orElseThrow().getPersona()),
                () -> assertEquals("1000.00", cuenta.orElseThrow().getSaldo().toPlainString())
        );
    }

    @Test
    void testFindByPersonaThrowException() {
        Optional<Cuenta> cuenta = cuentaRepository.findByPersona("Eduardo");
        assertAll(
                ()->assertThrows(NoSuchElementException.class, cuenta::orElseThrow),
                ()->assertFalse(cuenta.isPresent())
                );
    }

    @Test
    void testFindAll() {
        var cuentas = cuentaRepository.findAll();
        assertAll(
        ()->assertFalse(cuentas.isEmpty()),
        ()->assertEquals(cuentas.size(), 2)
        );
    }

    @Test
    void testSave() {
//        Given
        Cuenta cuentaPepe = new Cuenta("Pepe", new BigDecimal("3000"));

//        When
        Cuenta cuenta = cuentaRepository.save(cuentaPepe);
//        Cuenta cuenta = cuentaRepository.findByPersona("Pepe").orElseThrow();
//        Cuenta cuenta = cuentaRepository.findById(cuentaSave.getId()).orElseThrow();

//        Then
        assertAll(
                ()->assertEquals("Pepe", cuenta.getPersona()),
                ()->assertEquals("3000", cuenta.getSaldo().toPlainString())
//                ()->assertEquals(3, cuenta.getId())
        );








    }

    @Test
    void testUpdate() {
        //        Given
        Cuenta cuentaPepe = new Cuenta("Pepe", new BigDecimal("3000"));

//        When
        Cuenta cuenta = cuentaRepository.save(cuentaPepe);
//        Cuenta cuenta = cuentaRepository.findByPersona("Pepe").orElseThrow();
//        Cuenta cuenta = cuentaRepository.findById(cuentaSave.getId()).orElseThrow();

//        Then
        assertAll(
                ()->assertEquals("Pepe", cuenta.getPersona()),
                ()->assertEquals("3000", cuenta.getSaldo().toPlainString())
//                ()->assertEquals(3, cuenta.getId())
        );
        cuenta.setSaldo(new BigDecimal("2000"));
        Cuenta updatedCuenta = cuentaRepository.save(cuenta);

        assertEquals("2000", updatedCuenta.getSaldo().toPlainString());
        assertEquals("Pepe", updatedCuenta.getPersona());

    }

    @Test
    void testDelete() {
        Cuenta cuenta = cuentaRepository.findById(2L).orElseThrow();
        assertEquals("Maria",cuenta.getPersona());

        cuentaRepository.delete(cuenta);

        assertThrows(NoSuchElementException.class, ()->{
            cuentaRepository.findById(2L).orElseThrow();
        });
        assertEquals(1, cuentaRepository.findAll().size());
    }
}
