package com.jio.elastickdemo.config;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
/**
 * 
 * @author Mohammad.Alam
 *
 */

@Configuration
public class EsConfiguration {

	@Bean
	public RestClient getRestClient() {
		return getCleint().build();
	}

	public RestClientBuilder getCleint() {
		final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
		credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials("appuser", "App$rilcom23"));

		RestClientBuilder builder = RestClient.builder(new HttpHost("10.135.34.104", 9200))
				.setHttpClientConfigCallback(b -> b.setDefaultCredentialsProvider(credentialsProvider))
				.setStrictDeprecationMode(true);
		return builder;

	}

	@Bean
	public ElasticsearchTransport getElasticsearchTransport() {
		return new RestClientTransport(getRestClient(), new JacksonJsonpMapper());
	}

	@Bean
	public ElasticsearchClient getElasticsearchClient() {
		ElasticsearchClient client = new ElasticsearchClient(getElasticsearchTransport());
		return client;
	}

}
