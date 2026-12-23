package com.tonywww.foodindustrial.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
//? if >=26.1 {
/*import net.minecraft.commands.Commands;
*///?}
//? if >=26.4 {
/*import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
*///?} else {
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.SharedSuggestionProvider;
//?}

/**
 * Command arguments and permissions whose vanilla API differs between versions. From 26.4 on vanilla takes only its own
 * argument types, also for numbers and texts; their values are read with Brigadier's getters
 * ({@code StringArgumentType.getString}) on every node.
 */
public final class PlatformCommands {
    private PlatformCommands() {
    }

    /** One word of letters, digits and {@code _-.+}. */
    public static ArgumentType<String> word() {
        //? if >=26.4 {
        /*return StringArgument.word();
        *///?} else {
        return StringArgumentType.word();
        //?}
    }

    /** The rest of the command line. */
    public static ArgumentType<String> text() {
        //? if >=26.4 {
        /*return StringArgument.greedyString();
        *///?} else {
        return StringArgumentType.greedyString();
        //?}
    }

    /** A whole number between {@code min} and {@code max}. */
    public static ArgumentType<Integer> integer(int min, int max) {
        //? if >=26.4 {
        /*return IntegerArgument.integer(min, max);
        *///?} else {
        return IntegerArgumentType.integer(min, max);
        //?}
    }

    /** A whole number of at least {@code min}, {@code long}. */
    public static ArgumentType<Long> longNumber(long min) {
        //? if >=26.4 {
        /*return LongArgument.longArg(min);
        *///?} else {
        return LongArgumentType.longArg(min);
        //?}
    }

    /** A number of at least {@code min}. */
    public static ArgumentType<Double> number(double min) {
        //? if >=26.4 {
        /*return DoubleArgument.doubleArg(min);
        *///?} else {
        return DoubleArgumentType.doubleArg(min);
        //?}
    }

    /** Suggests these texts for an argument, asked for when they are needed. */
    public static SuggestionProvider<CommandSourceStack> suggest(Supplier<List<String>> texts) {
        //? if >=26.4 {
        /*return SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(texts.get(), builder));
        *///?} else {
        return (context, builder) -> SharedSuggestionProvider.suggest(texts.get(), builder);
        //?}
    }

    /** An item id argument ({@code minecraft:apple}); read it with {@link #item}. */
    public static ArgumentType<?> itemArgument(CommandBuildContext context) {
        //? if >=26.4 {
        /*return ItemArgument.item();
        *///?} else {
        return ItemArgument.item(context);
        //?}
    }

    /** The item of an argument made by {@link #itemArgument}. */
    public static Item item(CommandContext<CommandSourceStack> context, String name) {
        //? if >=26.1 {
        /*return ItemArgument.getItem(context, name).item().value();
        *///?} else {
        return ItemArgument.getItem(context, name).getItem();
        //?}
    }

    /** Permission of operators at level 2 (game masters), as vanilla's {@code /give}. */
    public static Predicate<CommandSourceStack> gameMasters() {
        //? if >=26.4 {
        /*return Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS);
        *///?} else if >=26.1 {
        /*return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);
        *///?} else {
        return source -> source.hasPermission(2);
        //?}
    }
}
