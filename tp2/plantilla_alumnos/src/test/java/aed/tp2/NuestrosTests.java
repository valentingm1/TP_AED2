package aed.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// Se decidió no plantear tests de las estructuras independientes a AirMiles puesto que los tests de la cátedra ya cubren la funcionalidad de las estructuras.
// A continuación se plantean casos no contemplados en AirMilesTests. Especialmente se testean las promociones, puesto que acciones como la de eliminar una promoción son dejadas de lado en los tests de base.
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

    @Test //Caso derivación a noPromo con promocion terminada.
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

    @Test
    void promocionesContenidas() { //Verifico si una promoción sigue existiendo al borrar una promoción "madre" en el trie
        am.registrarUsuario(1);
        am.iniciarPromocion("Promo1", 2);
        am.iniciarPromocion("Promo10", 1.5);

        //100 * 1 * 2 = 200 
        am.acumularMillas(1, 100, "Promo1");
        assertEquals(200, am.consultarSaldo(1));

        am.finalizarPromocion("Promo1");
        
        //200 + 100 * 1 * 1 = 300
        am.acumularMillas(1, 100, "Promo1");
        assertEquals(300, am.consultarSaldo(1));

        //300 + 100 * 1 * 1.5 = 450
        am.acumularMillas(1, 100, "Promo10");
        assertEquals(450, am.consultarSaldo(1));
    }
}