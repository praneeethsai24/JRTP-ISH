package com.nt.service;

import org.springframework.batch.core.JobExecution;

public interface IBenifitIssuranceMgmtService {
	public JobExecution sendAmountToBenificiers() throws Exception;
}
