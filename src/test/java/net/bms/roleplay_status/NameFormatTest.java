package net.bms.roleplay_status;

import net.bms.roleplay_status.identity.NameFormat;
import static net.bms.roleplay_status.identity.NameAccess.*;
import net.bms.roleplay_status.identity.Gradient;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NameFormatTest {
    @Test void limitsEachFieldAndRestoresSavedCodes() {
        var f = NameFormat.INSTANCE;
        for (String saved : new String[]{"&6Bob", "&#FF8800Bob", "<#FF8800>Bob", "&x&F&F&8&8&0&0Bob"}) {
            assertEquals("", f.filter(saved, 0, COLOR));
            assertEquals("Bob", f.filter(saved, NAME, COLOR));
            assertEquals("Bob", f.filter(saved, NAME | COLOR, PREFIX));
            assertEquals("Bob", f.filter(saved, NAME | PREFIX, SUFFIX));
            assertEquals(saved, f.filter(saved, NAME | PREFIX, PREFIX));
            assertEquals(saved, f.filter(saved, NAME | SUFFIX, SUFFIX));
            assertEquals(saved, f.filter(saved, NAME | COLOR, COLOR));
        }
    }

    @Test void mixedColorSyntaxStillRequiresGradientAndFieldPermission() {
        var f = NameFormat.INSTANCE;
        String saved = "&6B&r<#ff8800>o&#ABCDEFb";
        assertEquals("Bob", f.filter(saved, NAME | COLOR, COLOR));
        assertEquals("Bob", f.filter(saved, NAME | GRADIENT, COLOR));
        assertEquals(saved, f.filter(saved, NAME | GRADIENT | COLOR, COLOR));
        assertEquals("Bob", f.filter(saved, NAME | PREFIX, PREFIX));
        assertEquals(saved, f.filter(saved, NAME | GRADIENT | PREFIX, PREFIX));
    }

    @Test void stylesAreIndependentAndResetWithoutChangingVisibleName() {
        var f = NameFormat.INSTANCE;
        String saved = "&l&o&n&m&6B&rob";
        assertEquals("Bob", f.filter(saved, NAME, COLOR));
        assertEquals("&6B&rob", f.filter(saved, NAME | COLOR, COLOR));
        assertEquals("&l&o&n&mB&rob", f.filter(saved, NAME | FORMAT, COLOR));
        var runs = f.parse(saved).getSiblings();
        var style = runs.get(0).getStyle();
        assertTrue(style.isBold() && style.isItalic() && style.isUnderlined() && style.isStrikethrough());
        assertFalse(runs.get(1).getStyle().isBold());
        assertNull(runs.get(1).getStyle().getColor());
    }

    @Test void interpolatesColorStopsAndRejectsBadInput() {
        assertEquals("&#ff0000A&#00ff00B&#0000ffC", Gradient.INSTANCE.apply("ABC", "#ff0000,00ff00, #0000ff"));
        assertEquals("&#000000A&#808080B&#ffffffC", Gradient.INSTANCE.apply("ABC", "000000,ffffff"));
        assertNull(Gradient.INSTANCE.apply("ABC", "#ff0000,nothex"));
        assertNull(Gradient.INSTANCE.apply("ABC", "#ff0000"));
    }

    @Test void readsBirdflopAndMultipleGradients() {
        var name = NameFormat.INSTANCE.parse("&#DC143CV&#DC1440a&#DC1444e&#DC1447l&#DC144Bi&#DC144Ft&#DC1453h &#DC145AG&#DC145Er&#DC1462e&#DC1466y&#DC146Av&#DC146De&#DC1471i&#DC1475l");
        assertEquals("Vaelith Greyveil", name.getString());
        assertEquals(0xDC143C, name.getSiblings().getFirst().getStyle().getColor().getValue());
        assertEquals(0xDC1475, name.getSiblings().getLast().getStyle().getColor().getValue());
        assertEquals("Red Blue", NameFormat.INSTANCE.parse("&#ff0000Red <#0000ff>Blue").getString());
        assertEquals("A".repeat(32), NameFormat.INSTANCE.parse("&#123456A".repeat(32)).getString());
    }

    @Test void rejectsInvalidOrInvisibleNames() {
        for (String s : new String[]{"", "&#FFFF", "&#ff0000", "A".repeat(33), "&kBob", "A  B", "<click:run>Bob"})
            assertNull(NameFormat.INSTANCE.parse(s));
    }
}
