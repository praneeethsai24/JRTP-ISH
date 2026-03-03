package com.nt.service;

import com.nt.bindings.ElgibilityDetailsOutput;

public interface IElgibilityDeterminationMgmtService {
	public ElgibilityDetailsOutput determineElgibilty(int caseNo);
}
