package controlador;

import modelo.ItemCarrito;
import modelo.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Luciano Santa Cruz
 * Controlador de la pantalla principal del sistema de ventas
 */
public class Controlador {
    protected static final String RUTA_DATOS = "productos.dat";
    protected static final String RUTA_TICKET = "ticket.txt";

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;
    @FXML
    private TextField txtCantidad;
    @FXML
    private ListView<ItemCarrito> listCarrito;
    @FXML
    private Label lblMensaje;

    private ObservableList<Producto> productosObservable;
    private ObservableList<ItemCarrito> carritoObservable;

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        carritoObservable = FXCollections.observableArrayList();
        listCarrito.setItems(carritoObservable);

        cargarProductos();
    }

    @SuppressWarnings("unchecked")
    private void cargarProductos() {
        List<Producto> lista;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RUTA_DATOS))) {
            lista = (List<Producto>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            mostrarMensaje("Error al leer el archivo de productos: " + e.getMessage());
            lista = new ArrayList<>();
        }
        productosObservable = FXCollections.observableArrayList(lista);
        tablaProductos.setItems(productosObservable);
    }

    /* Agrega el producto seleccionado, con la cantidad indicada, al carrito de compras */
    @FXML
    private void agregarAlCarrito() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("La cantidad ingresada no es valida.");
            return;
        }

        if (cantidad <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a 0.");
            return;
        }

        ItemCarrito itemExistente = null;
        int cantidadEnCarrito = 0;
        int i = 0;
        while (i < carritoObservable.size()) {
            ItemCarrito item = carritoObservable.get(i);
            if (item.getProducto() == seleccionado) {
                itemExistente = item;
                cantidadEnCarrito = item.getCantidad();
            }
            i++;
        }

        if (cantidad + cantidadEnCarrito > seleccionado.getStock()) {
            mostrarMensaje("Stock insuficiente para " + seleccionado.getNombre() + ".");
            return;
        }

        if (itemExistente != null) {
            itemExistente.setCantidad(itemExistente.getCantidad() + cantidad);
            listCarrito.refresh();
        } else {
            carritoObservable.add(new ItemCarrito(seleccionado, cantidad));
        }

        mostrarMensaje("");
        txtCantidad.clear();
    }

    /* valida el carrito, genera el ticket, actualiza stock y limpia el carrito */
    @FXML
    private void confirmarCompra() {
        if (carritoObservable.isEmpty()) {
            mostrarMensaje("El carrito esta vacio.");
            return;
        }

        double total = 0.0;
        StringBuilder contenidoTicket = new StringBuilder();

        int i = 0;
        while (i < carritoObservable.size()) {
            ItemCarrito item = carritoObservable.get(i);
            double subtotal = item.getSubtotal();
            total += subtotal;
            contenidoTicket.append(item.getProducto().getNombre())
                    .append(" - ")
                    .append(item.getCantidad())
                    .append(" - ")
                    .append(subtotal)
                    .append("\n");
            i++;
        }
        contenidoTicket.append("TOTAL A PAGAR: $").append(total);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_TICKET))) {
            bw.write(contenidoTicket.toString());
        } catch (IOException e) {
            mostrarMensaje("Error al generar el ticket: " + e.getMessage());
            return;
        }

        i = 0;
        while (i < carritoObservable.size()) {
            ItemCarrito item = carritoObservable.get(i);
            Producto producto = item.getProducto();
            producto.setStock(producto.getStock() - item.getCantidad());
            i++;
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RUTA_DATOS))) {
            oos.writeObject(new ArrayList<>(productosObservable));
        } catch (IOException e) {
            mostrarMensaje("Error al guardar los productos: " + e.getMessage());
            return;
        }

        carritoObservable.clear();
        tablaProductos.refresh();
        mostrarMensaje("Compra confirmada. Ticket generado correctamente.");
    }

    /* Muestra un mensaje en la pantalla */
    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }
    
    
}
