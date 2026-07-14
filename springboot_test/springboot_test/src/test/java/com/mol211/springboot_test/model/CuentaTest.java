package com.mol211.springboot_test.model;

import com.mol211.springboot_test.Datos;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CuentaTest {

    @Test
    void debito() {
        Cuenta cuenta = Datos.CUENTA_001;
        cuenta.debito(new BigDecimal("100"));
        assertEquals("900", cuenta.getSaldo().toPlainString());
    }
}