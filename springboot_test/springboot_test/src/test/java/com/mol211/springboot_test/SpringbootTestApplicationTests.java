package com.mol211.springboot_test;

import static com.mol211.springboot_test.Datos.*;

import com.mol211.springboot_test.exception.DineroInsuficienteException;
import com.mol211.springboot_test.model.Banco;
import com.mol211.springboot_test.model.Cuenta;
import com.mol211.springboot_test.repository.BancoRepository;
import com.mol211.springboot_test.repository.CuentaRepository;
import com.mol211.springboot_test.service.CuentaService;
import com.mol211.springboot_test.service.CuentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import org.mockito.internal.verification.AtLeast;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@SpringBootTest
class SpringbootTestApplicationTests {
	CuentaRepository cuentaRepository;
	BancoRepository bancoRepository;

	CuentaService service;

	@BeforeEach
	void setUp() {
		cuentaRepository = mock(CuentaRepository.class);
		bancoRepository = mock(BancoRepository.class);
		service = new CuentaServiceImpl(cuentaRepository,bancoRepository);
	}
	@Test
	void testRevisarSaldoEnTransferenciaService() {
//		public static final Cuenta CUENTA_001 = new Cuenta(1L, "Victor", new BigDecimal("1000"));
//		public static final Cuenta CUENTA_002 = new Cuenta(2L, "Maria", new BigDecimal("2000"));

		Optional<Cuenta> cuenta = crearCuenta001();
		Optional<Cuenta> cuenta2 = crearCuenta002();
		when(cuentaRepository.findById(1L)).thenReturn(cuenta);
		when(cuentaRepository.findById(2L)).thenReturn(cuenta2);
		assertEquals("1000", service.revisarSaldo(cuenta.get().getId()).toPlainString());
		assertEquals("2000", service.revisarSaldo(cuenta2.get().getId()).toPlainString());

	}
	@Test
	void testTransferenciaEnTransferenciaService() {
		Optional<Banco> b = crearBanco();

		when(cuentaRepository.findById(1L)).thenReturn(crearCuenta001());
		when(cuentaRepository.findById(2L)).thenReturn(crearCuenta002());
		when(bancoRepository.findById(1L)).thenReturn(b);

		final BigDecimal saldoIniOrigen = service.revisarSaldo(1L);
		final BigDecimal saldoIniDestino = service.revisarSaldo(2L);


		assertAll(
				()-> assertEquals(new BigDecimal("1000"), saldoIniOrigen),
				()-> assertEquals(new BigDecimal("2000"), saldoIniDestino),
				()-> assertEquals(0, b.get().getTotalTransferencia())
		);

		service.transferir(1L, 2L,new BigDecimal("100"),1L);
		final BigDecimal saldoFinOrigen = service.revisarSaldo(1L);
		final BigDecimal saldoFinDestino = service.revisarSaldo(2L);

		assertAll(
				()-> assertEquals(new BigDecimal("900"), saldoFinOrigen),
				()-> assertEquals(new BigDecimal("2100"), saldoFinDestino),
				()-> assertEquals(1, b.get().getTotalTransferencia()),
				() ->verify(cuentaRepository,atLeast(1)).findById(1L),
				() ->verify(cuentaRepository, atLeast(1)).findById(2L),
				() ->verify(bancoRepository).findById(1L),
				() ->verify(cuentaRepository, times(2)).save(any(Cuenta.class)),
				() ->verify(bancoRepository, times(1)).save(any(Banco.class)),
				() ->verify(cuentaRepository,times(6)).findById(anyLong()),
				() ->verify(cuentaRepository,never()).findAll()
		);
	}
	@Test
	void testTransferenciaThrowsException() {
//		public stat final Cuenta CUENTA_001 = new Cuenta(1L, "Victor", new BigDecimal("1000"));
//		public static finaicl Cuenta CUENTA_002 = new Cuenta(2L, "Maria", new BigDecimal("2000"));
		when(cuentaRepository.findById(1L)).thenReturn(crearCuenta001());
		when(cuentaRepository.findById(2L)).thenReturn(crearCuenta002());
		when(bancoRepository.findById(1L)).thenReturn(crearBanco());

		Optional<Cuenta> cuentaOrigen = crearCuenta001();
		Optional<Cuenta> cuentaDestino = crearCuenta002();
		Optional<Banco> banco = crearBanco();

		assertAll(
				()-> assertEquals(new BigDecimal("1000"), cuentaOrigen.get().getSaldo()),
				()-> assertEquals(new BigDecimal("2000"), cuentaDestino.get().getSaldo()),
				()-> assertEquals(0, banco.get().getTotalTransferencia())
		);
		assertThrows(DineroInsuficienteException.class, ()->{
		service.transferir(cuentaOrigen.get().getId(), cuentaDestino.get().getId(),new BigDecimal("3000"),1L);
		});


		assertAll(
				()-> assertEquals(new BigDecimal("1000"), cuentaOrigen.get().getSaldo()),
				()-> assertEquals(new BigDecimal("2000"), cuentaDestino.get().getSaldo()),
				()-> assertEquals(0, banco.get().getTotalTransferencia()),
				() ->verify(cuentaRepository).findById(1L),
				() ->verify(cuentaRepository,never()).findById(2L),
				() ->verify(bancoRepository,never()).findById(1L),
				() ->verify(cuentaRepository, never()).save(any(Cuenta.class)),
				() ->verify(bancoRepository, times(0)).save(any(Banco.class))
		);

	}


	@Test
	void testAssertSame() {
		when(cuentaRepository.findById(1L)).thenReturn(crearCuenta001());

		Cuenta c1 = service.findById(1L);
		Cuenta c2 = service.findById(1L);

		assertAll(
				() -> assertSame(c1, c2),
				() -> assertTrue(c1 == c2),
				() -> assertEquals("Victor", c1.getPersona()),
				() -> assertEquals("Victor", c2.getPersona()),
				() -> verify(cuentaRepository, times(2)).findById(1L)
		);


	}

	@Test
	void testRevisarTotalTransferencias() {
		when(bancoRepository.findById(1L)).thenReturn(crearBanco());
		int result = service.revisarTotalTransferencias(1L);
		assertAll(
				()->assertNotNull(result),
				()->assertEquals(0,result)
		);
	}

	@Test
	void testFindAll() {
		//Given
		List<Cuenta> datos = Arrays.asList(crearCuenta001().orElseThrow(), crearCuenta002().orElseThrow());
		when(cuentaRepository.findAll()).thenReturn(datos);

		//When
		List<Cuenta> cuentas = service.findAll();

		//Then
		assertAll(
				()-> assertFalse(cuentas.isEmpty()),
				()-> assertEquals(2, cuentas.size()),
				()-> assertTrue(cuentas.contains(crearCuenta002().orElseThrow()))
		);
		verify(cuentaRepository).findAll();

	}

	@Test
	void testSave() {
		//Given
		Cuenta cuenta = new Cuenta(null, "Pepe", new BigDecimal("3000"));
		when(cuentaRepository.save(any())).then(invocation->{
			Cuenta c = invocation.getArgument(0);
			c.setId(3L);
			return c;
		});

		//When
		Cuenta newCuenta = service.save(cuenta);
		//Then
		assertAll(
				()->assertEquals("Pepe", cuenta.getPersona()),
				()->assertEquals(3L, cuenta.getId()),
				()->assertEquals("3000", cuenta.getSaldo().toPlainString())
		);
		verify(cuentaRepository).save(any());
	}
}
