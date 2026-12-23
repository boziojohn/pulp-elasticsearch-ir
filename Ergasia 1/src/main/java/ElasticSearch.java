import java.io.IOException;
import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;

public class ElasticSearch {
    

    public static List<Hit<Map>> searchField(ElasticsearchClient client , String field , String text , int k) throws IOException{

        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }

        SearchResponse<Map> response = client.search(s -> s.index("publications").size(k).query(q -> q.match(m -> m.field(field).query(text))).highlight(h -> h.fields(field, f -> f)), Map.class);
        return response.hits().hits();        
        
    }


    public static List<Hit<Map>> multipleFieldSearch(ElasticsearchClient client , List<String> fields , String text , int k) throws IOException {
         
        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }

        SearchResponse<Map> response = client.search(s -> s.index("publications").size(k).query(q -> q.multiMatch(m -> m.fields(fields).query(text))).highlight(h -> {for (String field : fields) {h.fields(field, f -> f);}return h;}), Map.class);
        
        return response.hits().hits();
    }


    public static List<Hit<Map>> booleanSearch(ElasticsearchClient client , String field1 , String text1 , String field2 , String text2 , String operator , int k) throws IOException {

        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }


        SearchResponse<Map> response;
        if (operator.equalsIgnoreCase("AND")){
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.must(m -> m.match(t -> t.field(field1).query(text1))).must(m -> m.match(t -> t.field(field2).query(text2))))).highlight(h -> h.fields(field1, f -> f).fields(field2, f -> f)) , Map.class);
        } else if (operator.equalsIgnoreCase("OR")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.should(m -> m.match(t -> t.field(field1).query(text1))).should(m -> m.match(t -> t.field(field2).query(text2))).minimumShouldMatch("1"))).highlight(h -> h.fields(field1, f -> f).fields(field2, f -> f)) , Map.class);
        } else if (operator.equalsIgnoreCase("NOT")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.must(m -> m.match(t -> t.field(field1).query(text1))).mustNot(m -> m.match(t -> t.field(field2).query(text2))))).highlight(h -> h.fields(field1, f -> f).fields(field2, f -> f)) , Map.class);
        } else { 
            System.out.println("Invalid boolean operator");
            return List.of();
        }

        return response.hits().hits(); 

    }

    public static List<Hit<Map>>  phrase(ElasticsearchClient client , String field , String text , int k) throws IOException {
        
        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }

        SearchResponse<Map> response = client.search(s -> s.index("publications").size(k).query(q -> q.matchPhrase(m -> m.field(field).query(text))).highlight(h -> h.fields(field , f -> f)) , Map.class);
        return response.hits().hits();

    }

    public static List<Hit<Map>> SearchYear(ElasticsearchClient client , int year , String operator , int k) throws IOException {
        
        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }

        SearchResponse<Map> response;
        if (operator.equalsIgnoreCase("BEFORE")){
            response = client.search(s -> s.index("publications").size(k).query(q -> q.range(r -> r.number(n -> n.field("year").lt((double)year)))) , Map.class);
        } else if (operator.equalsIgnoreCase("AFTER")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.range(r -> r.number(n -> n.field("year").gt((double)year)))) , Map.class);
        } else if (operator.equalsIgnoreCase("EXACT")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.term(t -> t.field("year").value(year))) , Map.class);
        } else {
            System.out.println("Operator not found");
            return List.of();
        }

       return response.hits().hits();

    }

    public static List<Hit<Map>> combined(ElasticsearchClient client , String field , String text , int year , String operator , int k) throws IOException  {
        
        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }


        SearchResponse<Map> response;

        if (operator.equalsIgnoreCase("BEFORE")){
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.must(m -> m.match(t -> t.field(field).query(text))).filter(f -> f.range(r -> r.number(n -> n.field("year").lt((double)year)))))).highlight(h -> h.fields(field, f -> f)) , Map.class);
        } else if (operator.equalsIgnoreCase("AFTER")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.must(m -> m.match(t -> t.field(field).query(text))).filter(f -> f.range(r -> r.number(n -> n.field("year").gt((double)year)))))).highlight(h -> h.fields(field, f -> f)) , Map.class);
        } else if (operator.equalsIgnoreCase("EXACT")) {
            response = client.search(s -> s.index("publications").size(k).query(q -> q.bool(b -> b.must(m -> m.match(t -> t.field(field).query(text))).filter(f -> f.term(t -> t.field("year").value(year))))).highlight(h -> h.fields(field, f -> f)) , Map.class);
        } else {
            System.out.println("Operator not found");
            return List.of();
        } 
        
       return response.hits().hits();
      
    }

    public static List<Hit<Map>> topKPublications(ElasticsearchClient client , String id , int k) throws IOException{


        if (k <= 0) {
            System.out.println("Invalid number of results");
            return List.of();
        }

        SearchResponse<Map> response = client.search(s -> s.index("publications").size(k).query(q -> q.moreLikeThis(m -> m.fields("title", "booktitle", "journal").like(l -> l.document(d -> d.index("publications").id(id))).minTermFreq(1).minDocFreq(1).include(false))).highlight(h -> h.fields("title", f -> f).fields("booktitle", f -> f).fields("journal", f -> f)), Map.class);
        return response.hits().hits();

    }

    


}

