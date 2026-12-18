package io.github.erazerzxp.powahengineered.orb;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** What pipes/hoppers may do on one side of the orb. Ids (ordinal) are saved: do not change the order. */
public enum SideMode {
    // Labels and colours exactly like Powah's I/O modes (Transfer)
    NONE(false, false, ChatFormatting.DARK_RED, "none"),
    INPUT(true, false, ChatFormatting.DARK_GRAY, "receive"),
    OUTPUT(false, true, ChatFormatting.DARK_GRAY, "extract"),
    BOTH(true, true, ChatFormatting.DARK_GRAY, "all");

    private final boolean input;
    private final boolean output;
    private final ChatFormatting color;
    private final String powahKey;

    SideMode(boolean input, boolean output, ChatFormatting color, String powahKey) {
        this.input = input;
        this.output = output;
        this.color = color;
        this.powahKey = powahKey;
    }

    public boolean canInput() { return input; }
    public boolean canOutput() { return output; }

    /** Same order as Powah's side configuration: both -> export -> import -> off. */
    public SideMode next() {
        return switch (this) {
            case BOTH -> OUTPUT;
            case OUTPUT -> INPUT;
            case INPUT -> NONE;
            case NONE -> BOTH;
        };
    }

    public static SideMode byId(int id) {
        return id >= 0 && id < values().length ? values()[id] : BOTH;
    }

    /** Powah's own text: Rec/Ext, Extract, Receive, Off (translated by Powah). */
    public Component label() {
        return Component.translatable("info.lollipop.io.mode." + powahKey).withStyle(color);
    }

    /** Like Powah's tooltip: "I/O Mode: Rec/Ext". */
    public Component displayName() {
        return Component.translatable("info.lollipop.io.mode").append(": ").withStyle(ChatFormatting.GRAY).append(label());
    }
}
