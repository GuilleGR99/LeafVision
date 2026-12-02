package com.leafvision.ui;

import javafx.scene.image.Image;

import java.io.File;

public final class ImageValidator {

    public static final long MAX_SIZE = 10L * 1024 * 1024;

    private ImageValidator() {
    }

    public static boolean hasValidExtension(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
    }

    // Devuelve el mensaje de error o null si la imagen es valida
    public static String validate(File file) {
        if (file == null || !file.isFile()) {
            return "No se ha encontrado el archivo seleccionado.";
        }

        if (!hasValidExtension(file)) {
            return "Formato no admitido. Selecciona una imagen JPG o PNG.";
        }

        if (file.length() > MAX_SIZE) {
            return "La imagen ocupa " + UiUtils.fileSize(file.length())
                    + ". El tamaño máximo permitido es 10 MB.";
        }

        Image image = new Image(file.toURI().toString());
        if (image.isError() || image.getWidth() <= 0) {
            return "No se ha podido leer la imagen. Puede que el archivo esté dañado.";
        }

        return null;
    }
}
