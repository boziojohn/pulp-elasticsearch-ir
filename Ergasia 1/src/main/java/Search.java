import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import java.io.IOException;
import  java.util.List;
import java.util.Map;
import co.elastic.clients.elasticsearch.core.search.Hit;

public class Search {
    public static void importPublications(String filename) throws IOException {

        File publicationFile = new File(filename);
        ElasticsearchClient client = ElasticConnection.connect();
        ElasticIndex.createIndex(client);

        String type = "";
        String author_name = "";
        String editor_name = "";
        String title_name = "";
        String booktitle_name = "";
        String journal_name = "";
        int year = 0;
        String url_name = "";
        String doi_name = "";
        String biburl_name = "";
        String bibsource_name = "";


    try (Scanner scanner = new Scanner(publicationFile)){

        int author_brackets = 0;
        StringBuilder author = new StringBuilder();
        boolean reading_author = false;

        int editor_brackets = 0;
        StringBuilder editor = new StringBuilder();
        boolean reading_editor = false;


        int title_brackets = 0;
        StringBuilder title = new StringBuilder();
        boolean reading_title = false;

        int booktitle_brackets = 0;
        StringBuilder booktitle = new StringBuilder();
        boolean reading_booktitle = false;

        int journal_brackets = 0;
        StringBuilder journal = new StringBuilder();
        boolean reading_journal = false;

        int url_brackets = 0;
        StringBuilder url = new StringBuilder();
        boolean reading_url = false;

        int doi_brackets = 0;
        StringBuilder doi = new StringBuilder();
        boolean reading_doi = false;

        int biburl_brackets = 0;
        StringBuilder biburl = new StringBuilder();
        boolean reading_biburl = false;

        int bibsource_brackets = 0;
        StringBuilder bibsource = new StringBuilder();
        boolean reading_bibsource = false;




        while (scanner.hasNextLine()){
                String data = scanner.nextLine().trim();
                if (data.startsWith("@")){
                    int pos = data.indexOf("{");

                    if (pos != -1){
                    type = data.substring(1 , pos);
                    System.out.println("Type :" + type);
                    }
                }

                if (data.startsWith("author")){
                    reading_author = true;
                    author_brackets = 0;
                    author.setLength(0);
                }
                
                if (reading_author){
                    author.append(data).append(" ");
                    for (int i = 0; i < data.length(); i++){
                        if (data.charAt(i) == '{'){
                            author_brackets++;
                        } else if (data.charAt(i) == '}'){
                            author_brackets--;
                        }
                    }
                }

                if (reading_author && author_brackets == 0){
                    reading_author = false;
                    String full_author = author.toString().trim();
                    int start =  full_author.indexOf("{");
                    int end =  full_author.lastIndexOf("}"); // If there are nested {} 
                    if (start != -1 && end > start){
                        author_name = full_author.substring(start + 1 , end);
                        System.out.println("Author: "  +  author_name);
                    }
                }
                
            
                if (data.startsWith("editor")){
                    reading_editor = true;
                    editor_brackets = 0;
                    editor.setLength(0);
                }
                
                if (reading_editor){
                    editor.append(data).append(" ");
                    for (int i = 0; i < data.length(); i++){
                        if (data.charAt(i) == '{'){
                            editor_brackets++;
                        } else if (data.charAt(i) == '}'){
                            editor_brackets--;
                        }
                    }
                }

                if (reading_editor && editor_brackets == 0){
                    reading_editor = false;
                    String full_editor = editor.toString().trim();
                    int start =  full_editor.indexOf("{");
                    int end =  full_editor.lastIndexOf("}"); // If there are nested {} 
                    if (start != -1 && end > start){
                        editor_name = full_editor.substring(start + 1 , end);
                        System.out.println("Editor: "  +  editor_name);
                    }
                }

                if (data.startsWith("title")){
                    reading_title = true;
                    title_brackets = 0;
                    title.setLength(0);
                }

                if (reading_title){
                    title.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            title_brackets++;
                        } else if (data.charAt(i) == '}'){
                            title_brackets--;
                        }
                    }
                }

                if (reading_title && title_brackets == 0){
                    reading_title = false;
                    String full_title = title.toString().trim();
                    int start =  full_title.indexOf("{");
                    int end =  full_title.lastIndexOf("}"); 
                    if (start != -1 && end > start){
                        title_name = full_title.substring(start + 1 , end);
                        System.out.println("Title: "  +  title_name);
                    }
                }

                if (data.startsWith("booktitle")){
                    reading_booktitle = true;
                    booktitle_brackets = 0;
                    booktitle.setLength(0);
                }

                if (reading_booktitle){
                    booktitle.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            booktitle_brackets++;
                        } else if (data.charAt(i) == '}'){
                            booktitle_brackets--;
                        }
                    }
                }

                if (reading_booktitle && booktitle_brackets == 0){
                    reading_booktitle = false;
                    String full_booktitle = booktitle.toString().trim();
                    int start =  full_booktitle.indexOf("{");
                    int end =  full_booktitle.lastIndexOf("}"); 
                    if (start != -1 && end > start){
                        booktitle_name = full_booktitle.substring(start + 1 , end);
                        System.out.println("Booktitle: "  +  booktitle_name);
                    }
                }

                if (data.startsWith("journal")){
                    reading_journal = true;
                    journal_brackets = 0;
                    journal.setLength(0);
                }
                
                if (reading_journal){
                    journal.append(data).append(" ");
                    for (int i = 0; i < data.length(); i++){
                        if (data.charAt(i) == '{'){
                            journal_brackets++;
                        } else if (data.charAt(i) == '}'){
                            journal_brackets--;
                        }
                    }
                }

                if (reading_journal && journal_brackets == 0){
                    reading_journal = false;
                    String full_journal = journal.toString().trim();
                    int start =  full_journal.indexOf("{");
                    int end =  full_journal.lastIndexOf("}");  
                    if (start != -1 && end > start){
                        journal_name = full_journal.substring(start + 1 , end);
                        System.out.println("Journal: "  +  journal_name);
                    }
                }

                if (data.startsWith("year")){
                    int start = data.indexOf("{");
                    int end = data.indexOf("}");
                    if (start != -1 && end > start) {
                        String year_text = data.substring(start + 1, end);
                        year = Integer.parseInt(year_text);
                        System.out.println("Year: " + year);
                    }
                }

                if (data.startsWith("url")){
                    reading_url = true;
                    url_brackets = 0;
                    url.setLength(0);
                }

                if (reading_url){
                    url.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            url_brackets++;
                        } else if (data.charAt(i) == '}'){
                            url_brackets--;
                        }
                    }
                }

                if (reading_url && url_brackets == 0){
                    reading_url = false;
                    String full_url = url.toString().trim();
                    int start =  full_url.indexOf("{");
                    int end =  full_url.lastIndexOf("}");  
                    if (start != -1 && end > start){
                        url_name = full_url.substring(start + 1 , end);
                        System.out.println("Url: "  +  url_name);
                    }
                }

                if (data.startsWith("doi")){
                    reading_doi = true;
                    doi_brackets = 0;
                    doi.setLength(0);
                }

                if (reading_doi){
                    doi.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            doi_brackets++;
                        } else if (data.charAt(i) == '}'){
                            doi_brackets--;
                        }
                    }
                }

                if (reading_doi && doi_brackets == 0){
                    reading_doi = false;
                    String full_doi = doi.toString().trim();
                    int start =  full_doi.indexOf("{");
                    int end =  full_doi.lastIndexOf("}"); 
                    if (start != -1 && end > start){
                        doi_name = full_doi.substring(start + 1 , end);
                        System.out.println("Doi: "  +  doi_name);
                    }
                }

                if (data.startsWith("biburl")){
                    reading_biburl = true;
                    biburl_brackets = 0;
                    biburl.setLength(0);
                }

                if (reading_biburl){
                    biburl.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            biburl_brackets++;
                        } else if (data.charAt(i) == '}'){
                            biburl_brackets--;
                        }
                    }
                }

                if (reading_biburl && biburl_brackets == 0){
                    reading_biburl = false;
                    String full_biburl = biburl.toString().trim();
                    int start =  full_biburl.indexOf("{");
                    int end =  full_biburl.lastIndexOf("}"); 
                    if (start != -1 && end > start){
                        biburl_name = full_biburl.substring(start + 1 , end);
                        System.out.println("Biburl: "  +  biburl_name);
                    }
                }

                if (data.startsWith("bibsource")){
                    reading_bibsource = true;
                    bibsource_brackets = 0;
                    bibsource.setLength(0);
                }

                if (reading_bibsource){
                    bibsource.append(data).append(" ");
                    for ( int i = 0; i < data.length(); i ++){
                        if (data.charAt(i) == '{'){
                            bibsource_brackets++;
                        } else if (data.charAt(i) == '}'){
                            bibsource_brackets--;
                        }
                    }
                }

                if (reading_bibsource && bibsource_brackets == 0){
                    reading_bibsource = false;
                    String full_bibsource = bibsource.toString().trim();
                    int start =  full_bibsource.indexOf("{");
                    int end =  full_bibsource.lastIndexOf("}"); 
                    if (start != -1 && end > start){
                        bibsource_name = full_bibsource.substring(start + 1 , end);
                        System.out.println("Bibsource: "  +  bibsource_name);
                    }
                }

                if (data.equals("}")){

                    
                    PULP publication = new PULP(type , author_name , editor_name , title_name , booktitle_name , journal_name , year , url_name , doi_name , biburl_name , bibsource_name);
                    ElasticIndex.indexPublication(client, publication);
                    type = "";
                    author_name = "";
                    editor_name = "";
                    title_name = "";
                    booktitle_name = "";
                    journal_name = "";
                    year = 0;
                    url_name = "";
                    doi_name = "";
                    biburl_name = "";
                    bibsource_name = "";

                }

        }
                
                
    }   catch (FileNotFoundException e){
            System.out.println("An error occurred");
        } finally {
            client._transport().close();
        }
        

    }

    public static void main(String[] args) throws IOException {
    
        ElasticsearchClient client = ElasticConnection.connect();

        try {
            List<Hit<Map>> results = ElasticSearch.searchField(client, "title", "Machine Learning", 5);

            for (Hit<Map> hit : results) {
                System.out.println("ID: " + hit.id());
                System.out.println("Title: " + hit.source().get("title"));
                System.out.println("Highlight: " + hit.highlight());
                System.out.println("Score: " + hit.score());
                System.out.println("----------------------------------");
        }
        } finally {
            client._transport().close();
        }
        
    }
    

}
