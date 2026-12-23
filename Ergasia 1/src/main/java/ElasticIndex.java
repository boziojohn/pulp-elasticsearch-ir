import co.elastic.clients.elasticsearch.ElasticsearchClient;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class ElasticIndex {

    public static void createIndex(ElasticsearchClient client) throws IOException{

        if (client.indices().exists(e -> e.index("publications")).value()){
            System.out.println("Index already exists");
        } else {
            // Create index
            client.indices().create(e -> e.index("publications").mappings(m -> m
            .properties("type", p -> p.keyword(k -> k))
            .properties("author", p -> p.text(t -> t))
            .properties("editor", p -> p.text(t -> t))
            .properties("title", p -> p.text(t -> t))
            .properties("booktitle", p -> p.text(t -> t))
            .properties("journal", p -> p.text(t -> t))
            .properties("year", p -> p.integer(i -> i))
            .properties("url", p -> p.keyword(k -> k))
            .properties("doi", p -> p.keyword(k -> k))
            .properties("biburl", p -> p.keyword(k -> k))
            .properties("bibsource", p -> p.keyword(k -> k))
            ));


            System.out.println("Index created");

        }

    }

    public static void indexPublication(ElasticsearchClient client, PULP publication) throws IOException {

        /*** Insert publications ***/

        Preprocessing.cleanPublication(publication);
        Map<String , Object> document = new HashMap<>();
        document.put("type" , publication.get_type());
        document.put("author" , publication.get_author());
        document.put("editor" , publication.get_editor());
        document.put("title" , publication.get_title());
        document.put("booktitle" , publication.get_booktitle());
        document.put("journal" , publication.get_journal());
        document.put("year" , publication.get_year());
        document.put("url" , publication.get_url());
        document.put("doi" , publication.get_doi());
        document.put("biburl" , publication.get_biburl());
        document.put("bibsource" , publication.get_bibsource());

        String id = publication.get_doi();

        if (id == null || id.isBlank()){
            id = publication.get_biburl();
        }

        if (id == null || id.isBlank()){
            client.index(e -> e.index("publications").document(document));
        } else {
            String final_id = id;
            client.index(e -> e.index("publications").id(final_id).document(document));
        }

     
    }
        
    /*** Delete publications ***/

    public static void deletePublication(ElasticsearchClient client , String id) throws IOException{

        String clean_id = Preprocessing.cleanID(id);
        if (clean_id.isBlank()) {
            System.out.println("Invalid publication ID");
            return;
        }
        if (client.exists(e -> e.index("publications").id(clean_id)).value()){
            client.delete(e -> e.index("publications").id(clean_id));
            System.out.println("Publication deleted");
        } else {
            System.out.println("Publication not found");
        }


    }

    public static void deletePublications(ElasticsearchClient client ,  List<String> ids) throws IOException {

        for (String id : ids) {
            deletePublication(client, id);
        }
           

    }   



    /*** Update publications ***/


    public static void updatePublication(ElasticsearchClient client, String id, PULP publication) throws IOException {

        String clean_id = Preprocessing.cleanID(id);
        if (clean_id.isBlank()) {
            System.out.println("Invalid publication ID");
            return;
        }
        Preprocessing.cleanPublication(publication);
        Map<String , Object> document = new HashMap<>();
        document.put("type" , publication.get_type());
        document.put("author" , publication.get_author());
        document.put("editor" , publication.get_editor());
        document.put("title" , publication.get_title());
        document.put("booktitle" , publication.get_booktitle());
        document.put("journal" , publication.get_journal());
        document.put("year" , publication.get_year());
        document.put("url" , publication.get_url());
        document.put("doi" , publication.get_doi());
        document.put("biburl" , publication.get_biburl());
        document.put("bibsource" , publication.get_bibsource());

        if (client.exists(e -> e.index("publications").id(clean_id)).value()) {
            client.update(e -> e.index("publications").id(clean_id).doc(document), Map.class);
            System.out.println("Publication updated");
        } else {
            System.out.println("Publication not found");
        }


    }



    
    
}

