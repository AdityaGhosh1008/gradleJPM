package com.supernova.orchestrator;

import org.apache.commons.cli.*;
import com.supernova.orchestrator.commands.*;

public class Main {
    public static void main(String[] args) {
        Options options = new Options();

        Option initOption = new Option("i", "init", false, "Initialize a new project");
        Option installOption = new Option("install", true, "Install a package");
        Option uninstallOption = new Option("uninstall", true, "Uninstall a package");
        Option updateOption = new Option("update", false, "Update dependencies");
        Option listOption = new Option("list", false, "List installed packages");
        Option searchOption = new Option("search", true, "Search for packages");
        Option runOption = new Option("run", true, "Run a script");

        options.addOption(initOption);
        options.addOption(installOption);
        options.addOption(uninstallOption);
        options.addOption(updateOption);
        options.addOption(listOption);
        options.addOption(searchOption);
        options.addOption(runOption);

        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();

        try {
            CommandLine cmd = parser.parse(options, args);

            if (cmd.hasOption("init")) {
                InitCommand.execute();
            } else if (cmd.hasOption("install")) {
                String packageName = cmd.getOptionValue("install");
                InstallCommand.execute(packageName);
            } else if (cmd.hasOption("uninstall")) {
                String packageName = cmd.getOptionValue("uninstall");
                UninstallCommand.execute(packageName);
            } else if (cmd.hasOption("update")) {
                UpdateCommand.execute();
            } else if (cmd.hasOption("list")) {
                ListCommand.execute();
            } else if (cmd.hasOption("search")) {
                String query = cmd.getOptionValue("search");
                SearchCommand.execute(query);
            } else if (cmd.hasOption("run")) {
                String script = cmd.getOptionValue("run");
                RunCommand.execute(script);
            } else {
                formatter.printHelp("java-package-orchestrator", options);
            }
        } catch (ParseException e) {
            System.err.println("Error parsing command line: " + e.getMessage());
            formatter.printHelp("java-package-orchestrator", options);
        }
    }
}
