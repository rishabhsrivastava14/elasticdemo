package com.jio.elastickdemo.rest.controller;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jio.elastickdemo.model.IcmItemConnectivity;
import com.jio.elastickdemo.model.IcmItemConnectivityDto;
import com.jio.elastickdemo.repository.IcmItemConnectivityRepository;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;

/**
 * 
 * @author Mohammad.Alam
 *
 */

@RestController
public class ActivationRestController {
	@Autowired
	IcmItemConnectivityRepository icmItemConnectivityRepository;

	@PostMapping("/createOrUpdateIndex")
	public ResponseEntity<Object> createOrUpdateIndexes(@RequestBody IcmItemConnectivity icmItemConnectivity)
			throws IOException {

		String response = icmItemConnectivityRepository.createOrUpdateIndexes(icmItemConnectivity);

		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	@PostMapping("/createOrUpdateBulkIndex")
	public ResponseEntity<Object> createOrUpdateBulkIndexes(
			@RequestBody List<IcmItemConnectivity> icmItemConnectivities) throws IOException {

		String response = icmItemConnectivityRepository.createOrUpdateBulkIndexes(icmItemConnectivities);

		return new ResponseEntity<>(response, HttpStatus.OK);

	}
	
	@GetMapping("/activation-header")
	public ResponseEntity<Object> activationHeaderDownload(/*@RequestBody IcmItemConnectivity icmItemConnectivityRequest*/) throws IOException, ElasticsearchException, IllegalArgumentException, IllegalAccessException, ParseException {
		// TODO: TODO: pass the request object and remove the builder object, also remove the builder,allargconstructor from the entity class.
		IcmItemConnectivity connectivity= IcmItemConnectivity.builder()
				.start_date("26-07-2023 10:50:50")
				.end_date("30-07-2023 18:30:00")
				.zd_code("0662001394")
				.scheme("MNPACTWOLEADRET")
				.scheme_number("19537")
				.scheme_type("MERCHANTTYPE")
			.build();
		System.out.println("Start--->" + LocalDateTime.now());
		List<IcmItemConnectivityDto> response = icmItemConnectivityRepository.getActivationCommissionDownload(connectivity);
		System.out.println("End--->" + LocalDateTime.now());
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

	@GetMapping("/activation-header-commission")
	public ResponseEntity<Object> activationCommission(/*@RequestBody IcmItemConnectivity icmItemConnectivityRequest*/) throws IOException, ElasticsearchException, IllegalArgumentException, IllegalAccessException, ParseException {
		// TODO: pass the request object and remove the builder object, also remove the builder,allargconstructor from the entity class.
		IcmItemConnectivity connectivity= IcmItemConnectivity.builder()
				.start_date("26-07-2023 10:50:50")
				.end_date("30-07-2023 18:30:00")
				.zd_code("0662001394")
				.scheme("MNPACTWOLEADRET")
				.scheme_number("19537")
				.scheme_type("MERCHANTTYPE")
			.build();
		System.out.println("Start--->" + LocalDateTime.now());
		Double response = icmItemConnectivityRepository.getActivationCommission(connectivity);
		System.out.println("End--->" + LocalDateTime.now());
		return new ResponseEntity<>(response, HttpStatus.OK);

	}

}
