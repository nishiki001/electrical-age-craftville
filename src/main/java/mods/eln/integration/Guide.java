package mods.eln.integration;

import com.google.gson.Gson;
import mods.eln.Eln;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** What guide.json says about the parts. The recipe viewer shows it, and GUIDE.md is made of it. */
public final class Guide {

    public static final class Page {
        public String title, text;
        /** The part on the picture of the page in the book, with its number. */
        public String icon;
        /** A pattern for the names of the parts this is about. */
        private String parts;
    }

    private static final Page[] PAGES = new Gson().fromJson(
        new InputStreamReader(Guide.class.getResourceAsStream("/assets/" + Eln.MODID + "/guide.json"), StandardCharsets.UTF_8), Page[].class);

    private Guide() {
    }

    public static List<Page> pages() {
        return Collections.unmodifiableList(Arrays.asList(PAGES));
    }

    /** The first page that is about this part. */
    @Nullable
    public static Page about(String part) {
        for (Page page : PAGES) {
            if (part.matches(page.parts)) {
                return page;
            }
        }
        return null;
    }
}
