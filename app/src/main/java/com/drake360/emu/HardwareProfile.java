package com.drake360.emu;

import android.os.Build;

import java.util.regex.Pattern;

/**
 * Detecta o SoC e a GPU e escolhe o perfil de otimização.
 * Os prefixos de SoC abaixo devem ser validados em aparelhos reais.
 */
public final class HardwareProfile {

    public enum Tier { UNSUPPORTED, BASE, ULTRA }

    // Linha Snapdragon 800 em diante (ex.: 801, 805, 810, 820, 835, 845, 855, 865, 888)
    private static final String[] SUPPORTED_SOC_PREFIXES = {
        "MSM8974", "MSM8994", "MSM8996", "MSM8998", "SDM845",
        "SM8150", "SM8250", "SM8350"
    };

    // Snapdragon 865/866 e acima: perfil de otimização máxima
    private static final String[] ULTRA_SOC_PREFIXES = {
        "SM8250", "SM8350"
    };

    // Adreno 600 para frente (ex.: "Adreno (TM) 640")
    private static final Pattern ADRENO_600_PLUS =
        Pattern.compile("Adreno \\(TM\\) ([6-9]\\d\\d)");

    private HardwareProfile() {}

    public static String socName() {
        String soc = Build.SOC_MODEL; // disponível a partir do Android 12
        if (soc == null || soc.isEmpty() || "unknown".equalsIgnoreCase(soc)) {
            soc = Build.HARDWARE;
        }
        return soc == null ? "" : soc.toUpperCase();
    }

    public static boolean isSupportedSoc(String soc) {
        for (String p : SUPPORTED_SOC_PREFIXES) {
            if (soc.startsWith(p)) return true;
        }
        return false;
    }

    public static boolean isUltraSoc(String soc) {
        for (String p : ULTRA_SOC_PREFIXES) {
            if (soc.startsWith(p)) return true;
        }
        return false;
    }

    public static boolean isAdrenoSupported(String glRenderer) {
        return glRenderer != null && ADRENO_600_PLUS.matcher(glRenderer).find();
    }

    /** Perfil só pelo SoC, usado na tela inicial antes de existir contexto GL. */
    public static Tier socTier() {
        String soc = socName();
        if (!isSupportedSoc(soc)) return Tier.UNSUPPORTED;
        return isUltraSoc(soc) ? Tier.ULTRA : Tier.BASE;
    }

    public static Tier detect(String glRenderer) {
        String soc = socName();
        if (!isSupportedSoc(soc) || !isAdrenoSupported(glRenderer)) {
            return Tier.UNSUPPORTED;
        }
        return isUltraSoc(soc) ? Tier.ULTRA : Tier.BASE;
    }
}
