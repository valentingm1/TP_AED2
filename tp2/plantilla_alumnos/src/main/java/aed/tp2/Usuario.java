package aed.tp2;

public class Usuario implements Comparable<Usuario>{
    private int identificador;
    private double millasAcumuladas;
    private double millasCanjeadas;
    private double millasTransferidas;
    private double millasRecibidas;
    private Handle<EntradaRanking> posicionHeap;
    private Usuario exclusividad; //Si es null, no hubo transferencias. Si apunta a otro usuario, solo hizo transferencias con ese. Si apunta a sí mismo, hizo transferencias con más de uno

    Usuario (int data){
            this.identificador = data;
            this.millasAcumuladas = 0;
            this.millasCanjeadas = 0;
            this.millasTransferidas = 0;
            this.millasRecibidas = 0;
            this.exclusividad = null;
        }    

    public int devolverIdentificador() {
        return this.identificador;
    }

    public double devolverMillasAcumuladas() {
        return this.millasAcumuladas;
    }

    public double devolverMillasCanjeadas() {
        return this.millasCanjeadas;
    }

    public double devolverMillasTransferidas() {
        return this.millasTransferidas;
    }

    public double devolverMillasRecibidas() {
        return this.millasRecibidas;
    }

    public double devolverSaldo() {
        return millasAcumuladas + millasRecibidas - millasCanjeadas - millasTransferidas;
    }

    public Handle<EntradaRanking> devolverPosicionHeap() {
        return this.posicionHeap;
    }

    public void asignarPosicionHeap(Handle<EntradaRanking> posicion) {
        this.posicionHeap = posicion;
    }

    public Usuario devolverExclusividad() {
        return this.exclusividad;
    }

    public void sumarMillasAcumuladas(double millas) {
        this.millasAcumuladas = this.millasAcumuladas + millas;
    }

    public void sumarMillasCanjeadas(double millas) {
        this.millasCanjeadas = this.millasCanjeadas + millas;
    }

    public void sumarMillasTransferidas(double millas) {
        this.millasTransferidas = this.millasTransferidas + millas;
    }

    public void sumarMillasRecibidas(double millas) {
        this.millasRecibidas = this.millasRecibidas + millas;
    }

    public void exclusivo(Usuario otro){
        this.exclusividad = otro;
    }

    public void noExclusivo() {
        this.exclusividad = this;
    }
// Este override define el criterio para al ABB, en la clase EntradaRanking se implementa el criterio para el MaxHeap.
    @Override
    public int compareTo(Usuario otro) {
        return (this.identificador - otro.devolverIdentificador());
    }

}
