package aed.tp2;
// Tanto hayAnterior como anterior vienen incluidos en el template del TP. No se los implementa porque no se los utiliza en el TP y, como se puede ver en la plantilla correspondiente al taller de ABBs, allí tampoco se utilizan ni son exigidos.
public interface Iterador<T> {
    boolean haySiguiente();
    boolean hayAnterior();
    T siguiente();
    T anterior();
}
