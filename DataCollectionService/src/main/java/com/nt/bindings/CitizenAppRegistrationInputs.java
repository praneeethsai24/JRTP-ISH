package com.nt.bindings;

import java.util.Date;

import lombok.Data;

@Data
public class CitizenAppRegistrationInputs {
	private String fullName;
	private String email;
	private String gender;
	private Date dob;
	private long ssn;
	private long phoneNO;
}
