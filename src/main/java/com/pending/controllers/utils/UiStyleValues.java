package com.pending.controllers.utils;

import javafx.scene.paint.Color;

/**
 * Stores shared programmatic styling values for JavaFX controls.
 */
public final class UiStyleValues {
    /**
     * Creates a new UiStyleValues instance.
     */
    private UiStyleValues() {
    }

    public static final String FONT_FAMILY = "System";

    public static final Color NAVY = Color.web("#0b2d5b");
    public static final Color MUTED_GRAY = Color.web("#555555");
    public static final Color NEUTRAL_GRAY = Color.web("#777777");
    public static final Color SUCCESS_GREEN = Color.web("#2E7D32");
    public static final Color ERROR_RED = Color.web("#D62828");
    public static final Color WARNING_AMBER = Color.web("#D4A017");

    public static final double CARD_PADDING = 15.0;
    public static final double CARD_SPACING = 10.0;
    public static final double MEMBER_CARD_WIDTH = 323.0;
    public static final double DETAILS_BUTTON_HEIGHT = 42.0;
    public static final double REQUEST_BUTTON_HEIGHT = 45.0;
    public static final double USER_ICON_SIZE = 22.0;
    public static final double CARD_HEADING_FONT_SIZE = 16.0;
    public static final double CARD_LABEL_FONT_SIZE = 13.0;
    public static final double HOME_HEADER_FONT_SIZE = 18.0;
    public static final double HOME_HEADER_TOP_MARGIN = 15.0;
}
