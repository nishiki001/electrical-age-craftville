package mods.eln.integration;

import com.google.gson.Gson;
import mods.eln.Eln;

import javax.annotation.Nullable;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** What guide.json says about the parts. The recipe viewer shows it, and GUIDE.md is made of it. */
public final class Guide {

    public static final class Page {
        public String title, text;
        /** A pattern for the names of the parts this is about. */
        private String parts;
    }

    private static final Page[] PAGES = new Gson().fromJson(
        new InputStreamReader(Guide.class.getResourceAsStream("/assets/" + Eln.MODID + "/guide.json"), StandardCharsets.UTF_8), Page[].class);

    private Guide() {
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
