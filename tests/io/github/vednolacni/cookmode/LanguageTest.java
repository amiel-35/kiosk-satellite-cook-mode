// SPDX-License-Identifier: Apache-2.0
package io.github.vednolacni.cookmode;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * What each language says for plurals, unit names and the search keypad. The English and Slovenian expectations were
 * written down before the languages were told apart, so they show that nothing changed for them.
 */
public final class LanguageTest {
    public static void main(String[] args) throws Exception {
        servings();
        units();
        keypad();
        System.out.println("LanguageTest passed");
    }

    static void servings() {
        // English: one only for exactly 1, so ½ is "servings". Slovenian: four forms and a fifth after a fraction.
        String[] amounts = {"0", "½", "1", "1½", "2", "3", "4", "5", "11", "21", "101", "102", "103", "111"};
        double[] counts = {0, 0.5, 1, 1.5, 2, 3, 4, 5, 11, 21, 101, 102, 103, 111};
        String[] english = {"0 servings", "½ servings", "1 serving", "1½ servings", "2 servings", "3 servings", "4 servings", "5 servings", "11 servings", "21 servings", "101 servings", "102 servings", "103 servings", "111 servings"};
        String[] slovenian = {"0 porcij", "½ porcije", "1 porcija", "1½ porcije", "2 porciji", "3 porcije", "4 porcije", "5 porcij", "11 porcij", "21 porcij", "101 porcija", "102 porciji", "103 porcije", "111 porcij"};
        for (int i = 0; i < counts.length; i++) {
            assert english[i].equals(Strings.ENGLISH.servings(counts[i], "")) : amounts[i] + " " + Strings.ENGLISH.servings(counts[i], "");
            assert slovenian[i].equals(Strings.SLOVENIAN.servings(counts[i], "")) : amounts[i] + " " + Strings.SLOVENIAN.servings(counts[i], "");
            assert english[i].equals(Strings.ENGLISH.servingsFor(counts[i], ""));
        }
        assert "1 porcijo".equals(Strings.SLOVENIAN.servingsFor(1, "")) && "101 porcijo".equals(Strings.SLOVENIAN.servingsFor(101, "")) && "2 porciji".equals(Strings.SLOVENIAN.servingsFor(2, ""));
        // A recipe's own word replaces ours, and the decimal comma stays Slovenian's.
        assert "4 kosi".equals(Strings.SLOVENIAN.servings(4, "kosi")) && "4 pieces".equals(Strings.ENGLISH.servings(4, "pieces"));
        assert "12,5 porcije".equals(Strings.SLOVENIAN.servings(12.5, "")) && "12.5 servings".equals(Strings.ENGLISH.servings(12.5, ""));
    }

    @SuppressWarnings("unchecked")
    static void units() throws Exception {
        assert "žlici".equals(Units.name("tablespoon", 2, "2", Language.SLOVENIAN)) && "tbsp".equals(Units.name("tablespoon", 2, "2", Language.ENGLISH));
        assert "cups".equals(Units.name("cup", 1.5, "1½", Language.ENGLISH)) && "cup".equals(Units.name("cup", 0.5, "½", Language.ENGLISH)) && "cup".equals(Units.name("cup", 1, "1", Language.ENGLISH));
        assert "skodelice".equals(Units.name("cup", 1.5, "1½", Language.SLOVENIAN)) && "skodelic".equals(Units.name("cup", 5, "5", Language.SLOVENIAN)) && "skodelica".equals(Units.name("cup", 101, "101", Language.SLOVENIAN));
        assert "po okusu".equals(Units.words("to_taste", Language.SLOVENIAN)) && "to taste".equals(Units.words("to_taste", Language.ENGLISH)) && "".equals(Units.words("cup", Language.SLOVENIAN));
        // Every unit, in every plural class of both languages, in one digest, so a changed word anywhere shows.
        Field table = Units.class.getDeclaredField("MEASURES");
        table.setAccessible(true);
        List<String> ids = new ArrayList<>();
        for (String[] row : (String[][]) table.get(null)) ids.add(row[0]);
        Collections.sort(ids);
        assert ids.size() == 64 : ids.size();
        double[] counts = {0.25, 0.5, 1, 1.5, 2, 3, 4, 5, 11, 12, 21, 22, 101, 102, 103, 111, 2.5, 12.5};
        StringBuilder all = new StringBuilder();
        for (String id : ids) {
            for (double count : counts) {
                for (Language language : new Language[] {Language.ENGLISH, Language.SLOVENIAN}) all.append(Units.name(id, count, Amounts.format(count), language)).append('|');
            }
        }
        for (String id : new String[] {"to_taste", "to_serve", "for_garnish", "optional"}) all.append(Units.words(id, Language.ENGLISH)).append('|').append(Units.words(id, Language.SLOVENIAN)).append('|');
        assert "f73001651f422f35c5dbbcdef884f65ce3f5bb81a180d80f645faf3f959abf41".equals(sha256(all.toString())) : sha256(all.toString());
    }

    static void keypad() {
        assert "QWERTZUIOPŠ|ASDFGHJKLČŽ|YXCVBNM".equals(rows(Language.SLOVENIAN)) : rows(Language.SLOVENIAN);
        assert "QWERTYUIOPŠ|ASDFGHJKLČŽ|ZXCVBNM".equals(rows(Language.ENGLISH)) : rows(Language.ENGLISH);
    }

    private static String rows(Language language) {
        StringBuilder rows = new StringBuilder();
        for (String[] row : language.keyboard()) {
            if (rows.length() > 0) rows.append('|');
            for (String letter : row) rows.append(letter);
        }
        return rows.toString();
    }

    static String sha256(String text) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8))) hex.append(String.format("%02x", b));
        return hex.toString();
    }
}
