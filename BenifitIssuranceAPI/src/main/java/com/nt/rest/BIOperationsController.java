package com.nt.rest;

import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nt.service.IBenifitIssuranceMgmtService;

@RestController
@RequestMapping("/bi-api")
public class BIOperationsController {
	@Autowired
	private IBenifitIssuranceMgmtService biService;

	@GetMapping("/send")
	public ResponseEntity<String> sendAmount() throws Exception {
		JobExecution execution = biService.sendAmountToBenificiers();
		return new ResponseEntity<String>(execution.getExitStatus().getExitDescription(), HttpStatus.OK);
	}
}
