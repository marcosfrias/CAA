/*
 * Copyright (C) 2026 marcos frias Software & Consulting
 * Licensed under the Apache License, Version 2.0.
 */
package com.caa.app;

import com.caa.calendario.CalendarioController;


import javafx.application.Application;
import javafx.stage.Stage;
import java.util.Locale;

/** Punto de entrada de JavaFX y configuración general de la aplicación. */
public class CaaApp extends Application {

    public static final String PROPIEDAD_ACTIVIDAD = "actividad";

    private CalendarioController calendarioController;

    @Override
    public void start(Stage stage) {
        fijarLocaleArgentina();
        calendarioController = new CalendarioController();
        calendarioController.iniciar(stage);
    }

    @Override
    public void stop() {
        if (calendarioController != null) calendarioController.cerrar();
    }

    public static void fijarLocaleArgentina() {
        Locale argentina = Locale.forLanguageTag("es-AR");
        Locale.setDefault(argentina);
        Locale.setDefault(Locale.Category.DISPLAY, argentina);
        Locale.setDefault(Locale.Category.FORMAT, argentina);
    }

    public static void main(String[] args) {
        fijarLocaleArgentina();
        launch(args);
    }
}
