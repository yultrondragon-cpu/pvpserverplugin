package dev.practice.plugin.config;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.ArrayList;
import java.util.List;

/** Sends MiniMessage text from messages.yml. Placeholders are passed as key, value pairs. */
public final class MessageService {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ConfigurationManager configuration;

    public MessageService(ConfigurationManager configuration) {
        this.configuration = configuration;
    }

    public Component get(String key, String... placeholders) {
        String prefix = configuration.messages().getString("prefix", "");
        String raw = configuration.messages().getString(key, "<red>Missing message: " + key);
        return MM.deserialize(prefix + raw, resolvers(placeholders));
    }

    public void send(Audience to, String key, String... placeholders) {
        to.sendMessage(get(key, placeholders));
    }

    private static TagResolver resolvers(String[] kv) {
        List<TagResolver> list = new ArrayList<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            list.add(Placeholder.unparsed(kv[i], kv[i + 1]));
        }
        return TagResolver.resolver(list);
    }
}
