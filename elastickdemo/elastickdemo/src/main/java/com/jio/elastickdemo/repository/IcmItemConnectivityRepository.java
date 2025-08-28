package com.jio.elastickdemo.repository;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.jio.elastickdemo.config.ApiConstant;
import com.jio.elastickdemo.model.IcmItemConnectivity;
import com.jio.elastickdemo.model.IcmItemConnectivityDto;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 * @author Mohammad.Alam
 *
 */

@Repository
@Slf4j
public class IcmItemConnectivityRepository{

	@Autowired
	private ElasticsearchClient elasticsearchClient;
	
	public Double getActivationCommission(IcmItemConnectivity icmItemConnectivity) throws ElasticsearchException, IOException, IllegalArgumentException, IllegalAccessException, ParseException{
		
        Field[] fields = icmItemConnectivity.getClass().getDeclaredFields();
        List<Query> queries= createHeaderIndexQuery(icmItemConnectivity, fields);

        co.elastic.clients.elasticsearch.core.SearchRequest searchRequest = new co.elastic.clients.elasticsearch.core.SearchRequest.Builder()
				.index(ApiConstant.INDEX_NAME)
				.query(q -> q
						.bool(b -> b
								.must(queries)))
				.aggregations(ApiConstant.KEY_COMMISSION, a -> a
						.sum(v -> v
								.field(ApiConstant.KEY_COMMISSION)))
				.build();
    		   System.out.println(searchRequest.toString());
    		   
        SearchResponse<IcmItemConnectivityDto> a = elasticsearchClient.search(searchRequest, IcmItemConnectivityDto.class);
        Double totalCommission= a.aggregations().get(ApiConstant.KEY_COMMISSION).sum().value();
        return totalCommission;
	}
	
	public List<IcmItemConnectivityDto> getActivationCommissionDownload(IcmItemConnectivity icmItemConnectivity) throws ElasticsearchException, IOException, IllegalArgumentException, IllegalAccessException, ParseException{
		List<IcmItemConnectivityDto> responseCommList=new ArrayList<IcmItemConnectivityDto>();
        Field[] fields = icmItemConnectivity.getClass().getDeclaredFields();
        List<Query> queries= createHeaderIndexQuery(icmItemConnectivity, fields);
        int recSize=100;
        int fromSize=0;
        SearchResponse<IcmItemConnectivityDto> a = null;
       
        Long totalCnt= 0L;
        List<IcmItemConnectivityDto> finalResponse= new ArrayList<IcmItemConnectivityDto>();
        do {
        	a = fetchAllIndexes(queries, recSize, fromSize);
        	totalCnt= a.hits().total().value();
        	responseCommList= a.hits().hits().stream().map(x -> {
         		IcmItemConnectivityDto item = x.source();
         		return item;
         	}).collect(Collectors.toList());
        	fromSize=fromSize+recSize;
        	finalResponse.addAll(responseCommList);
        }while(totalCnt > (fromSize+recSize));

        //finalResponse.stream().collect(Collectors.groupingBy(IcmItemConnectivityDto::getScheme,Collectors.summingInt(e->Integer.parseInt(e.getCommission()))));
        return finalResponse;
	}

	private SearchResponse<IcmItemConnectivityDto> fetchAllIndexes(List<Query> queries, int recSize, int fromSize)
			throws IOException {
		co.elastic.clients.elasticsearch.core.SearchRequest searchRequest = new co.elastic.clients.elasticsearch.core.SearchRequest.Builder()
				.index(ApiConstant.INDEX_NAME)
				.query(q -> q
						.bool(b -> b
								.must(queries)))
				.size(recSize)
				.from(fromSize)
        		.build();
    		   System.out.println(searchRequest.toString());
    		   
        SearchResponse<IcmItemConnectivityDto> a = elasticsearchClient.search(searchRequest, IcmItemConnectivityDto.class);
		return a;
	}

