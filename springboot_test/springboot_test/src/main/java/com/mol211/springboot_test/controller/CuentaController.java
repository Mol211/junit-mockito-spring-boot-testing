package com.mol211.springboot_test.controller;

import static org.springframework.http.HttpStatus.*;

import com.mol211.springboot_test.model.Cuenta;
import com.mol211.springboot_test.model.TransaccionDto;
import com.mol211.springboot_test.service.CuentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("api/cuentas")
public class CuentaController {

    @Autowired
    private CuentaService cuentaService;

    @GetMapping
    @ResponseStatus(OK)
    public List<Cuenta> listar() {
        return cuentaService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detalle(@PathVariable Long id) {
        Cuenta cuenta = null;
        try{
         cuenta = cuentaService.findById(id);
        } catch(NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cuenta);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public Cuenta guardar(@RequestBody Cuenta cuenta){
        return cuentaService.save(cuenta);
    }

    @PostMapping("/transferencia")
    public ResponseEntity<?> transferir(@RequestBody TransaccionDto transaccion) {
        cuentaService.transferir(transaccion.getCuentaOrigenId(), transaccion.getCuentaDestinoId(), transaccion.getMonto(), transaccion.getBancoId());
        Map<String, Object> response = new HashMap<>();
        response.put("date", LocalDate.now().toString());
        response.put("status", "OK");
        response.put("mensaje","Transferencia realizada con éxito!");
        response.put("transaccion", transaccion);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        cuentaService.deleteById(id);
    }













}
