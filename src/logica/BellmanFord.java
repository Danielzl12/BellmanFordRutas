package logica;

import modelo.Arista;
import modelo.Nodo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Algoritmo de Bellman-Ford para rutas mínimas desde un nodo origen
// Funciona con pesos negativos (a diferencia de Dijkstra)
public class BellmanFord {

    private double[] distancias;
    private int[]    predecesores;
    private int      numNodos;

    // Ejecuta el algoritmo y retorna el arreglo de distancias mínimas
    // Lanza IllegalStateException si detecta ciclo negativo
    public double[] calcular(List<Nodo> nodos, List<Arista> aristas, int idOrigen) {
        numNodos     = nodos.size();
        distancias   = new double[numNodos];
        predecesores = new int[numNodos];

        // Inicializar todo en infinito, solo el origen en 0
        for (int i = 0; i < numNodos; i++) {
            distancias[i]   = Double.MAX_VALUE;
            predecesores[i] = -1;
        }
        distancias[idOrigen] = 0;

        // Relajar todas las aristas n-1 veces
        for (int iter = 0; iter < numNodos - 1; iter++) {
            for (Arista a : aristas) {
                int    u = a.getOrigen().getId();
                int    v = a.getDestino().getId();
                double w = a.getPeso();

                // Relajación: si hay camino mejor pasando por u → v, actualizar
                if (distancias[u] != Double.MAX_VALUE && distancias[u] + w < distancias[v]) {
                    distancias[v]   = distancias[u] + w;
                    predecesores[v] = u;
                }
            }
        }

        // Iteración n: si aún se puede mejorar, hay ciclo negativo
        for (Arista a : aristas) {
            int    u = a.getOrigen().getId();
            int    v = a.getDestino().getId();
            double w = a.getPeso();
            if (distancias[u] != Double.MAX_VALUE && distancias[u] + w < distancias[v]) {
                throw new IllegalStateException(
                    "¡Ciclo negativo detectado! El grafo contiene un ciclo cuya suma de pesos es negativa.\n" +
                    "Bellman-Ford no puede garantizar rutas mínimas en este caso."
                );
            }
        }

        return distancias;
    }

    // Reconstruir la ruta desde el origen hasta idDestino usando los predecesores
    public List<Integer> reconstruirRuta(int idDestino) {
        List<Integer> ruta = new ArrayList<>();
        if (distancias == null || distancias[idDestino] == Double.MAX_VALUE) return ruta;

        // Seguir los predecesores de atrás hacia adelante
        int actual = idDestino;
        while (actual != -1) {
            ruta.add(actual);
            actual = predecesores[actual];
        }
        Collections.reverse(ruta);
        return ruta;
    }

    public double[] getDistancias()   { return distancias; }
    public int[]    getPredecesores() { return predecesores; }
}
