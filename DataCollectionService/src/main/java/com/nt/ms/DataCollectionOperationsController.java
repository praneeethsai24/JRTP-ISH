package com.nt.ms;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nt.bindings.ChildInputs;
import com.nt.bindings.DcSummaryReport;
import com.nt.bindings.EducationInputs;
import com.nt.bindings.IncomeInputs;
import com.nt.bindings.PlanSelectionInputs;
import com.nt.service.IDcMgmtService;

@RestController
@RequestMapping("/dc-api")
public class DataCollectionOperationsController {

	@Autowired
	private IDcMgmtService dcService;

	@GetMapping("/planNames")
	public ResponseEntity<List<String>> DisplayPlanNames() {
		List<String> listplanNames = dcService.showAllPlanNames();
		return new ResponseEntity<List<String>>(listplanNames, HttpStatus.OK);
	}

	@PostMapping("/generateCaseNo/{appId}")
	public ResponseEntity<Integer> generateCaseNo(@PathVariable int appId) {
		Integer caseNo = dcService.generateCaseNo(appId);
		return new ResponseEntity<Integer>(caseNo, HttpStatus.OK);
	}

	@PutMapping("/updatePlanSelection")
	public ResponseEntity<Integer> savePlanaSelection(@RequestBody PlanSelectionInputs inputs) {
		Integer caseNo = dcService.savePlanSelection(inputs);
		return new ResponseEntity<Integer>(caseNo, HttpStatus.CREATED);

	}

	@PostMapping("/saveIncome")
	public ResponseEntity<Integer> saveIncomeDetails(@RequestBody IncomeInputs income) {
		Integer caseNo = dcService.saveIncomeDetails(income);
		return new ResponseEntity<Integer>(caseNo, HttpStatus.CREATED);
	}

	@PostMapping("/saveEductaion")
	public ResponseEntity<Integer> saveEducationDetails(@RequestBody EducationInputs education) {
		Integer caseNo = dcService.saveEducationDetails(education);
		return new ResponseEntity<Integer>(caseNo, HttpStatus.CREATED);
	}

	@PostMapping("/saveChilds")
	public ResponseEntity<Integer> saveChildrenDetails(@RequestBody List<ChildInputs> childs) {
		Integer caseNo = dcService.saveChildrenInputs(childs);
		return new ResponseEntity<Integer>(caseNo, HttpStatus.CREATED);
	}

	@GetMapping("/report/{caseNo}")
	public ResponseEntity<DcSummaryReport> showSummaryReport(@PathVariable int caseNo) {
		DcSummaryReport report = dcService.showDcSummary(caseNo);
		return new ResponseEntity<DcSummaryReport>(report, HttpStatus.OK);
	}
}
