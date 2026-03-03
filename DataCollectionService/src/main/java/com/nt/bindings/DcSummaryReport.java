package com.nt.bindings;

import java.util.List;

import lombok.Data;

@Data
public class DcSummaryReport {
	private PlanSelectionInputs planDetails;
	private IncomeInputs incomeDetails;
	private EducationInputs eduDetails;
	private List<ChildInputs> childrenDetails;
	private CitizenAppRegistrationInputs citizenDetails;
	private String PlanName;
}
