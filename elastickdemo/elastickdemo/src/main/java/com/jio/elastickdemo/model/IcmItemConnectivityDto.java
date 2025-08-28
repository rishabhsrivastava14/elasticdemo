package com.jio.elastickdemo.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

/**
 * 
 * @author Mohammad.Alam
 *
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IcmItemConnectivityDto implements Serializable{
	private static final long serialVersionUID = 6918039871945220228L;
	
	private String scheme;
	private String scheme_number;
	private String start_date;
	private String end_date;
	private String zd_code;
	private String zd_name;
	private String state;
	private String rds_code;
	private String rds_name;
	private String partner;
	private String partner_name;
	private String quantity;
	private String commission;
	private String target;
	private String rh_targetpcntg;
	private String target_percent;
	private String eligibility_value;
	
	
}
