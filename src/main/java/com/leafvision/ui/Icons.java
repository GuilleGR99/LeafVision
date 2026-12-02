package com.leafvision.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

// Iconos dibujados con SVGPath sobre una cuadricula de 24x24
public final class Icons {

    public static final String HOME =
            "M3 10.5 L12 3 L21 10.5 V20 a1 1 0 0 1 -1 1 H15 V14 H9 V21 H4 "
            + "a1 1 0 0 1 -1 -1 Z";
    public static final String CAMERA =
            "M4 7 H7.5 L9 5 H15 L16.5 7 H20 a1 1 0 0 1 1 1 V19 a1 1 0 0 1 -1 1 "
            + "H4 a1 1 0 0 1 -1 -1 V8 a1 1 0 0 1 1 -1 Z "
            + "M8.5 13 a3.5 3.5 0 1 0 7 0 a3.5 3.5 0 1 0 -7 0 Z";
    public static final String HISTORY =
            "M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0 Z M12 7 V12 L15.5 14";
    public static final String USER =
            "M8 7 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 Z "
            + "M4 21 V20 a6 6 0 0 1 6 -6 H14 a6 6 0 0 1 6 6 V21";
    public static final String LOGOUT =
            "M9 21 H5 a2 2 0 0 1 -2 -2 V5 a2 2 0 0 1 2 -2 H9 "
            + "M16 17 L21 12 L16 7 M21 12 H9";
    public static final String ARROW_LEFT = "M19 12 H5 M12 19 L5 12 L12 5";
    public static final String ARROW_RIGHT = "M5 12 H19 M12 5 L19 12 L12 19";
    public static final String CHEVRON_RIGHT = "M9 6 L15 12 L9 18";
    public static final String CALENDAR =
            "M5 5 H19 a2 2 0 0 1 2 2 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 "
            + "V7 a2 2 0 0 1 2 -2 Z M16 3 V7 M8 3 V7 M3 11 H21";
    public static final String IMAGE =
            "M5 3 H19 a2 2 0 0 1 2 2 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 "
            + "V5 a2 2 0 0 1 2 -2 Z M7 9 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0 Z "
            + "M21 15 L16 10 L5 21";
    public static final String CHIP =
            "M7 7 H17 V17 H7 Z M10 3 V7 M14 3 V7 M10 17 V21 M14 17 V21 "
            + "M3 10 H7 M3 14 H7 M17 10 H21 M17 14 H21";
    public static final String TRASH =
            "M3 6 H21 M8 6 V4 a1 1 0 0 1 1 -1 H15 a1 1 0 0 1 1 1 V6 "
            + "M19 6 L18 20 a1 1 0 0 1 -1 1 H7 a1 1 0 0 1 -1 -1 L5 6 "
            + "M10 11 V17 M14 11 V17";
    public static final String DOWNLOAD =
            "M21 15 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 V15 "
            + "M7 10 L12 15 L17 10 M12 15 V3";
    public static final String UPLOAD =
            "M21 15 V19 a2 2 0 0 1 -2 2 H5 a2 2 0 0 1 -2 -2 V15 "
            + "M17 8 L12 3 L7 8 M12 3 V15";
    public static final String BOOKMARK =
            "M19 21 L12 16 L5 21 V5 a2 2 0 0 1 2 -2 H17 a2 2 0 0 1 2 2 Z";
    public static final String REFRESH =
            "M21 12 a9 9 0 1 1 -2.64 -6.36 M21 3 V9 H15";
    public static final String X_CIRCLE =
            "M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0 Z M15 9 L9 15 M9 9 L15 15";
    public static final String CHECK = "M7 12.5 L10.5 16 L17 9";
    public static final String ALERT =
            "M12 3 L22 20 H2 Z M12 9.5 V13.5 M12 17 V17.01";
    public static final String LOCK =
            "M5 11 H19 V21 H5 Z M8 11 V7 a4 4 0 0 1 8 0 V11";
    public static final String CHECK_CIRCLE =
            "M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0 Z M8 12.5 L11 15.5 L16 9.5";
    public static final String INFO =
            "M3 12 a9 9 0 1 0 18 0 a9 9 0 1 0 -18 0 Z M12 11 V16 M12 8 V8.01";

    private static final String LEAF =
            "M21 3 C11 3 4 7.5 4 15 C4 17 4.6 18.6 5.5 19.8 C6.8 20.6 8.5 21 10 21 "
            + "C18 21 21.5 13 21 3 Z";
    private static final String LEAF_VEIN = "M3 22 C7 16 11 11 17 7";

    private Icons() {
    }

    public static Node icon(String path, double size) {
        SVGPath svg = new SVGPath();
        svg.setContent(path);
        svg.setFill(Color.TRANSPARENT);
        svg.setStrokeWidth(2);
        svg.setStrokeLineCap(StrokeLineCap.ROUND);
        svg.setStrokeLineJoin(StrokeLineJoin.ROUND);
        svg.getStyleClass().add("icon");

        return scaled(svg, size);
    }

    public static Node icon(String path, double size, String styleClass) {
        Node node = icon(path, size);
        node.getStyleClass().add(styleClass);
        return node;
    }

    // Hoja del logotipo, con relleno degradado
    public static Node leaf(double size) {
        SVGPath leaf = new SVGPath();
        leaf.setContent(LEAF);
        leaf.getStyleClass().add("logo-leaf");

        SVGPath vein = new SVGPath();
        vein.setContent(LEAF_VEIN);
        vein.setFill(Color.TRANSPARENT);
        vein.setStrokeWidth(1.4);
        vein.setStrokeLineCap(StrokeLineCap.ROUND);
        vein.getStyleClass().add("logo-vein");

        return scaled(new Group(leaf, vein), size);
    }

    // Hoja decorativa de color plano
    public static Node decorativeLeaf(double size, double rotate, double opacity) {
        SVGPath leaf = new SVGPath();
        leaf.setContent(LEAF);
        leaf.getStyleClass().add("deco-leaf");

        SVGPath vein = new SVGPath();
        vein.setContent(LEAF_VEIN);
        vein.setFill(Color.TRANSPARENT);
        vein.setStrokeWidth(0.8);
        vein.getStyleClass().add("deco-vein");

        Node node = scaled(new Group(leaf, vein), size);
        node.setRotate(rotate);
        node.setOpacity(opacity);
        return node;
    }

    // El rectangulo transparente mantiene todos los iconos con el mismo tamano
    private static Node scaled(Node shape, double size) {
        Rectangle box = new Rectangle(24, 24, Color.TRANSPARENT);
        Group inner = new Group(box, shape);
        inner.setScaleX(size / 24);
        inner.setScaleY(size / 24);
        return new Group(inner);
    }
}
