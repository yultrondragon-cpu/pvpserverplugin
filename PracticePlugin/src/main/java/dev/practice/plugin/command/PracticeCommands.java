package dev.practice.plugin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.practice.plugin.PracticePlugin;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Registers every command through Paper's Brigadier lifecycle API.
 * Commands whose backing manager is not built yet reply "not implemented"
 * through {@link #pending}. Each later stage replaces its stub.
 */
public final class PracticeCommands {

    private static final String ADMIN = "practice.admin";
    private final PracticePlugin plugin;

    public PracticeCommands(PracticePlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands registrar = event.registrar();
            registrar.register(practice().build(), "Main practice command", List.of("prac"));
            registrar.register(queue().build(), "Join or leave matchmaking queues");
            registrar.register(duel().build(), "Challenge another player");
            registrar.register(kit().build(), "Manage your personal kits");
            registrar.register(arena().build(), "Arena administration");
        });
    }

    // /practice [help|reload]
    private LiteralArgumentBuilder<CommandSourceStack> practice() {
        return Commands.literal("practice")
                .requires(s -> s.getSender().hasPermission("practice.use"))
                .executes(ctx -> pending(ctx, "main menu"))
                .then(Commands.literal("help").executes(ctx -> {
                    ctx.getSource().getSender().sendRichMessage(
                            "<aqua>/practice</aqua> menu | <aqua>/queue</aqua> join|leave | "
                                    + "<aqua>/duel</aqua> <player> | <aqua>/kit</aqua> | <aqua>/arena</aqua> (admin)");
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("reload")
                        .requires(s -> s.getSender().hasPermission(ADMIN))
                        .executes(ctx -> {
                            plugin.configuration().reload();
                            plugin.messages().send(ctx.getSource().getSender(), "reloaded");
                            return Command.SINGLE_SUCCESS;
                        }));
    }

    // /queue join <gamemode> | /queue leave | /queue status
    private LiteralArgumentBuilder<CommandSourceStack> queue() {
        return Commands.literal("queue")
                .requires(s -> s.getSender().hasPermission("practice.use") && s.getSender() instanceof Player)
                .then(Commands.literal("join")
                        .then(Commands.argument("gamemode", StringArgumentType.word())
                                .executes(ctx -> pending(ctx, "queue join"))))
                .then(Commands.literal("leave").executes(ctx -> pending(ctx, "queue leave")))
                .then(Commands.literal("status").executes(ctx -> pending(ctx, "queue status")));
    }

    // /duel <player> [gamemode] | /duel accept [player] | /duel decline [player]
    private LiteralArgumentBuilder<CommandSourceStack> duel() {
        return Commands.literal("duel")
                .requires(s -> s.getSender().hasPermission("practice.use") && s.getSender() instanceof Player)
                .then(Commands.literal("accept").executes(ctx -> pending(ctx, "duel accept")))
                .then(Commands.literal("decline").executes(ctx -> pending(ctx, "duel decline")))
                .then(Commands.argument("target", ArgumentTypes.player())
                        .executes(ctx -> {
                            Player target = resolvePlayer(ctx);
                            return pending(ctx, "duel challenge" + (target == null ? "" : " -> " + target.getName()));
                        })
                        .then(Commands.argument("gamemode", StringArgumentType.word())
                                .executes(ctx -> pending(ctx, "duel challenge with gamemode"))));
    }

    // /kit | /kit edit|rename|delete <slot>
    private LiteralArgumentBuilder<CommandSourceStack> kit() {
        return Commands.literal("kit")
                .requires(s -> s.getSender().hasPermission("practice.use") && s.getSender() instanceof Player)
                .executes(ctx -> pending(ctx, "kit menu"))
                .then(Commands.literal("edit").executes(ctx -> pending(ctx, "kit edit")))
                .then(Commands.literal("rename").executes(ctx -> pending(ctx, "kit rename")))
                .then(Commands.literal("delete").executes(ctx -> pending(ctx, "kit delete")));
    }

    // /arena list|register|remove|slots|reload (admin)
    private LiteralArgumentBuilder<CommandSourceStack> arena() {
        return Commands.literal("arena")
                .requires(s -> s.getSender().hasPermission(ADMIN))
                .then(Commands.literal("list").executes(ctx -> pending(ctx, "arena list")))
                .then(Commands.literal("register")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(ctx -> pending(ctx, "arena register"))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(ctx -> pending(ctx, "arena remove"))))
                .then(Commands.literal("reload").executes(ctx -> pending(ctx, "arena reload")));
    }

    private static Player resolvePlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        List<Player> found = ctx.getArgument("target", PlayerSelectorArgumentResolver.class)
                .resolve(ctx.getSource());
        return found.isEmpty() ? null : found.get(0);
    }

    private int pending(CommandContext<CommandSourceStack> ctx, String what) {
        CommandSender sender = ctx.getSource().getSender();
        sender.sendRichMessage("<yellow>'" + what + "' is not implemented yet (built in a later stage).");
        return Command.SINGLE_SUCCESS;
    }
}
