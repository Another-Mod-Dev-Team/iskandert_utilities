package net.unfamily.iskautils.obtaining;

import com.google.gson.JsonObject;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * Thin delegating record over the Library message standard
 * ({@code net.unfamily.iskalib.text.MessageSpec}, iska_lib {@code 1.16.0.0.0+}).
 *
 * <p>The JSON schema is owned by iska_lib from now on and is byte-identical here:
 * defaults {@code target=@a}, {@code in=chat}, {@code color=#FFFFFF}; invalid hex
 * &rarr; white + warn; unknown channel &rarr; chat + warn. Existing datapacks load unchanged.
 *
 * <p>Behavior change since Library {@code 1.16.0.0.0}: the {@code title} channel now
 * sends real title packets (previously fell back to chat). Public API
 * ({@code fromJson} / {@code send} / record accessors) is unchanged so callers compile as before.
 */
public record MessageSpec(
        String target,
        double distance,
        int rgb,
        Channel channel,
        String translationKey
) {
    public enum Channel {
        CHAT,
        ACTION_BAR,
        TITLE
    }

    public static MessageSpec fromJson(JsonObject obj, Logger logger, String contextId) {
        return fromLibrary(net.unfamily.iskalib.text.MessageSpec.fromJson(obj, logger, contextId));
    }

    public void send(CommandSourceStack source, Vec3 origin, Logger logger, String contextId) {
        toLibrary().send(source, origin, logger, contextId);
    }

    /** Converts to the Library-owned spec used for all delivery. */
    public net.unfamily.iskalib.text.MessageSpec toLibrary() {
        return new net.unfamily.iskalib.text.MessageSpec(
                target,
                distance,
                rgb,
                true,
                toLibraryChannel(channel),
                translationKey,
                net.unfamily.iskalib.text.MessageSpec.TextMode.TRANSLATABLE_KEY,
                null);
    }

    static MessageSpec fromLibrary(net.unfamily.iskalib.text.MessageSpec lib) {
        if (lib == null) {
            return null;
        }
        return new MessageSpec(
                lib.target(),
                lib.distance(),
                lib.rgb(),
                fromLibraryChannel(lib.channel()),
                lib.text());
    }

    private static net.unfamily.iskalib.text.MessageSpec.Channel toLibraryChannel(Channel channel) {
        if (channel == null) {
            return net.unfamily.iskalib.text.MessageSpec.Channel.CHAT;
        }
        return switch (channel) {
            case ACTION_BAR -> net.unfamily.iskalib.text.MessageSpec.Channel.ACTION_BAR;
            case TITLE -> net.unfamily.iskalib.text.MessageSpec.Channel.TITLE;
            default -> net.unfamily.iskalib.text.MessageSpec.Channel.CHAT;
        };
    }

    private static Channel fromLibraryChannel(net.unfamily.iskalib.text.MessageSpec.Channel channel) {
        if (channel == null) {
            return Channel.CHAT;
        }
        return switch (channel) {
            case ACTION_BAR -> Channel.ACTION_BAR;
            case TITLE -> Channel.TITLE;
            default -> Channel.CHAT;
        };
    }
}
