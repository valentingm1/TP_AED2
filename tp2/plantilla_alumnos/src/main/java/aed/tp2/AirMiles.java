package aed.tp2;

public class AirMiles implements SistemaAirMiles {
    /*COMPLETAR*/
    //Los usuarios es un ABB para agregarlos, con un heap para tenerlos en orden?
    //las promocioes son ??? 
    //seria conveniente guardar a los mas acumuladores y canjeadores como un atributo aparte? considerando que nos piden complejidad 1 por lo que no los podemos busacar en un arbol
    ABBUsuarios arbol;
    TriePromociones trie;
    private MaxHeap<Usuario> ranking = new MaxHeap<>(
        //Creo el heap y le paso el criterio de comparación
        (a, b) -> {
        int orden = Double.compare(saldo(a), saldo(b));
        return orden != 0 ? orden : Integer.compare(b.identificador, a.identificador);
    });

    // El usuario ya fue localizado: calcular su saldo cuesta O(1).
    private double saldo(Usuario usuario) {
        return usuario.millasAcumuladas + usuario.millasRecibidas
            - usuario.millasCanjeadas - usuario.millasTransferidas;
    }

    public AirMiles() {
        arbol = new ABBUsuarios();
        trie = new TriePromociones();
    }   

    private double factorUsuario(Usuario usuario) {
        double millas = usuario.millasAcumuladas;
        if (0 <= millas && millas < 10000) {
            return 1;
        }
        if (10000 <= millas && millas < 50000) {
            return 1.5;
        }
        if (50000 <= millas && millas < 1000000) {
            return 2;
        }
        return 0;
    }


    public void registrarUsuario(int id) {
        arbol.agregarUsuario(id);
        Usuario nuevo = arbol.devolverUsuario(id);
        nuevo.posicionHeap = ranking.insertar(nuevo);
    }

    public void registrarUsuarioConReferidor(int id, int ref) {
        arbol.agregarUsuario(id);
        Usuario nuevo = arbol.devolverUsuario(id);
        Usuario referidor = arbol.devolverUsuario(ref);
        referidor.millasAcumuladas = referidor.millasAcumuladas + 500;
        referidor.posicionHeap.modificar(referidor);
        nuevo.millasAcumuladas = 500;
        nuevo.posicionHeap = ranking.insertar(nuevo);
        if (referidor.millasAcumuladas > arbol.millasMasAcumulador()) {
            arbol.nuevoMasAcumulador(referidor);
        }
    }

    public void acumularMillas(int id, double distancia, String nombrePromo) {
        Usuario actual = arbol.devolverUsuario(id);
        Promocion promo = trie.devolvePromocion(nombrePromo);
        double factorU = factorUsuario(actual);
        double millasAGanar = distancia * factorU * promo.factor;
        if (promo.conTope == true) {
            if (millasAGanar <= promo.tope) {
                actual.millasAcumuladas = actual.millasAcumuladas + millasAGanar;
                promo.tope = promo.tope - millasAGanar;
            } else {
                actual.millasAcumuladas = actual.millasAcumuladas + distancia * factorU;
            }
        } else {
            actual.millasAcumuladas = actual.millasAcumuladas + millasAGanar;
        }
        actual.posicionHeap.modificar(actual);
        if (actual.millasAcumuladas > arbol.millasMasAcumulador()) {
            arbol.nuevoMasAcumulador(actual);
        }
    }

    public void canjearMillas(int id, double cantidad) {
        Usuario actual = arbol.devolverUsuario(id);
        actual.millasCanjeadas = actual.millasCanjeadas + cantidad;
        actual.posicionHeap.modificar(actual);
        if (actual.millasCanjeadas + actual.millasTransferidas > arbol.millasMasCanjeador()) {
            arbol.nuevoMasCanjeador(actual);
        }
    }

