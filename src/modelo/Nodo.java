package modelo;

// Representa una ciudad (nodo) del grafo dirigido
public class Nodo {
    private int id;
    private String nombre;

    public Nodo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() { return nombre; }
}
