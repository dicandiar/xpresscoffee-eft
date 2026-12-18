package cl.duoc.xpresscoffee.controller;

import cl.duoc.xpresscoffee.model.*;
import cl.duoc.xpresscoffee.dao.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.geometry.Insets;
import java.util.Locale;
public class MainController {
    @FXML private TextField buscar;
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, String> codigo;
    @FXML private TableColumn<Producto, String> tipo;
    @FXML private TableColumn<Producto, String> nombre;
    @FXML private TableColumn<Producto, String> proveedor;
    @FXML private TableColumn<Producto, Number> stock;
    @FXML private TableColumn<Producto, EstadoProducto> estado;
    @FXML private TableColumn<Producto, String> precio;
    @FXML private Label mensaje;
    private final ProductoDAO dao = new ProductoJdbcDAO();
    private final ProveedorDAO proveedores = new ProveedorDAO();
    private final ObservableList<Producto> datos = FXCollections.observableArrayList();
    @FXML
    public void initialize() {
        codigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        tipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        nombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        proveedor.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getProveedor().getNombre()));
        stock.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getStock()));
        estado.setCellValueFactory(c -> new javafx.beans.property.ReadOnlyObjectWrapper<>(c.getValue().getEstado()));
        estado.setCellFactory(columna -> new TableCell<Producto, EstadoProducto>() {
            @Override
            protected void updateItem(EstadoProducto valor, boolean empty) {
                super.updateItem(valor, empty);
                setText(null);
                setGraphic(null);
                if (empty || valor == null) return;
                Label indicador = new Label(valor.toString());
                switch (valor) {
                    case AGOTADO -> indicador.setStyle("-fx-background-color: #FDE2E2; -fx-text-fill: #A61B1B;");
                    case BAJO_STOCK -> indicador.setStyle("-fx-background-color: #FFF1CC; -fx-text-fill: #795000;");
                    case DISPONIBLE -> indicador.setStyle("-fx-background-color: #DEF4E3; -fx-text-fill: #176B32;");
                }
                indicador.setPadding(new Insets(2, 6, 2, 6));
                setGraphic(indicador);
            }
        });
        precio.setCellValueFactory(c -> new ReadOnlyStringWrapper("$"+c.getValue().calcularPrecioFinal()));
        FilteredList<Producto> filtro = new FilteredList<>(datos, p -> true);
        tabla.setItems(filtro);
        buscar.textProperty().addListener((o, a, b) ->  {
            String q = b.toLowerCase(Locale.ROOT); filtro.setPredicate(p -> p.getCodigo().toLowerCase(Locale.ROOT).contains(q)||p.getProveedor().getNombre().toLowerCase(Locale.ROOT).contains(q));
        });
        cargarTabla();
    }