	private List<Query> createHeaderIndexQuery(IcmItemConnectivity icmItemConnectivity, Field[] fields)
			throws IllegalAccessException {
		List<Query> queries = new ArrayList<Query>();
		for (int i=0; i < fields.length; i++) {
        	int j=i;
        	 Object value = fields[j].get(icmItemConnectivity);
        	 String filedname=fields[j].getName().toString();
        	 Query matchQuery= null;
        	 if(filedname.equalsIgnoreCase(ApiConstant.SER_VER_UID)) {
        		 continue;
        	 }
        	 else if(ApiConstant.START_DATE.equalsIgnoreCase(filedname)) {
        		String fromDate = getFormatedDateTime(ApiConstant.INPUT_DATETIME_FORMAT, ApiConstant.OUTPUT_DATETIME_FORMAT, icmItemConnectivity.getStart_date());
        		String toDate = getFormatedDateTime(ApiConstant.INPUT_DATETIME_FORMAT, ApiConstant.OUTPUT_DATETIME_FORMAT, icmItemConnectivity.getEnd_date());
        		
        		matchQuery= RangeQuery.of(r -> r 
        				.field(ApiConstant.RUN_DATE)
        				.from(fromDate)
        				.to(toDate))._toQuery();
        	 }else if(ApiConstant.END_DATE.equalsIgnoreCase(filedname)){
				continue;
        	 }else {
        		 matchQuery = MatchQuery.of((m) ->  m 
        		    .field(filedname)
        		    .query(String.valueOf(value)))._toQuery();
        	 }
        	 queries.add(matchQuery);
		}
		return queries;
	}
	
	private String getFormatedDateTime(String inputFormat, String outputFormat, String data) {
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern(outputFormat, Locale.ENGLISH);
		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern(inputFormat, Locale.ENGLISH);
		LocalDateTime fdate = LocalDateTime.parse(data, inputFormatter); //2023-07-26T18:30:00
		
		return outputFormatter.format(fdate);
	}
	
	public String createOrUpdateIndexes(IcmItemConnectivity icmItemConnectivity) throws IOException {
		
		IndexResponse response = elasticsearchClient
				.index(i -> i.index("activationtest").id(icmItemConnectivity.getScheme_number()).document(icmItemConnectivity));

		if (response.result().name().equals("Created")) {
			return new StringBuilder("Activation document has been created successfully.").toString();
		} else if (response.result().name().equals("Updated")) {
			return new StringBuilder("Activation document has been updated successfully.").toString();
		}
		return new StringBuilder("Error while performing the operation.").toString();
	}
	
	public String createOrUpdateBulkIndexes(List<IcmItemConnectivity> icmItemConnectivities) throws ElasticsearchException, IOException {
		BulkRequest.Builder br = new BulkRequest.Builder();

		for (IcmItemConnectivity icmItem : icmItemConnectivities) {
		    br.operations(op -> op           
		        .index(idx -> idx            
		            .index("activationtest")       
		            .id(icmItem.getScheme_number()).document(icmItem)
		        )
		    );
		}

		BulkResponse result = elasticsearchClient.bulk(br.build());

		// Log errors, if any
		Integer createdCount= Integer.valueOf(0);
		Integer updatedCount= Integer.valueOf(0);
		if (result.errors()) {
		    log.error("Bulk had errors");
		    for (BulkResponseItem item: result.items()) {
		        if (item.error() != null) {
		            log.error(item.error().reason());
		        }
		    }
		}else {
			 for (BulkResponseItem item: result.items()) {
			        if (item.result().contains("created")) {
			        	createdCount++;
			        	log.info("Document has been created successfully.");//return new StringBuilder("Activation document has been created successfully.").toString();
					} else if (item.result().contains("updated")) {
						updatedCount++;
						log.info("Document has been updated successfully.");//return new StringBuilder("Activation document has been updated successfully.").toString();
					}
			    }
		}
		return "Created/Updated :"+createdCount+"/"+updatedCount;
	}
}
