package com.leafvision.ui.model;

// Respuesta del analisis tal y como la necesita la interfaz
public class PredictionResponse {

    private final boolean success;
    private final IdentificationResult result;
    private final String errorCode;
    private final String message;

    private PredictionResponse(boolean success, IdentificationResult result,
                               String errorCode, String message) {
        this.success = success;
        this.result = result;
        this.errorCode = errorCode;
        this.message = message;
    }

    public static PredictionResponse ok(IdentificationResult result) {
        return new PredictionResponse(true, result, null, null);
    }

    public static PredictionResponse error(String errorCode, String message) {
        return new PredictionResponse(false, null, errorCode, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public IdentificationResult getResult() {
        return result;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }
}
