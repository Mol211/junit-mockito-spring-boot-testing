package com.mol211.springboot_test.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mol211.springboot_test.model.Cuenta;
import com.mol211.springboot_test.model.TransaccionDto;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class CuentaControllerWebTestClientTest {

    private ObjectMapper mapper;

    @Autowired
    private WebTestClient client;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
    }
    @Order(1)
    @Test
    void testTransferir() throws JsonProcessingException {
        //given
        TransaccionDto dto = new TransaccionDto();
        dto.setCuentaOrigenId(1L);
        dto.setCuentaDestinoId(2L);
        dto.setBancoId(1L);
        dto.setMonto(new BigDecimal("300"));

        Map<String, Object> response = new HashMap<>();
        response.put("date", LocalDate.now().toString());
        response.put("status", "OK");
        response.put("mensaje","Transferencia realizada con éxito!");
        response.put("transaccion", dto);

        //when
        client.post().uri("/api/cuentas/transferencia")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
        //then
                .expectStatus().isOk()
                .expectBody()
                .consumeWith(respuesta ->{
                    try {
                        JsonNode json = mapper.readTree(respuesta.getResponseBody());
                        assertEquals("Transferencia realizada con éxito!",json.path("mensaje").asText());
                        assertEquals(1L,json.path("transaccion").path("cuentaOrigenId").asLong());
                        assertEquals(LocalDate.now().toString(),json.path("date").asText());
                        assertEquals("300",json.path("transaccion").path("monto").asText());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .jsonPath("$.mensaje").isNotEmpty()
                .jsonPath("$.mensaje").value(is("Transferencia " +
                        "realizada con éxito!"))
                .jsonPath("$.mensaje").value( valor -> assertEquals("Transferencia " +
                            "realizada con éxito!", valor))
                .jsonPath("$.mensaje").isEqualTo("Transferencia realizada con éxito!")
                .jsonPath("$.transaccion.cuentaOrigenId").isEqualTo(dto.getCuentaOrigenId())
                .jsonPath("$.date").isEqualTo(LocalDate.now().toString())
                .json(mapper.writeValueAsString(response));


    }

    @Order(3)
    @Test
    void testDetalle() throws JsonProcessingException {
        Cuenta cuenta = new Cuenta(1L, "Victor", new BigDecimal("700"));
        client.get().uri("/api/cuentas/1").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.persona").isEqualTo("Victor")
                .jsonPath("$.saldo").isEqualTo(700)
                .json(mapper.writeValueAsString(cuenta));
    }
    @Order(2)
    @Test
    void testDetalle2() {
        client.get().uri("/api/cuentas/2").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(Cuenta.class)
                .consumeWith(response -> {
                    Cuenta cuenta = response.getResponseBody();
                    assertEquals("Maria", cuenta.getPersona());
                    assertEquals("2300.00",cuenta.getSaldo().toPlainString());
                        }
                );
    }

    @Order(4)
    @Test
    void testListar() {
        client.get().uri("/api/cuentas").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$[0].persona").isEqualTo("Victor")
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].saldo").isEqualTo(700)
                .jsonPath("$[1].persona").isEqualTo("Maria")
                .jsonPath("$[1].id").isEqualTo(2)
                .jsonPath("$[1].saldo").isEqualTo(2300)
                .jsonPath("$").isArray()
                .jsonPath("$").value(hasSize(2));
    }

    @Order(5)
    @Test
    void testListar2() {
        client.get().uri("/api/cuentas").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(Cuenta.class)
                .consumeWith(response -> {
                    List<Cuenta> cuentas = response.getResponseBody();
                    assertAll(
                            ()->assertNotNull(cuentas),
                            ()->assertEquals(2, cuentas.size()),
                            ()->assertEquals("Victor",cuentas.get(0).getPersona()),
                            ()->assertEquals(1L, cuentas.get(0).getId()),
                            ()->assertEquals("700.00",cuentas.get(0).getSaldo().toPlainString()),
                            ()->assertEquals("Maria",cuentas.get(1).getPersona()),
                            ()->assertEquals(2L, cuentas.get(1).getId()),
                            ()->assertEquals("2300.00",cuentas.get(1).getSaldo().toPlainString())
                    );
                })
                .hasSize(2);
    }
    @Order(6)
    @Test
    void guardarTest() {
        //given
        Cuenta cuenta = new Cuenta(null, "Pepe",new BigDecimal("4000"));

        //when
        client.post().uri("/api/cuentas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cuenta)
                .exchange()
        //then
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.persona").isEqualTo("Pepe")
                .jsonPath("$.persona").value(is("Pepe"))
                .jsonPath("$.id").isEqualTo(3)
                .jsonPath("$.saldo").isEqualTo(4000);

    }
    @Order(7)
    @Test
    void guardarTest2() {
        //given
        Cuenta cuenta = new Cuenta(null, "Pepa",new BigDecimal("4500"));

        //when
        client.post().uri("/api/cuentas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cuenta)
                .exchange()
                //then
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(Cuenta.class)
                .consumeWith(response -> {
                    Cuenta c = response.getResponseBody();
                    assertAll(
                            ()->assertNotNull(c),
                            ()->assertEquals("Pepa",c.getPersona()),
                            ()->assertEquals("4500",c.getSaldo().toPlainString()),
                            ()->assertEquals(4,c.getId())
                    );
                });

    }

    @Order(8)
    @Test
    void testEliminar() {
        client.get().uri("/api/cuentas").exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBodyList(Cuenta.class)
                .hasSize(4);
        client.delete().uri("/api/cuentas/3").exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
        client.get().uri("/api/cuentas").exchange()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectStatus().isOk()
                .expectBodyList(Cuenta.class)
                .hasSize(3);
        client.get().uri("/api/cuentas/3").exchange()
//                .expectStatus().is5xxServerError();
                .expectStatus().isNotFound()
                .expectBody().isEmpty();
    }



}
