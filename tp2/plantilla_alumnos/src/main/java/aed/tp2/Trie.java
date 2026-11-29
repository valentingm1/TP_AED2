package aed.tp2;

public class Trie<T> {
    private Nodo raiz; //El inicio del trie

    private class Nodo {
        T valor;
        Nodo padre;
        Nodo[] hijos;
        Boolean esPalabra;

        
        Nodo (T data) {
            this.valor = data;
            this.padre = null;
            // NUEVO: Java exige el cast; este array privado solo recibe nodos de este trie.
            this.hijos = (Nodo[]) new Trie<?>.Nodo[58];//Todas las mayúsculas y minúsculas, sin contar acentos ni ñ
            this.esPalabra = false;
        }
    }

    public Trie() {
        raiz = new Nodo(null); //El null es el valor almacenado en el nodo, no el nodo en sí
    }

    public void agregarPalabra(String nombre, T nuevo) { //Agregar promocion con y sin tope son prácticamente iguales. Creo un auxiliar para manejar los procesos idénticos así no tengo código repetido 
        Nodo actual = raiz;
        for (int i = 0; i < nombre.length(); i++) {
            char letra = nombre.charAt(i);
            if (actual.hijos[letra - 'A'] == null) {
                actual.hijos[letra - 'A'] = new Nodo(null);
                actual.hijos[letra - 'A'].padre = actual;
            }
            actual = actual.hijos[letra - 'A'];
        }
        actual.valor = nuevo;
        actual.esPalabra = true;
    }

    public T devolverPalabra(String nombre) {
        Nodo actual = raiz;
        for (int i = 0; i < nombre.length(); i++) {
            char letra = nombre.charAt(i);
            if (actual.hijos[letra - 'A'] == null) {//Considero la posibilidad de que la palabra ya no exista
                return null; //En caso de no existir la palabra, devuelvo null
            }
            actual = actual.hijos[letra - 'A'];
        }
        if (actual.esPalabra == true) {
            return actual.valor;
        } else {
            return null;
        }
    }

    public void eliminarPalabra(String nombre) {
        Nodo actual = raiz;
        for (int i = 0; i < nombre.length(); i++) { //Recorre el trie buscando la última letra de la palabra
            char letra = nombre.charAt(i);
            actual = actual.hijos[letra - 'A'];
            // NUEVO: Si no existe el camino, no hay ninguna palabra que eliminar.
            if (actual == null) {
                return;
            }
        }
        // NUEVO: Borrado logico en O(|nombre|); conserva prefijos y otras palabras.
        actual.esPalabra = false;
        actual.valor = null;
    }
}
