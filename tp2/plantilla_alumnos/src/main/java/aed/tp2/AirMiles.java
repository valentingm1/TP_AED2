package aed.tp2;

public class AirMiles implements SistemaAirMiles {
    /*COMPLETAR*/
    //Los usuarios es un ABB para agregarlos, con un heap para tenerlos en orden?
    //las promocioes son ??? 
    //seria conveniente guardar a los mas acumuladores y canjeadores como un atributo aparte? considerando que nos piden complejidad 1 por lo que no los podemos busacar en un arbol
    // Todos los comentarios con "NUEVO:" hay que sacarlos
    ABB<Usuario> arbol;
    Trie<Promocion> trie;
    Usuario masAcumulador;
    Usuario masCanjeador;
    private MaxHeap<EntradaRanking> ranking;

    public AirMiles() {
        arbol = new ABB<>();
        trie = new Trie<>();
        // NUEVO: EntradaRanking define compareTo; el heap ya no recibe un comparador.
        ranking = new MaxHeap<>();
        masAcumulador = null;
        masCanjeador = null;
        Promocion promo = new Promocion(1, false, 0);
        trie.agregarPalabra("NoPromo", promo);
    }

    // NUEVO: La entrada conserva el usuario; al cambiar sus millas solo hay que reordenarla.
    private void actualizarRanking(Usuario usuario) {
        Handle<EntradaRanking> posicion = usuario.devolverPosicionHeap();
        posicion.modificar(posicion.valor());
    }

    private double factorUsuario(Usuario actual) {
        // NUEVO: El factor depende del historico; recibir o gastar millas no lo cambia.
        double millas = actual.devolverMillasAcumuladas();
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
        Usuario nuevo = new Usuario(id);
        if (arbol.cardinal() == 0) { //Si nuevo es el primer usuario del sistema, lo asigna como mas acumulador y mas canjeador
            masAcumulador = nuevo;
            masCanjeador = nuevo;
        }
        arbol.insertar(nuevo);
        // NUEVO: El ABB y el heap comparten el mismo usuario; el handle permite reordenarlo.
        nuevo.asignarPosicionHeap(ranking.insertar(new EntradaRanking(nuevo)));
    }

    public void registrarUsuarioConReferidor(int id, int ref) {
        Usuario nuevo = new Usuario(id);
        arbol.insertar(nuevo);
        Usuario referidor = new Usuario(ref); //Creo un usuario temporal con el mismo id del referidor para poder buscarlo en el arbol. Es la única manera que encontré de buscar un usuario por id int en una clase genérica
        referidor = arbol.devolver(referidor);
        nuevo = arbol.devolver(nuevo);

        referidor.sumarMillasAcumuladas(500);
        // NUEVO: Reordenar al referidor antes de insertar otro usuario en el heap.
        actualizarRanking(referidor);
        // NUEVO: El bono del referido es fijo: 500 millas, independientemente de su ID.
        nuevo.sumarMillasAcumuladas(500);
        nuevo.asignarPosicionHeap(ranking.insertar(new EntradaRanking(nuevo)));
        if (referidor.devolverMillasAcumuladas() > masAcumulador.devolverMillasAcumuladas()) {
            masAcumulador = referidor;
        }
    }

    public void acumularMillas(int id, double distancia, String nombrePromo) {
        Usuario actual = new Usuario(id);
        actual = arbol.devolver(actual);
        Promocion promo = trie.devolverPalabra(nombrePromo);
        // NUEVO: Si la promocion no existe o fue finalizada, se aplica factor 1.
        if (promo == null) {
            promo = trie.devolverPalabra("NoPromo");
        }
        double factorU = factorUsuario(actual);
        double millasAGanar = distancia * factorU * promo.devolverFactor();
        if (promo.devolverConTope() == true) {
            if (millasAGanar <= promo.devolverTope()) {
                actual.sumarMillasAcumuladas(millasAGanar);
                promo.bajarTope(millasAGanar);
            } else {
                actual.sumarMillasAcumuladas(distancia * factorU);
                if (millasAGanar == promo.devolverTope()) {
                    trie.eliminarPalabra(nombrePromo);
                }
            }
        } else {
            actual.sumarMillasAcumuladas(millasAGanar);
        }
        // NUEVO: El vuelo cambia el saldo: se reordena solo la entrada de este usuario.
        actualizarRanking(actual);
        if (actual.devolverMillasAcumuladas() > masAcumulador.devolverMillasAcumuladas()) {
            masAcumulador = actual;
        }
    }

    public void canjearMillas(int id, double cantidad) {
        Usuario actual = new Usuario(id);
        actual = arbol.devolver(actual);
        actual.sumarMillasCanjeadas(cantidad);
        // NUEVO: El canje reduce el saldo disponible, pero conserva el historico.
        actualizarRanking(actual);
        if (actual.devolverMillasCanjeadas() + actual.devolverMillasTransferidas() > masCanjeador.devolverMillasCanjeadas() + masCanjeador.devolverMillasTransferidas()) {
            masCanjeador = actual;
        }
    }

