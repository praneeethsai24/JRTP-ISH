package com.nt.service;

import java.awt.Color;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.nt.utils.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.nt.bindings.COSummary;
import com.nt.entity.CitizenAppRegistrationEntity;
import com.nt.entity.CoTriggersEntity;
import com.nt.entity.DcCaseEntity;
import com.nt.entity.ElgibilityDetailsEntity;
import com.nt.repository.IApplicationRegistrationRepository;
import com.nt.repository.ICOTriggerRepository;
import com.nt.repository.IDcCaseRepository;
import com.nt.repository.IElgibilityDeterminationRepository;

@Service
public class ICorrespondenceMgmtServiceImpl implements ICorrespondenceMgmtService {
	@Autowired
	private IApplicationRegistrationRepository citizenRepo;
	@Autowired
	private IElgibilityDeterminationRepository elgiRepo;
	@Autowired
	private ICOTriggerRepository triggerRepo;
	@Autowired
	private IDcCaseRepository caseRepo;

	@Autowired
	private EmailUtils emailUtils;
	int pendingTriggers = 0;
	int successTriggers = 0;

	@Override
	public COSummary processPendingTriggers() {
		CitizenAppRegistrationEntity citizenEntity = null;
		ElgibilityDetailsEntity elgiEntity = null;

		// get all pending triggers
		List<CoTriggersEntity> triggersList = triggerRepo.findByTriggerStatus("pending");
		COSummary summary = new COSummary();
		summary.setTotalTriggers(triggersList.size());

		ExecutorService executorService = Executors.newFixedThreadPool(10);
		ExecutorCompletionService<Object> pool = new ExecutorCompletionService<Object>(executorService);
		// process each pending trigger
		for (CoTriggersEntity triggerEntity : triggersList) {
			pool.submit(() -> {
				// get Elgibilty details basedon caseNo
				try {
					processTrigger(summary, triggerEntity);
					successTriggers++;
				} catch (Exception e) {
					e.printStackTrace();
					pendingTriggers++;
				}
				return null;
			});

		} // for

		summary.setSuccessTriggers(successTriggers);
		summary.setPendingTriggers(pendingTriggers);
		return summary;
	}

	private CitizenAppRegistrationEntity processTrigger(COSummary summary, CoTriggersEntity triggerEntity)
			throws Exception {
		CitizenAppRegistrationEntity citizenEntity = null;
		ElgibilityDetailsEntity elgiEntity = elgiRepo.findByCaseNo(triggerEntity.getCaseNo());
		Optional<DcCaseEntity> optCaseEntity = caseRepo.findById(triggerEntity.getCaseNo());
		if (optCaseEntity.isPresent()) {
			DcCaseEntity caseEntity = optCaseEntity.get();
			Integer appId = caseEntity.getAppId();
			// get the citizen deetails based on AppId
			Optional<CitizenAppRegistrationEntity> optCitizenEntity = citizenRepo.findById(appId);
			if (optCaseEntity.isPresent()) {
				citizenEntity = optCitizenEntity.get();
			}
		}

		// generate pdf doc having eligibility details and send that pdf doc as email

		generatePdfAndSendMail(elgiEntity, citizenEntity);
		return citizenEntity;
	}

	private void generatePdfAndSendMail(ElgibilityDetailsEntity elgiEntity, CitizenAppRegistrationEntity citizenEntity)
			throws Exception {

		// create Document obj (openPdf)
		Document document = new Document(PageSize.A4);
		// create pdf file to write content init with caseNo
		File file = new File(elgiEntity.getCaseNo() + ".pdf");
		FileOutputStream fos = new FileOutputStream(file);
		// get PdfWriter to write to the document and response obj
		PdfWriter.getInstance(document, fos);
		// open the document
		document.open();
		// Define Font for the Paragraph
		Font font = FontFactory.getFont(FontFactory.TIMES_BOLD);
		font.setSize(30);
		font.setColor(Color.CYAN);

		// create the paragraph having content and above font style
		Paragraph para = new Paragraph("Plan Approval/Denial Communication", font);
		para.setAlignment(Paragraph.ALIGN_CENTER);
		// add paragraph to document
		document.add(para);

		// Display search results as the pdf table
		PdfPTable table = new PdfPTable(10);
		table.setWidthPercentage(70);
		table.setWidths(new float[] { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f });
		table.setSpacingBefore(2.0f);

		// prepare heading row cells in the pdf table
		PdfPCell cell = new PdfPCell();
		cell.setBackgroundColor(Color.gray);
		cell.setPadding(5);
		Font cellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
		cellFont.setColor(Color.BLACK);

		cell.setPhrase(new Phrase("TraceID", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("CaseNo", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("HolderName", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("HolderSSN", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("planName", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("planStatus", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("planStartDate", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("planEndDate", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("BenifitAmount", cellFont));
		table.addCell(cell);
		cell.setPhrase(new Phrase("Denailreason", cellFont));
		table.addCell(cell);

		// add data cells to pdftable
		table.addCell(String.valueOf(elgiEntity.getEdTraceId()));
		table.addCell(String.valueOf(elgiEntity.getCaseNo()));
		table.addCell(elgiEntity.getHolderName());
		table.addCell(String.valueOf(elgiEntity.getHolderSSN()));
		table.addCell(elgiEntity.getPlanName());
		table.addCell(elgiEntity.getPlanStatus());
		table.addCell(String.valueOf(elgiEntity.getPlanStartDate()));
		table.addCell(String.valueOf(elgiEntity.getPlanEndDate()));
		table.addCell(String.valueOf(elgiEntity.getBenifitAmt()));
		table.addCell(String.valueOf(elgiEntity.getDenialReason()));
		// add table to document
		document.add(table);
		// close the document
		document.close();

		//
		String subject = "Plan Approval/denail Mail";
		String body = "Hello Mr/Miss/Mrs." + citizenEntity.getFullName()
				+ ", this mail contains complete details plan approval or denail";

		emailUtils.sendMail(citizenEntity.getEmail(), // send to citizen email
				subject, body, file);

		updateCoTrigger(elgiEntity.getCaseNo(), file);

	}

	private void updateCoTrigger(int caseNo, File file) throws Exception {
		CoTriggersEntity triggersEntity = triggerRepo.findByCaseNo(caseNo);
		byte[] pdfContent = new byte[(int) file.length()];
		FileInputStream fis = new FileInputStream(file);
		fis.read(pdfContent);
		if (triggersEntity != null) {
			triggersEntity.setCoNoticePdf(pdfContent);
			triggersEntity.setTriggerStatus("completed");
			triggerRepo.save(triggersEntity);
		}
		fis.close();
	}

}
