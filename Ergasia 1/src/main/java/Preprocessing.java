import java.util.Locale;

public class Preprocessing {
    
    public static String cleanText(String text){
        if (text == null){
            return  "";
        } else {
            text = text.replace("{" , "");
            text = text.replace("}" , "");
            text = text.trim();
            text = text.replaceAll("\\s+" , " ");
            return text;
        }

    }

    public static String cleanDOI(String text){
        if (text == null){
            return "";
        } else {
            text = text.replace("{" , "");
            text = text.replace("}" , "");
            text = text.replace("\\_", "_");
            text = text.toLowerCase(Locale.ROOT);
            text = text.trim();
            return text;
        }
    }

    public static String cleanType(String text) {
        if (text == null){
            return "";
        } else {
            text = text.toLowerCase(Locale.ROOT);
            text = text.trim();
            return text;
        }
    }

    public static String cleanURL(String text){
        if (text == null){
            return "";
        } else {
            text = text.replace("\\_", "_");
            text = text.trim();
            return text;
        }
    }

    public static void main(String[] args) {

        System.out.println(cleanText("  George{-}Othon    Glentis  "));

        System.out.println(cleanDOI("  10.1007/ABC\\_12  "));

        System.out.println(cleanType("  ARTICLE  "));

        System.out.println(cleanURL("  https://dblp.org/AngelopoulosGG22  "));

        PULP test = new PULP(
            "ARTICLE",
            "George{-}Othon Glentis",
            "",
            "Machine    Learning",
            "{ICETE} 2015",
            "",
            2015,
            "https://doi.org/10.1007/ABC\\_12",
            "10.1007/ABC\\_12",
            "",
            ""
        );

        cleanPublication(test);

        System.out.println(test.get_type());
        System.out.println(test.get_author());
        System.out.println(test.get_title());
        System.out.println(test.get_booktitle());
        System.out.println(test.get_url());
        System.out.println(test.get_doi());

    }

    public static String cleanID(String id){
        if (id == null){
            return "";
        } else if (id.trim().startsWith("10.")) {
            return cleanDOI(id);
        } else{
            return  id;
        }
    }

    public static PULP cleanPublication(PULP publication) {
        publication.set_type(cleanType(publication.get_type()));
        publication.set_author(cleanText(publication.get_author()));
        publication.set_editor(cleanText(publication.get_editor()));
        publication.set_title(cleanText(publication.get_title()));
        publication.set_booktitle(cleanText(publication.get_booktitle()));
        publication.set_journal(cleanText(publication.get_journal()));
        publication.set_url(cleanURL(publication.get_url()));
        publication.set_doi(cleanDOI(publication.get_doi()));
        publication.set_biburl(cleanURL(publication.get_biburl()));
        publication.set_bibsource(cleanURL(publication.get_bibsource()));
        return  publication;

    }

}
