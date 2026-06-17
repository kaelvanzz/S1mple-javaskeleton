package com.bedrockskeleton.purpur;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BrskTabCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("accuracy");
            completions.add("mob");
            completions.add("gravity");
            completions.add("predict");
            completions.add("reload");
            completions.add("debug");
        } else if (args.length == 2) {
            switch (args[0].toLowerCase()) {
                case "accuracy" -> {
                    completions.add("0");
                    completions.add("0.5");
                    completions.add("1");
                    completions.add("1.5");
                    completions.add("2");
                }
                case "mob" -> {
                    completions.add("skeleton");
                    completions.add("stray");
                    completions.add("pillager");
                    completions.add("illusioner");
                    completions.add("bogged");
                }
                case "gravity", "predict" -> {
                    completions.add("on");
                    completions.add("off");
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("mob")) {
            completions.add("0");
            completions.add("0.5");
            completions.add("1");
            completions.add("1.5");
            completions.add("2");
        }

        return completions.stream()
            .filter(s -> s.toLowerCase().startsWith(args[args.length - 1].toLowerCase()))
            .toList();
    }
}
