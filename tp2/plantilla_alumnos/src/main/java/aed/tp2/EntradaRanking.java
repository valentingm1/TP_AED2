package aed.tp2;
// Esta clase se crea por no poder hacer otro override de compareTo en la clase Usuario. Acá se implementa en función del criterio necesario para el heap, no para el árbol.
public class EntradaRanking implements Comparable<EntradaRanking> {
    private Usuario usuario;

    public EntradaRanking(Usuario usuario) {
        this.usuario = usuario;
    }

    public Usuario devolverUsuario() {
        return usuario;
    }

    @Override
    public int compareTo(EntradaRanking otra) {
        int orden = Double.compare(usuario.devolverSaldo(), otra.usuario.devolverSaldo());
        if (orden != 0) {
            return orden;
        }
        //Desempate por ID de usuario
        return Integer.compare(otra.usuario.devolverIdentificador(), usuario.devolverIdentificador());
    }
}
