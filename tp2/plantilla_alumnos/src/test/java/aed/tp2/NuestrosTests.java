package aed.tp2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.sql.SQLOutput;

import static org.junit.jupiter.api.Assertions.*;

public class NuestrosTests {
    private AirMiles am;

    @BeforeEach
    void setUp() {
        am = new AirMiles();
    }

    @Test
    void crearSistema() {
        assertNotNull(am);
        assertEquals(-1, am.elMasAcumulador());
        assertEquals(-1, am.elMasCanjeador());
        assertEquals(0, am.paresTransferidoresExclusivos().length);
    }

    @Test
    void acumularMillasYRanking() {
        am.registrarUsuario(1);
        
        am.iniciarPromocion("Zeta", 2.0);
        
        // 100 * 1.0 (bronce) * 2.0 (promo) = 200
        am.acumularMillas(1, 100, "Zeta"); 
        
        am.finalizarPromocion("Zeta");

        // 200 + 100 * 1.0 (bronce) * 1.0 (promo) = 300
        am.acumularMillas(1, 100, "Zeta");
        
        assertEquals(300.0, am.consultarSaldo(1));
    }
}