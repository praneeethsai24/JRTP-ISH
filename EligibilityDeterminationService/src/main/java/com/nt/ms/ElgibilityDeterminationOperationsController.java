package com.nt.ms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nt.bindings.ElgibilityDetailsOutput;
import com.nt.service.IElgibilityDeterminationMgmtService;

@RestController
@RequestMapping("/ed-api")
public class ElgibilityDeterminationOperationsController {
	@Autowired
	private IElgibilityDeterminationMgmtService elgiService;
@GetMapping("/determine/{caseNo}")
	public ResponseEntity<ElgibilityDetailsOutput> checkPlanElgibility(@PathVariable Integer caseNo) {
		ElgibilityDetailsOutput output = elgiService.determineElgibilty(caseNo);
		return new ResponseEntity<ElgibilityDetailsOutput>(output, HttpStatus.OK);
	}

}
