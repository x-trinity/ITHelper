package ru.vit4liy.base.util;

import ru.vit4liy.it72h.lib.logger.log.Logger;
import ru.vit4liy.it72h.lib.logger.output.Output;
import ru.vit4liy.it72h.lib.logger.output.OutputPreset;

public class Log {
    private static Logger LOGGER;
    private static boolean DEBUG_MOD = false;

    public static void init(Logger logger, boolean debugMod) {
        LOGGER = logger;
        DEBUG_MOD = debugMod;
    }

    public static Logger getLogger() {
        return LOGGER;
    }

    public static void out(String text){
        if(LOGGER != null && DEBUG_MOD) LOGGER.out(Output.of(OutputPreset.DEFAULT, text));
        else if (DEBUG_MOD) System.out.println("[OUT] " + text);
    }

    public static void err(String text){
        if(LOGGER != null && DEBUG_MOD) LOGGER.out(Output.of(OutputPreset.ERROR, text));
        else if (DEBUG_MOD) System.err.println("[ERR] " + text);
    }

    public static void wrn(String text){
        if(LOGGER != null && DEBUG_MOD) LOGGER.out(Output.of(OutputPreset.WARN, text));
        else if (DEBUG_MOD) System.err.println("[WRN] " + text);
    }
}