    public void transferirMillas(int origen, int destino, double cantidad) {
        Usuario transferidor = new Usuario(origen);
        Usuario transferido = new Usuario(destino);
        transferidor = arbol.devolver(transferidor);
        transferido = arbol.devolver(transferido);
        transferidor.sumarMillasTransferidas(cantidad);
        // NUEVO: Actualizar cada prioridad antes de modificar la siguiente.
        actualizarRanking(transferidor);
        // NUEVO: Lo recibido aumenta el saldo, no la categoria ni el acumulado historico.
        transferido.sumarMillasRecibidas(cantidad);
        actualizarRanking(transferido);
        if (transferidor.devolverExclusividad() == null || transferidor.devolverExclusividad() == transferido) {
            transferidor.exclusivo(transferido);
        } else {
            transferidor.noExclusivo();
        }
        if (transferido.devolverExclusividad() == null || transferido.devolverExclusividad() == transferidor) {
            transferido.exclusivo(transferidor);
        } else {
            // NUEVO: Recibir de otra persona tambien rompe la exclusividad del receptor.
            transferido.noExclusivo();
        }
        if (transferidor.devolverMillasCanjeadas() + transferidor.devolverMillasTransferidas() > masCanjeador.devolverMillasCanjeadas() + masCanjeador.devolverMillasTransferidas()) {
            masCanjeador = transferidor;
        }
    }

    public double consultarSaldo(int id) {
        Usuario actual = new Usuario(id);
        actual = arbol.devolver(actual);
        return actual.devolverSaldo();
    }

    public String consultarCategoria(int id) {
        Usuario actual = new Usuario(id);
        actual = arbol.devolver(actual);
        // NUEVO: La categoria usa vuelos y bonos historicos, igual que factorUsuario.
        double millas = actual.devolverMillasAcumuladas();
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

        EntradaRanking[] extraidos = new EntradaRanking[cantidad];

        for (int i = 0; i < cantidad; i++) {
            extraidos[i] = ranking.extraerMaximo();
            resultado[i] = extraidos[i].devolverUsuario().devolverIdentificador();
        }
        // NUEVO: Restaurar el heap y renovar los handles invalidados por las extracciones.
        // NUEVO: No se amplia el array al reinsertar: se conserva O(N log U).
        for (EntradaRanking entrada : extraidos)
            entrada.devolverUsuario().asignarPosicionHeap(ranking.insertar(entrada));
        return resultado;
    }

    public void iniciarPromocion(String nombre, double factor) {
        Promocion promo = new Promocion(factor, false, 0);
        trie.agregarPalabra(nombre, promo);
    }

    public void iniciarPromocionConTope(String nombre, double factor, double tope) {
        Promocion promo = new Promocion(factor, true, tope);
        trie.agregarPalabra(nombre, promo);
    }

    public void finalizarPromocion(String nombre) {
        trie.eliminarPalabra(nombre);
    }

    public int elMasAcumulador() {
        // NUEVO: Sin usuarios no hay maximo; devolver -1 evita acceder a null y cuesta O(1).
        if (masAcumulador == null) return -1;
        return masAcumulador.devolverIdentificador();
    }

    public int elMasCanjeador() {
        // NUEVO: Se devuelve -1 en el sistema vacio, manteniendo la consulta en O(1).
        if (masCanjeador == null) return -1;
        return masCanjeador.devolverIdentificador();
    }

    private boolean hayExclusividad(Usuario actual) {
        if (actual.devolverExclusividad() != null && actual.devolverExclusividad() != actual) {
            if (actual.devolverExclusividad().devolverExclusividad() == actual && actual.devolverIdentificador() < actual.devolverExclusividad().devolverIdentificador()) {
                return true;
            }
        }
        return false;
    }

    public int[][] paresTransferidoresExclusivos() {
        //Recorro todo el arbol y reviso que puntero de exclusividad. Si ambos nodos se apuntan entre sí, los agrego al array solo si el nodo A tiene un id menor al nodo B
        Usuario actual;
        int cantidadtotal = arbol.cardinal() / 2; //Si hay n usuarios, la máxima cantidad de pares sería n sobre 2. Si n es impar, se redondea para abajo
        int[][] temp = new int[cantidadtotal][2]; //Creo un array temporal con el tamaño máximo posible de pares
        int[][] res;
        int cantidadpares = 0;
        ABB<Usuario>.ABB_Iterador iter = arbol.iterador();
        if (arbol.cardinal() != 0) {
            while (iter.haySiguiente() == true) {
                actual = iter.siguiente();
                if (hayExclusividad(actual) == true) {
                    temp[cantidadpares][0] = actual.devolverIdentificador();
                    temp[cantidadpares][1] = actual.devolverExclusividad().devolverIdentificador();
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