//PROBANDO ACTUALIZACIÓN

    private void cargarTabla() {
        try {
            datos.setAll(dao.obtenerTodos());
            long agotados = datos.stream().filter(p -> p.getEstado() == EstadoProducto.AGOTADO).count();
            long bajoStock = datos.stream().filter(p -> p.getEstado() == EstadoProducto.BAJO_STOCK).count();
            mensaje.setText(datos.size()+" productos registrados | Agotados: "+agotados+" | Bajo stock: "+bajoStock);
        } catch (Exception e) {
            mensaje.setText(e.getMessage());
            error(e);
        }
    }

    private void error(Exception e) {
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }

    @FXML
    private void onNuevo() {
        formulario(null);
    }

    @FXML
    private void onEditar() {
        Producto p = tabla.getSelectionModel().getSelectedItem();
        if (p!=null)formulario(p);
        else mensaje.setText("Seleccione un producto.");
    }

    @FXML
    private void onEliminar() {
        Producto p = tabla.getSelectionModel().getSelectedItem();
        if (p==null) {
            mensaje.setText("Seleccione un producto.");
            return;
        }
        if (new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar "+p.getCodigo()+"?", ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO)==ButtonType.YES) {
            try {
                dao.eliminar(p.getCodigo());
                cargarTabla();
            } catch (Exception e) {
                error(e);
            }
        }
    }

    private <T> ComboBox<T> combo(T[] valores) {
        return new ComboBox<>(FXCollections.observableArrayList(valores));
    }

    private void fila(GridPane g, int i, String texto, javafx.scene.Node n) {
        g.add(new Label(texto), 0, i);
        g.add(n, 1, i);
    }

    private void formulario(Producto p) {
        try {
            Dialog<ButtonType> d = new Dialog<>();
            d.setTitle(p==null?"Nuevo Producto":"Editar Producto");
            d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            GridPane g = new GridPane();
            g.setHgap(12);
            g.setVgap(9);
            g.setPadding(new Insets(15));
            TextField cod = new TextField(), nom = new TextField(), base = new TextField(), stock = new TextField("0"), cal = new TextField();
            cod.setPromptText("PRD-001");
            ComboBox<String> t = combo(new String[] {
                "Bebida","Comida"
            });
            Label est = new Label(EstadoProducto.AGOTADO.toString());
            stock.textProperty().addListener((o, a, b) -> {
                try {
                    est.setText(EstadoProducto.desdeStock(Integer.parseInt(b.trim())).toString());
                } catch (NumberFormatException | ValidacionNegocioException ex) {
                    est.setText("Stock inválido");
                }
            });
            ComboBox<Proveedor> prov = new ComboBox<>(FXCollections.observableArrayList(proveedores.listar()));
            Button nuevoProv = new Button("Nuevo proveedor");
            nuevoProv.setOnAction(e -> crearProveedor(prov));
            ComboBox<Tamano> tam = combo(Tamano.values());
            ComboBox<Temperatura> temp = combo(Temperatura.values());
            CheckBox leche = new CheckBox("Tiene leche"), veg = new CheckBox("Es vegano");
            ComboBox<TipoComida> tc = combo(TipoComida.values());
            fila(g, 0,"Código", cod);
            fila(g, 1,"Nombre", nom);
            fila(g, 2,"Tipo", t);
            fila(g, 3,"Precio base", base);
            fila(g, 4,"Stock", stock);
            fila(g, 5,"Estado", est);
            fila(g, 6,"Proveedor", new HBox(8, prov, nuevoProv));
            fila(g, 7,"Tamaño", tam);
            fila(g, 8,"Temperatura", temp);
            fila(g, 9,"Leche", leche);
            fila(g, 10,"Tipo comida", tc);
            fila(g, 11,"Vegano", veg);
            fila(g, 12,"Calorías", cal);
            Runnable campos = () ->  {
                boolean b = "Bebida".equals(t.getValue());
                tam.setDisable(!b);
                temp.setDisable(!b);
                leche.setDisable(!b);
                tc.setDisable(b);
                veg.setDisable(b);
                cal.setDisable(b);
            };
            t.valueProperty().addListener((o, a, b) -> campos.run());
            t.setValue("Bebida");
            campos.run();
            if (p!=null) {
                cod.setText(p.getCodigo());
                cod.setDisable(true);
                nom.setText(p.getNombre());
                base.setText(""+p.getPrecioBase());
                stock.setText(""+p.getStock());
                t.setValue(p.getTipo());
                for (Proveedor v:prov.getItems())if (v.getRut().equals(p.getProveedor().getRut()))prov.setValue(v);
                if (p instanceof Bebida b) {
                    tam.setValue(b.getTamano());
                    temp.setValue(b.getTemperatura());
                    leche.setSelected(b.getTieneLeche());
                } else if (p instanceof Comida a) {
                    tc.setValue(a.getTipoComida());
                    veg.setSelected(a.getEsVegano());
                    cal.setText(""+a.getCalorias());
                }
            }
            d.getDialogPane().setContent(g);
            d.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, e ->  {
                try {
                    int pr = Integer.parseInt(base.getText().trim());
                    int st = Integer.parseInt(stock.getText().trim());
                    EstadoProducto estadoActual = EstadoProducto.desdeStock(st);
                    Producto x;
                    if ("Bebida".equals(t.getValue())) {
                        x = new Bebida(cod.getText().trim(), nom.getText(), pr, st, estadoActual, prov.getValue(), tam.getValue(), temp.getValue(), leche.isSelected());
                    } else {
                        x = new Comida(cod.getText().trim(), nom.getText(), pr, st, estadoActual, prov.getValue(), tc.getValue(), veg.isSelected(), Integer.parseInt(cal.getText().trim()));
                    }
                    if (p==null)dao.insertar(x);
                    else dao.actualizar(x);
                } catch (NumberFormatException ex) {
                    e.consume(); error(new ValidacionNegocioException("Ingrese números enteros en precio, stock y calorías."));
                } catch (Exception ex) {
                    e.consume(); error(ex);
                }
            });
            if (d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)cargarTabla();
        } catch (Exception e) {
            error(e);
        }
    }

    private void crearProveedor(ComboBox<Proveedor> combo) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Nuevo proveedor");
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        TextField rut = new TextField(), nom = new TextField(), tel = new TextField(), zona = new TextField();
        fila(g, 0,"RUT", rut);
        fila(g, 1,"Nombre", nom);
        fila(g, 2,"Teléfono", tel);
        fila(g, 3,"Zona de origen", zona);
        d.getDialogPane().setContent(g);
        d.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, e ->  {
            try {
                Proveedor v = new Proveedor(rut.getText(), nom.getText(), tel.getText(), zona.getText()); proveedores.insertar(v); combo.getItems().add(v); combo.setValue(v);
            } catch (Exception ex) {
                e.consume(); error(ex);
            }
        });
        d.showAndWait();
    }
}
