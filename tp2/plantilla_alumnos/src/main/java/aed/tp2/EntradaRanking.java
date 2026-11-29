package aed.tp2;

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
