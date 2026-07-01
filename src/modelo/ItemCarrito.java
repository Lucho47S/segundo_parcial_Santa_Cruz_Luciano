package modelo;

import java.io.Serializable;

/**
 * @author Luciano Santa Cruz
 * Representa una linea del carrito de compras (un producto y la cantidad de ese producto.)
 */
public class ItemCarrito implements Serializable {

    private static final long serialVersionUID = 1L;
    private Producto producto;
    private int cantidad;
    
    //constructor
    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }
    
    //getters
    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    //setters
    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    /* Calcula el subtotal de esta linea del carrito */
    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    /* Formato de visualizacion dentro del ListView del carrito */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(producto.getNombre())
                .append("----------------")
                .append(cantidad);
        return sb.toString();
    }
}
