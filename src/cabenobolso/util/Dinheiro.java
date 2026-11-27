package cabenobolso.util;

import cabenobolso.model.ValidacaoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utilitário para valores monetários. Internamente todos os valores são
 * armazenados em CENTAVOS (long), evitando erros de arredondamento de double.
 */
public final class Dinheiro {

    private Dinheiro() {
    }

    /** Converte texto como "33,34", "R$ 90", "1.250,50" em centavos. */
    public static long paraCentavos(String texto) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("Informe um valor.");
        }
        String limpo = texto.trim().replace("R$", "").replace(" ", "");
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            BigDecimal valor = new BigDecimal(limpo);
            if (valor.scale() > 2) {
                throw new ValidacaoException("Use no máximo 2 casas decimais: " + texto);
            }
            return valor.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new ValidacaoException("Valor inválido: " + texto);
        }
    }

    /** Formata centavos como "R$ 33,34". */
    public static String formatar(long centavos) {
        return "R$ " + formatarSemSimbolo(centavos);
    }

    /** Formata centavos como "33,34". */
    public static String formatarSemSimbolo(long centavos) {
        String sinal = centavos < 0 ? "-" : "";
        long abs = Math.abs(centavos);
        return String.format("%s%d,%02d", sinal, abs / 100, abs % 100);
    }
}
