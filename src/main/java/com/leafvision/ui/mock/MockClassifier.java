package com.leafvision.ui.mock;

import com.leafvision.ui.model.IdentificationResult;
import com.leafvision.ui.model.PredictionResponse;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Random;

// Simula las respuestas del servidor mientras no existe la conexion TCP
public class MockClassifier {

    public static final String MODEL_VERSION = "v1.0";

    // Nombre comun, nombre cientifico y descripcion
    private static final String[][] SPECIES = {
        {"Romero", "Salvia rosmarinus",
            "Arbusto aromático mediterráneo de hojas perennes, utilizado "
            + "comúnmente en cocina y con propiedades medicinales."},
        {"Lavanda", "Lavandula angustifolia",
            "Planta aromática de flores violetas muy apreciada en perfumería "
            + "y jardinería por su olor y su resistencia a la sequía."},
        {"Hiedra", "Hedera helix",
            "Planta trepadora de hoja perenne que se adhiere a muros y "
            + "árboles. Sus frutos son tóxicos si se ingieren."},
        {"Adelfa", "Nerium oleander",
            "Arbusto ornamental de flores rosas o blancas muy común en "
            + "jardines. Todas sus partes son tóxicas."},
        {"Menta", "Mentha spicata",
            "Hierba aromática de crecimiento rápido, usada en infusiones, "
            + "postres y como planta medicinal."},
        {"Aloe vera", "Aloe barbadensis",
            "Planta suculenta de hojas carnosas cuyo gel se emplea para "
            + "aliviar quemaduras e irritaciones de la piel."}
    };

    private static final Random RANDOM = new Random();

    public static String[] findSpecies(String commonName) {
        for (String[] species : SPECIES) {
            if (species[0].equals(commonName)) {
                return species;
            }
        }
        return SPECIES[0];
    }

    public static PredictionResponse classify(File image, int width, int height) {
        double roll = RANDOM.nextDouble();

        if (roll < 0.12) {
            return PredictionResponse.error("INTERNAL_ERROR",
                    "Se ha producido un error interno durante el procesamiento.");
        }

        String[] species = SPECIES[RANDOM.nextInt(SPECIES.length)];
        double confidence;

        if (roll < 0.35) {
            confidence = 0.50 + RANDOM.nextDouble() * 0.19;
        } else {
            confidence = 0.88 + RANDOM.nextDouble() * 0.11;
        }

        // Redondear a un decimal en porcentaje
        confidence = Math.round(confidence * 1000) / 1000.0;

        IdentificationResult result = new IdentificationResult(
                species[0], species[1], species[2], confidence,
                image, width, height, MockStore.get().getCurrentUser(),
                MODEL_VERSION, LocalDateTime.now());

        return PredictionResponse.ok(result);
    }
}
