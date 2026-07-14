package com.mol211.springboot_test;

import com.mol211.springboot_test.model.Banco;
import com.mol211.springboot_test.model.Cuenta;

import java.math.BigDecimal;
import java.util.Optional;

public class Datos {
    public static final Cuenta CUENTA_001 = new Cuenta(1L, "Victor", new BigDecimal("1000"));
    public static final Cuenta CUENTA_002 = new Cuenta(2L, "Maria", new BigDecimal("2000"));
    public static final Cuenta CUENTA_003 = new Cuenta(3L, "Joseba", new BigDecimal("3000"));
    public static final Banco BANCO = new Banco(1L, "BBVA",0);

    public static Optional<Cuenta> crearCuenta001() {
        return Optional.of(new Cuenta(1L, "Victor", new BigDecimal("1000")));
    }
    public static Optional<Cuenta> crearCuenta002() {
        return Optional.of(new Cuenta(2L, "Maria", new BigDecimal("2000")));
    }
    public static Optional<Banco> crearBanco() {
        return Optional.of(new Banco(1L, "BBVA",0));
    }
}
