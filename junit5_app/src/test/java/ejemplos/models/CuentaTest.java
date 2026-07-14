package ejemplos.models;

import ejemplos.exceptions.DineroInsuficiente;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;

//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CuentaTest {

//    @BeforeEach()
//    @AfterEach()

    Cuenta cuenta;
    private TestInfo testInfo;
    private TestReporter testReporter;


    @BeforeEach()
    void initMetodoTest(TestInfo testInfo, TestReporter testReporter) {

        this.testInfo = testInfo;
        this.testReporter = testReporter;
        cuenta = new Cuenta("Victor", new BigDecimal("1000.1234"));
        System.out.println("Iniciando el método");
       testReporter.publishEntry("ejecutando: "+ testInfo.getDisplayName()+ " "+testInfo.getTestMethod().orElse(null).getName()
                +" con las etiquetas "+testInfo.getTags());
    }

    @AfterEach
    void tearDown() {
        System.out.println("Finalizando método");
    }

    @BeforeAll
     static void beforeAll() {
        System.out.println("Inicializando el test");
    }
    @AfterAll
     static void afterAll(){
        System.out.println("Finalizando el test");
    }
    @Tag("cuenta")
    @Nested
    @DisplayName("Probando atributos de la cuenta corriente")
    class cuentaNombreSaldoTest {


        @DisplayName("Nombre de la cuenta")
        @RepeatedTest(value = 10, name = "{displayName} - Repetición numero {currentRepetition} de {totalRepetitions}")
        void testNombreCuenta(RepetitionInfo info) {

            testReporter.publishEntry(testInfo.getTags().toString());
            if (testInfo.getTags().contains("cuenta")){
                System.out.println("hacer algo con la etiqueta cuenta");
            }

            if (info.getCurrentRepetition() == 3) {
                System.out.println("Estamos en la repetición "+ info.getCurrentRepetition());
            }
            String esperado = "Victor";
            String real = cuenta.getPersona();
            assertNotNull(real, ()->"La cuenta no puede ser nula");
            assertEquals(esperado, real, ()->"El nombre de la cuenta no es el que se esperaba: se esperaba "+
                    esperado+", sin embargo se encontró "+real);

        }

        @Test
        @DisplayName("Saldo")
        void testSaldoCuenta() {
            assertNotNull(cuenta.getSaldo());
            assertEquals(1000.1234, cuenta.getSaldo().doubleValue());
            assertFalse(cuenta.getSaldo().compareTo(BigDecimal.ZERO) < 0);
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @Test
        @DisplayName("Probando referencias que sean iguales con método equals")
        void testReferenciaCuenta() {
            Cuenta cuentaJohn = new Cuenta("Victor", new BigDecimal("1000.1234"));

            //Comparamos referencias
    //        assertNotEquals(cuentaVictor, cuentaJohn);

            assertEquals(cuentaJohn, cuenta);

        }
    }

    @Tag("operaciones")
    @Nested
    class CuentaOperacionesTest {

    @Test
    void testDebitoCuenta() {

        cuenta.debito(new BigDecimal(100));
        assertNotNull(cuenta.getSaldo());
        assertEquals(900, cuenta.getSaldo().intValue());
        assertEquals("900.1234", cuenta.getSaldo().toPlainString());
    }
    @Test
    void testCreditoCuenta() {
        cuenta.credito(new BigDecimal(100));
        assertNotNull(cuenta.getSaldo());
        assertEquals(1100, cuenta.getSaldo().intValue());
        assertEquals("1100.1234", cuenta.getSaldo().toPlainString());
    }

    @Test
    void testDineroInsufienteExcepcionCuenta() {
        Exception ex = assertThrows(DineroInsuficiente.class, ()->{
           cuenta.debito(new BigDecimal(1200));
        });
        String real = ex.getMessage();
        String esperado = "Dinero Insuficiente";
        assertEquals(esperado, real);
    }
    @Test
    void testRetiradaMontoNegativoExcecion() {
        Exception ex = assertThrows(IllegalArgumentException.class, ()->{
           cuenta.debito(new BigDecimal(-123));
        });
        String real = ex.getMessage();
        String esperado = "El monto no puede ser menor que cero";
        assertEquals(esperado, real);
    }

    @Test
    void testTransferirDineroCuentas() {
        Cuenta cuenta1 = new Cuenta("Victor", new BigDecimal("2300"));
        Cuenta cuenta2 = new Cuenta("John", new BigDecimal("1300"));

        Banco banco = new Banco();
        banco.setNombre("Banco Estatal");
        banco.transferir(cuenta1, cuenta2, new BigDecimal("232.23"));
        Double expected = 2300-232.23;

        assertEquals("1532.23",cuenta2.getSaldo().toPlainString());
        assertEquals(expected.toString(),cuenta1.getSaldo().toPlainString());










    }

//    @Disabled
    @Test
    @DisplayName("Probando relaciones entre las cuentas y el banco con assertAll")
    void testRelacionBancoCuentas() {
//        fail("Falla por una razón");
        Cuenta cuenta1 = new Cuenta("Victor", new BigDecimal("2300"));
        Cuenta cuenta2 = new Cuenta("John", new BigDecimal("1300"));

        Banco banco = new Banco();
        banco.addCuenta(cuenta1);
        banco.addCuenta(cuenta2);


        banco.setNombre("Banco Estatal");
        banco.transferir(cuenta1, cuenta2, new BigDecimal("232.23"));
        Double expected = 2300-232.23;
        assertAll(()-> assertEquals("1532.23",cuenta2.getSaldo().toPlainString()),
                ()-> assertEquals(expected.toString(),cuenta1.getSaldo().toPlainString()),
                ()-> assertEquals(2, banco.getCuentas().size()),
                ()-> assertEquals("Banco Estatal", cuenta1.getBanco().getNombre()),
                ()-> assertEquals("Victor", banco.getCuentas().stream()
                    .filter(c -> c.getPersona().equals("Victor"))
                    .findFirst().get().getPersona()),
                ()-> assertTrue(banco.getCuentas().stream()
                    .anyMatch(c->c.getPersona().equals("John")))
        );


    }
    }

    @Tag("so")
    @Nested
    class SistemaOperativeTest {

        @Test
        @EnabledOnOs(OS.WINDOWS)
        void testSoloWindows() {

        }
        @Test
        @EnabledOnOs({OS.MAC, OS.LINUX})
        void testSoloMacLinux() {

        }
        @Test
        @DisabledOnOs(OS.WINDOWS)
        void testNoWindows() {

        }
    }

    @Tag("jdk")
    @Nested
    class JavaVersionTest {

        @Test
        @EnabledOnJre(JRE.JAVA_8)
        void testSoloJdk8() {

        }

        @Test
        void imprimirSystemProperties() {
            Properties properties = System.getProperties();
            properties.forEach((k,v)-> System.out.println(k +": "+v)) ;
        }
    }

    @Tag("sysprop")
    @Nested
    class SystemPropertiesTest {

        @Test
        @EnabledIfSystemProperty(named="java.version",matches="21.0.11+9-LTS-211")
        void testJavaVersion() {
    //        java.specification.version: 21
            System.out.println("HEEEEEEE");

        }
        @Test
        @EnabledIfSystemProperty(named="os.name",matches="Windows 10")
        void testWinVersion() {
            fail("Este test no debería ejecutarse en Windows 11");

        }
        @Test
        @EnabledIfSystemProperty(named="os.arch", matches=".*32.*")
        void testNO64(){

        }
        @Test
        @EnabledIfSystemProperty(named="user.name", matches="victo")
        void testUserVicto(){

        }
        @Test
        @EnabledIfSystemProperty(named="ENV", matches="DEV")
        void testDevEnv(){

        }
    }

    @Tag("env")
    @Nested
    class environmentVariablesTest {

        @Test
        void imprimirVariablesEntorno(){
            Map<String, String> getenv = System.getenv();
            getenv.forEach((k,v)-> System.out.println(k+" - "+v));
        }

        @Test
        @EnabledIfEnvironmentVariable(named = "JAVA_HOME", matches = "C:/arg/jdk-21")
        void testJavaHome() {
        }
        @Test
        @EnabledIfEnvironmentVariable(named = "NUMBER_OF_PROCESSORS", matches="8")
        void testProcesadores() {

        }

        @Test
        @EnabledIfEnvironmentVariable(named="ENVIRONMENT", matches="dev")
        void testEnv() {
        }

        @Test
        @DisplayName("DEV: Probando saldo de la cuenta, que no sea nulo, cero o negativo en entorno DEV")
        void testSaldoCuentaDev() {
            boolean esDev = "dev".equals(System.getProperty("ENV"));
            String getenv = System.getenv("ENV");
            boolean isDev = "DEV".equals(getenv);
            assumingThat(isDev,()->{
                assumeTrue(esDev);
                assumeTrue(isDev);
                assertNotNull(cuenta.getSaldo());
                assertEquals(1000.1234, cuenta.getSaldo().doubleValue());
                assertFalse(cuenta.getSaldo().compareTo(BigDecimal.ZERO) < 0);
                assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
            });

        }
    }

    @Tag("param")
    @Nested
    class PruebasParametrizadasTest {

        public static List<String> montoList() {
            return Arrays.asList("100", "200", "500", "800", "1000.123");
        }

        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @ValueSource(strings = {"100","200","300","500","700","1000"})
        void testDebitoCuentaValueSource(String monto) {

            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @CsvSource({"1,100","2,200","3,300","4,500","5,700","6,1000"})
        void testDebitoCuentaValueCSV(String index, String monto) {
            System.out.println(index+" -> "+monto);

            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }
        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @CsvSource({"200,100,Pepa,Pepa","250,200,Victor,Victor","300,300,Pepe,Pepe","510,500,maria,maria","750,700,Lucas,Lucas","1000.123,1000.123,Cata,Cata"})
        void testDebitoCuentaValueCSV2(String saldo, String monto, String esperado, String actual) {
            System.out.println(saldo+" -> "+monto);
            cuenta.setPersona(actual);
            cuenta.setSaldo(new BigDecimal(saldo));
            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            assertNotNull(cuenta.getPersona());
            assertEquals(esperado,actual);
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }
        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @CsvFileSource(resources = "/data.csv")
        void testDebitoCuentaCVSFileSource(String monto) {

            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @MethodSource("montoList")
        void testDebitoCuentaMehtodSource(String monto) {

            cuenta.debito(new BigDecimal(monto));
            assertNotNull(cuenta.getSaldo());
            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }
        @ParameterizedTest(name = "numero {index} con valor {0} - {argumentsWithNames}")
        @CsvFileSource(resources = "/data2.csv")
        void testDebitoCuentaCVSFileSource2(String saldo, String monto, String esperado, String actual) {
            cuenta.setPersona(actual);
            cuenta.setSaldo(new BigDecimal(saldo));
            cuenta.debito(new BigDecimal(monto));

            assertNotNull(cuenta.getSaldo());
            assertNotNull(cuenta.getPersona());
            assertEquals(esperado,actual);

            assertTrue(cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0);
        }

    }

    @Nested
    @Tag("timeout")
    class TimeOutTest{


        @Test
        @Timeout(value = 1000, unit=TimeUnit.MILLISECONDS)
        void pruebaTimeOut() throws InterruptedException {
            TimeUnit.MILLISECONDS.sleep(990);
        }
        @Test
        @Timeout(value = 700, unit=TimeUnit.MILLISECONDS)
        void pruebaTimeOut2() throws InterruptedException {
            TimeUnit.MILLISECONDS.sleep(600);
        }

        @Test
        void pruebaTimeOutAssertions() {
            assertTimeout(Duration.ofSeconds(5),()->{
                TimeUnit.MILLISECONDS.sleep(4900);
            });
        }
    }

}
