import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;

public class ElasticConnection {

    public static ElasticsearchClient connect(){

        RestClient rest_client = RestClient.builder(new HttpHost("localhost", 9200, "http")).build();
        ElasticsearchTransport transport = new RestClientTransport(rest_client, new JacksonJsonpMapper());
        ElasticsearchClient client = new ElasticsearchClient(transport);
        return client;
    }

    public static void main(String[] args) throws Exception {

        ElasticsearchClient client = connect();
        boolean connected = client.ping().value();

        if (connected) {
            System.out.println("Connection successful!");
        } else {
            System.out.println("Connection failed!");
        }
        ElasticIndex.createIndex(client);
       

        PULP test = new PULP(  "article",
        "Test Author",
        "",
        "Test Publication",
        "",
        "Test Journal",
        2026,
        "",
        "test-doi",
        "",
        "");
        ElasticIndex.indexPublication(client, test);

        PULP updated = new PULP(
            "article",
            "Test Author",
            "",
            "Updated Publication",
            "",
            "Test Journal",
            2025,
            "",
            "test-doi",
            "",
            ""
        );

        ElasticIndex.updatePublication(client, "test-doi", updated);

        client._transport().close();
    }



}