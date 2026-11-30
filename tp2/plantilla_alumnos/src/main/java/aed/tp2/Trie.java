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
            //No quisimos importar arraylist de java por como está aclarado el asunto de bibliotecas en el enunciado del TP. En caso de haber podido utilizar la biblioteca de java, se hubiera importado y aplicado arraylist.
            this.hijos = (Nodo[]) new Trie<?>.Nodo[256];//se amplia la cantidad de caracteres de la entrega y se contempla en los tests propios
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
            if (actual.hijos[letra] == null) {
                actual.hijos[letra] = new Nodo(null);
                actual.hijos[letra].padre = actual;
            }
            actual = actual.hijos[letra];
        }
        actual.valor = nuevo;
        actual.esPalabra = true;
    }

    public T devolverPalabra(String nombre) {
        Nodo actual = raiz;
        for (int i = 0; i < nombre.length(); i++) {
            char letra = nombre.charAt(i);
            if (actual.hijos[letra] == null) {//Considero la posibilidad de que la palabra ya no exista
                return null; //En caso de no existir la palabra, devuelvo null
            }
            actual = actual.hijos[letra];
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
            actual = actual.hijos[letra];
            if (actual == null) {
                return;
            }
        }
        actual.esPalabra = false;
        actual.valor = null;
    }
}
