package com.caa.documentos;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.stage.Window;

/**
 * Controlador de la barra de herramientas del expediente.
 *
 * <p>La barra vive en {@code barra-expediente.fxml} y se incluye desde
 * {@code temp-view.fxml}. Este controlador se encarga únicamente de la
 * presentación (modo compacto, controles de texto) y delega las acciones
 * del expediente en {@link DocumentosController}.</p>
 */
public class BarraExpedienteController {

    private static final String COMPACT_CLASS = "compact";

    @FXML
    private HBox toolbar;

    @FXML
    private ComboBox<Integer> tamanoTexto;

    @FXML
    private ComboBox<String> fuenteTexto;

    @FXML
    private CheckBox ajusteLinea;

    @FXML
    private Button abrir;

    @FXML
    private Button guardar;

    @FXML
    private Button exportar;

    @FXML
    private Button eliminar;

    @FXML
    private Button expediente;

    @FXML
    private Button imagen;

    @FXML
    private Button opcionesImagen;

    @FXML
    private Button tabla;

    @FXML
    private Button opcionesTabla;

    @FXML
    private Label contadorTablas;

    @FXML
    private Button agregarFirma;

    @FXML
    private Button borrarFirma;

    @FXML
    private Button deshacer;

    @FXML
    private Button rehacer;

    private DocumentosController controlador;
    private double widePrefWidth = -1;
    private boolean escenaPreparada;

    @FXML
    private void initialize() {
        tamanoTexto.getItems().setAll(10, 12, 14, 16, 18, 24);
        tamanoTexto.setValue(12);
        fuenteTexto.getItems().setAll(Font.getFamilies());
        fuenteTexto.setValue("System");
        ajusteLinea.setSelected(true);

        toolbar.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) prepararEscena(escena);
        });
    }

    /**
     * Conecta la barra con las acciones del expediente demo.
     */
    public void vincular(DocumentosController controlador) {
        this.controlador = controlador;

        abrir.setOnAction(evento -> controlador.onAbrir());
        guardar.setOnAction(evento -> controlador.guardarManual());
        exportar.setOnAction(evento -> controlador.exportar(ventana()));
        eliminar.setOnAction(evento -> controlador.onEliminar());
        expediente.setOnAction(evento -> controlador.abrirFormulario());

        imagen.setOnAction(evento -> controlador.onImagenes());
        opcionesImagen.setOnAction(evento -> controlador.mostrarOpcionesImagen(opcionesImagen));
        tabla.setOnAction(evento -> controlador.onTabla());
        opcionesTabla.setOnAction(evento -> controlador.mostrarTablasCargadas(opcionesTabla));

        agregarFirma.setOnAction(evento -> controlador.onAgregarFirma());
        borrarFirma.setOnAction(evento -> controlador.onBorrarFirma());

        deshacer.setOnAction(evento -> controlador.deshacerContenido());
        rehacer.setOnAction(evento -> controlador.rehacerContenido());

        tamanoTexto.valueProperty().addListener((obs, anterior, nuevo) ->
                controlador.aplicarTipografia(nuevo, fuenteTexto.getValue()));
        fuenteTexto.valueProperty().addListener((obs, anterior, nuevo) ->
                controlador.aplicarTipografia(tamanoTexto.getValue(), nuevo));
        ajusteLinea.selectedProperty().addListener((obs, anterior, nuevo) ->
                controlador.aplicarAjusteLinea(Boolean.TRUE.equals(nuevo)));

        controlador.aplicarTipografia(tamanoTexto.getValue(), fuenteTexto.getValue());
        controlador.aplicarAjusteLinea(ajusteLinea.isSelected());
    }

    private Window ventana() {
        Scene escena = toolbar.getScene();
        return escena == null ? null : escena.getWindow();
    }

    /**
     * Refleja en la flecha de Tabla cuántas tablas tiene cargado el
     * expediente seleccionado.
     */
    public void actualizarCantidadTablas(int cantidad) {
        if (contadorTablas == null) return;
        contadorTablas.setText(String.valueOf(Math.max(0, cantidad)));
        contadorTablas.getStyleClass().remove("table-count-active");
        if (cantidad > 0) contadorTablas.getStyleClass().add("table-count-active");
        opcionesTabla.setAccessibleText(cantidad == 0
                ? "No hay tablas cargadas"
                : cantidad == 1 ? "1 tabla cargada" : cantidad + " tablas cargadas");
        opcionesTabla.setTooltip(new Tooltip(opcionesTabla.getAccessibleText()));
    }

    /**
     * Ancho que necesita la barra para mostrarse completa, con etiquetas.
     * Conviene llamarlo con la escena ya asignada y el CSS aplicado.
     */
    public double anchoPreferidoExtendido() {
        return Math.max(medirAncho(toolbar), widePrefWidth);
    }

    private void prepararEscena(Scene escena) {
        if (escenaPreparada) return;
        escenaPreparada = true;

        Platform.runLater(() -> {
            widePrefWidth = medirAncho(toolbar);
            actualizarModoCompacto(escena.getWidth());
            instalarTooltips(escena.getRoot());
        });

        escena.widthProperty().addListener((obs, anterior, nuevo) ->
                actualizarModoCompacto(nuevo.doubleValue()));
    }

    /**
     * Ancho que ocupa la barra completa en una sola fila. FlowPane.prefWidth()
     * devuelve su longitud de salto, no la suma de los hijos, por eso se
     * calcula sumando el ancho preferido de cada sección.
     */
    private double medirAncho(HBox toolbar) {
        double total = toolbar.getInsets().getLeft() + toolbar.getInsets().getRight();
        int grupos = 0;
        for (Node hijo : toolbar.getChildren()) {
            if (hijo instanceof Region && hijo.isManaged()) {
                total += ((Region) hijo).prefWidth(-1);
                grupos++;
            }
        }
        total += toolbar.getSpacing() * Math.max(0, grupos - 1);
        return total;
    }

    /**
     * Si el ancho disponible no alcanza para las etiquetas, se activa el modo
     * compacto: los botones muestran solo el icono y la barra permanece en una
     * sola fila, sin que ningún elemento quede fuera de la vista.
     */
    private void actualizarModoCompacto(double anchoEscena) {
        if (widePrefWidth <= 0) return;

        boolean necesitaCompacto = anchoEscena - 2 < widePrefWidth + 4;
        boolean estaCompacto = toolbar.getStyleClass().contains(COMPACT_CLASS);

        if (necesitaCompacto && !estaCompacto) {
            toolbar.getStyleClass().add(COMPACT_CLASS);
            toolbar.requestLayout();
        } else if (!necesitaCompacto && estaCompacto) {
            toolbar.getStyleClass().remove(COMPACT_CLASS);
            toolbar.requestLayout();
        }
    }

    private void instalarTooltips(Parent root) {
        for (Node nodo : root.lookupAll(".button")) {
            if (nodo instanceof Button) {
                Button boton = (Button) nodo;
                String texto = boton.getAccessibleText();
                if (texto != null && !texto.isBlank() && boton.getTooltip() == null) {
                    boton.setTooltip(new Tooltip(texto));
                }
            }
        }
    }
}