    public void transferirMillas(int origen, int destino, double cantidad) {
        Usuario transferidor;
        Usuario transferido;
        transferidor = arbol.devolverUsuario(origen);
        transferido = arbol.devolverUsuario(destino);
        transferidor.millasTransferidas = transferidor.millasTransferidas + cantidad;

        transferidor.posicionHeap.modificar(transferidor);

        transferido.millasRecibidas = transferido.millasRecibidas + cantidad;

        transferido.posicionHeap.modificar(transferido);
        if (transferidor.exclusividad == null || transferidor.exclusividad == transferido) {
            transferidor.exclusividad = transferido;
        } else {
            transferidor.exclusividad = transferidor;
        }
        if (transferido.exclusividad == null || transferido.exclusividad == transferidor) {
            transferido.exclusividad = transferidor;
        } else {
            transferido.exclusividad = transferido;
        }
        if (transferidor.millasCanjeadas + transferidor.millasTransferidas > arbol.millasMasCanjeador()) {
            arbol.nuevoMasCanjeador(transferidor);
        }
    }

    public double consultarSaldo(int id) {
        Usuario actual = arbol.devolverUsuario(id);
        return saldo(actual);
    }

    public String consultarCategoria(int id) {
        Usuario actual = arbol.devolverUsuario(id);
        double millas = actual.millasAcumuladas;
        if (0 <= millas && millas < 10000) {
            return "Bronce";
        }
        if (10000 <= millas && millas < 50000) {
            return "Plata";
        }
        if (50000 <= millas && millas < 1000000) {
            return "Oro";
        }
        return "Platino";        
    }

    public int[] rankingMillas(int n) {
        if (n < 0) throw new IllegalArgumentException("Cantidad negativa");

        int cantidad = Math.min(n, ranking.tamanio());
        int[] resultado = new int[cantidad];

        Usuario[] extraidos = new Usuario[cantidad];

        for (int i = 0; i < cantidad; i++) {
            extraidos[i] = ranking.extraerMaximo();
            resultado[i] = extraidos[i].identificador;
        }
        // Restaurar el heap y renovar los handles invalidados por las extracciones.
        for (Usuario usuario : extraidos)
            usuario.posicionHeap = ranking.insertar(usuario);
        return resultado;
    }

    public void iniciarPromocion(String nombre, double factor) {
        trie.agregarPromocionSinTope(nombre, factor);
    }

    public void iniciarPromocionConTope(String nombre, double factor, double tope) {
        trie.agregarPromocionConTope(nombre, factor, tope);
    }

    public void finalizarPromocion(String nombre) {
        trie.eliminarPromocion(nombre);
    }

    public int elMasAcumulador() {
        return arbol.idMasAcumulador();
    }

    public int elMasCanjeador() {
        return arbol.idMasCanjeador();
    }

    private boolean hayExclusividad(Usuario actual) {
        if (actual.exclusividad != null && actual.exclusividad != actual) {
            if (actual.exclusividad.exclusividad == actual && actual.identificador < actual.exclusividad.identificador) {
                return true;
            }
        }
        return false;
    }

    public int[][] paresTransferidoresExclusivos() {
        //Recorro todo el arbol y reviso que puntero de exclusividad. Si ambos nodos se apuntan entre sí, los agrego al array solo si el nodo A tiene un id menor al nodo B
        Usuario actual;
        int cantidadtotal = arbol.cardinal() / 2;
        int[][] temp = new int[cantidadtotal][2];
        int[][] res;
        int cantidadpares = 0;
        ABBUsuarios.ABBUsuarios_Iterador iter = arbol.iterador();
        if (arbol.cardinal() != 0) {
            while (iter.haySiguiente() == true) {
                actual = iter.siguiente();
                if (hayExclusividad(actual) == true) {
                    temp[cantidadpares][0] = actual.identificador;
                    temp[cantidadpares][1] = actual.exclusividad.identificador;
                    cantidadpares = cantidadpares + 1;
                }
            }
        }
        res = new int[cantidadpares][2];
        for (int i = 0; i < cantidadpares; i++) {
            res[i][0] = temp[i][0];
            res[i][1] = temp[i][1];
        }
        return res;
    }
}
