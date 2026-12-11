// Copyright (c) 2026 shyakdas

package ui.components.navigation.button

enum class ButtonVariant {
    /** Gradient fill. One per screen, for the main action. */
    PRIMARY,

    /** Outlined surface button for an alternative action. */
    SECONDARY,

    /** Same as [SECONDARY]; kept for existing call sites. */
    TERTIARY,

    /** Text-only button for low-emphasis actions such as "Skip". */
    GHOST,

    /** Soft red button for destructive actions. */
    DANGER,
}
