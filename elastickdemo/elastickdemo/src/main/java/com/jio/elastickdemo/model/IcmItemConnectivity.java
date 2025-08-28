package com.jio.elastickdemo.model;

import java.io.Serializable;

import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
/**
 * 
 * @author Mohammad.Alam
 *
 */

@Document(indexName = "activationpayouttest")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IcmItemConnectivity implements Serializable{
	public static final long serialVersionUID = -2004361413372437555L;
	@Field(type = FieldType.Text, name = "zd_code")
	public String zd_code;
	@Field(type = FieldType.Text, name = "start_date")
	public String start_date;
	@Field(type = FieldType.Text, name = "end_date")
	public String end_date;
	@Field(type = FieldType.Text, name = "scheme")
	public String scheme;
	@Field(type = FieldType.Text, name = "scheme_number")
	public String scheme_number;
	@Field(type = FieldType.Text, name = "scheme_type")
	public String scheme_type;
	
}
