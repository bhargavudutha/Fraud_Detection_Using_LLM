/*
package com.genai.llm.fraud.detect.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import dev.langchain4j.store.embedding.elasticsearch.ElasticsearchEmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;

@Service
public class ContextLoadService 
{		
	private String vectorDbName = null;
	private Map<String, String> configMap = null;
	
	private EmbeddingStore<TextSegment> embeddingStoreChroma = null;
	private EmbeddingStore<TextSegment> embeddingStoreElasticSearch = null;
	private EmbeddingStore<TextSegment> embeddingStoreQdrant = null;
	private EmbeddingStore<TextSegment> embeddingStore = getEmbeddingStore();
	
	public EmbeddingStore<TextSegment> getEmbeddingStore()
	{	
		configMap = new FileUtilsService().loadConfig();
		vectorDbName = configMap.get("vectorDbName");
				
		if("chroma".equals(configMap.get(vectorDbName)))
		{
			embeddingStore = getEmbeddingStoreChroma();
		}
		else if("elasticsearch".equals(vectorDbName))
		{
			embeddingStore = getEmbeddingStoreElasticSearch();
		}
		else if("qdrant".equals(vectorDbName))
		{
			embeddingStore = getEmbeddingStoreQdrant();
		}
		else //default
		{
			vectorDbName = "chroma";
			System.out.println("---- vectorDb not specified: defaulting to : "+ vectorDbName);
			embeddingStore = getEmbeddingStoreChroma();
		}
		
		System.out.println("---- completed connect to "+ vectorDbName +". Got embeddingStore "+embeddingStore);		
		return embeddingStore;
	}
	
	public EmbeddingStore<TextSegment> getEmbeddingStoreChroma() 
	{	
		if(embeddingStoreChroma == null)
		{
			System.out.println("---- started connect to "+vectorDbName);
			embeddingStore = ChromaEmbeddingStore.builder()
											.baseUrl(configMap.get("vectorDbUrlChroma"))
											.collectionName(configMap.get("vectorDbCollectionChroma"))
											.build();		
		}
		return embeddingStore;
	}

	public EmbeddingStore<TextSegment> getEmbeddingStoreElasticSearch() 
	{	
		if(embeddingStoreElasticSearch == null)
		{
			System.out.println("---- started connect to "+vectorDbName);	
			embeddingStore = ElasticsearchEmbeddingStore.builder()
													.serverUrl(configMap.get("vectorDbUrlElasticSearch"))
									                //.dimension(1)  //v0.27.1
									                //.indexName("collection-fraud-detect-1") //v0.27.1
									                .build();			
		}
		return embeddingStore;
	}
	
	
	public EmbeddingStore<TextSegment> getEmbeddingStoreQdrant() 
	{
		System.out.println("---- started connect to "+vectorDbName);
		
		if(embeddingStoreQdrant == null)
		{
			embeddingStoreQdrant = QdrantEmbeddingStore.builder()
											.collectionName(configMap.get("vectorDbCollectionQdrant"))
								            .host(configMap.get("vectorDbHostQdrant"))
								            .port(Integer.parseInt(configMap.get("vectorDbPortQdrant")))
									        .build();
		}
		return embeddingStoreQdrant;
	}

	public Map<String, String> getConfigMap() 
	{
		return configMap;
	}

	public void setConfigMap(Map<String, String> configMap) 
	{
		this.configMap = configMap;
	}
}*/

package com.genai.llm.fraud.detect.service;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import dev.langchain4j.store.embedding.elasticsearch.ElasticsearchEmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ContextLoadService {

    @Autowired
    private FileUtilsService fileUtilsSvc;

    private volatile EmbeddingStore<TextSegment> embeddingStore;

    public EmbeddingStore<TextSegment> getEmbeddingStore() {
        if (embeddingStore != null) return embeddingStore;

        synchronized (this) {
            if (embeddingStore != null) return embeddingStore;

            Map<String, String> cfg = fileUtilsSvc.loadConfig();

            String vectorDbName = cfg.getOrDefault("vector.db.name", "chroma").trim();

            if ("chroma".equalsIgnoreCase(vectorDbName)) {
                embeddingStore = buildChroma(cfg);
            } else if ("elasticsearch".equalsIgnoreCase(vectorDbName)) {
                embeddingStore = buildElastic(cfg);
            } else if ("qdrant".equalsIgnoreCase(vectorDbName)) {
                embeddingStore = buildQdrant(cfg);
            } else {
                System.out.println("---- vector.db.name not recognized: " + vectorDbName + " . Defaulting to chroma");
                embeddingStore = buildChroma(cfg);
            }

            System.out.println("---- completed connect to " + vectorDbName + ". Got embeddingStore " + embeddingStore);
            return embeddingStore;
        }
    }

    private EmbeddingStore<TextSegment> buildChroma(Map<String, String> cfg) {
        System.out.println("---- started connect to chroma");
        String baseUrl = cfg.getOrDefault("vector.db.url.chroma", "http://127.0.0.1:8000");
        String collection = cfg.getOrDefault("vector.db.collection.chroma", "collection-1");
        return ChromaEmbeddingStore.builder()
                .baseUrl(baseUrl)
                .collectionName(collection)
                .build();
    }

    private EmbeddingStore<TextSegment> buildElastic(Map<String, String> cfg) {
        System.out.println("---- started connect to elasticsearch");
        String url = cfg.getOrDefault("vector.db.url.elasticsearch", "http://127.0.0.1:9200");
        String index = cfg.getOrDefault("vector.db.collection.elasticsearch", "collection-1");

        // all-MiniLM-L6-v2 => 384 dims
        return ElasticsearchEmbeddingStore.builder()
                .serverUrl(url)
                .indexName(index)
                .dimension(384)
                .build();
    }

    private EmbeddingStore<TextSegment> buildQdrant(Map<String, String> cfg) {
        System.out.println("---- started connect to qdrant");
        String host = cfg.getOrDefault("vector.db.host.qdrant", "localhost");
        int port = Integer.parseInt(cfg.getOrDefault("vector.db.port.qdrant", "6333"));
        String collection = cfg.getOrDefault("vector.db.collection.qdrant", "collection-1");

        return QdrantEmbeddingStore.builder()
                .host(host)
                .port(port)
                .collectionName(collection)
                .build();
    }
}


