package br.ufmg.dees.insane.parser.transcriptor;

import java.io.FileReader;
import java.io.IOException;

import br.ufmg.dees.insane.parser.transcriptor.modelData.TranscriptionModel;

/**
 * Class responsible for transcription file information of ANSYS to model the data.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class TranscriptionAnsysToModelData {

	private TranscriptionModel model;
	
	private String elementTypeFile;
	private String materialListFile;
	private String nodeListFile;
	private String restraintsListFile;
	private String elementListFile;
//	private String loadingListFile;
	
	public TranscriptionAnsysToModelData(){
		this.model = new TranscriptionModel();
	}
	
	public void fillModelFromAnsys() throws IOException{

		String classeM = "FemModel";
		String problema = "Parametric";

		model = new TranscriptionModel(classeM, problema);

		String nomeArqElemT = elementTypeFile;
		FileReader fiTE = null;
		int[] val = null;
		try {
			fiTE = new FileReader(nomeArqElemT);

			val = FillingModelDataFromAnsysFiles.readElementType(fiTE, model);		

		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			System.out.println(msg);
		}
		
		int gL = val[0];
		int ref = val[1];
		
		
		//Material
		String nomeArqMaterial = materialListFile;
		FileReader fiM = null;
		try {
			fiM = new FileReader(nomeArqMaterial);

			FillingModelDataFromAnsysFiles.readMaterial(fiM, model);			

		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			System.out.println(msg);
		}

		
		//Secao
		for (int i = 0; i < 1; i++) {
			model.setSections(FillingModelDataFromAnsysFiles.readSection(model));
		}

		
		//Nodes
		String nomeArqNo = nodeListFile;
		FileReader fiN = null;
		try {
			fiN = new FileReader(nomeArqNo);

			FillingModelDataFromAnsysFiles.readNode(fiN, model, gL);			

		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			System.out.println(msg);
		}

		//Restraints
		String nomeArqRestr = restraintsListFile;
		FileReader fiR = null;
		try {
			fiR = new FileReader(nomeArqRestr);

			FillingModelDataFromAnsysFiles.readRestriction(fiR, gL, model);			

		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			System.out.println(msg);
		}

		boolean[] rest = null;
		for (int i = 0; i < model.getNodes().length; i++) {
			rest = model.getNodes()[i].getRestr();
			for (int j = 0; j < model.getNodes()[i].getRestrGL().length; j++) {
				rest[j] = model.getNodes()[i].getRestrGL()[j];
			}
			model.getNodes()[i].setRestr(rest);
		}
		
		
		//Elements
		String nomeArqElem = elementListFile;
		FileReader fiE = null;
		try {
			fiE = new FileReader(nomeArqElem);

			FillingModelDataFromAnsysFiles.readElement(fiE, model, ref, model.getSections()[0]);			

		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			System.out.println(msg);
		}
		

//		int resp;
//		int nC;
//		String tipo = "";
//		boolean verifique;
//
//				String nomeArqCarregamento = "";
//
//				
//					tipo = "NodeLoad";
//					nomeArqCarregamento = loadingListFile;
//					FileReader fiC = null;
//					try {
//						fiC = new FileReader(nomeArqCarregamento);
//
//						FillingModelDataFromAnsysFiles.lerCarregamento(fiC, model, tipo, i, text);
//
//					} catch (Exception e) {
//						String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
//						System.out.println(msg);
//					}
				
					
		
	}

	public TranscriptionModel getModel() {
		return model;
	}

	public void setModel(TranscriptionModel model) {
		this.model = model;
	}

	public String getElementTypeFile() {
		return elementTypeFile;
	}

	public void setElementTypeFile(String elementTypeFile) {
		this.elementTypeFile = elementTypeFile;
	}

	public String getMaterialListFile() {
		return materialListFile;
	}

	public void setMaterialListFile(String materialListFile) {
		this.materialListFile = materialListFile;
	}

	public String getNodeListFile() {
		return nodeListFile;
	}

	public void setNodeListFile(String nodeListFile) {
		this.nodeListFile = nodeListFile;
	}

	public String getRestraintsListFile() {
		return restraintsListFile;
	}

	public void setRestraintsListFile(String restraintsListFile) {
		this.restraintsListFile = restraintsListFile;
	}

	public String getElementListFile() {
		return elementListFile;
	}

	public void setElementListFile(String elementListFile) {
		this.elementListFile = elementListFile;
	}

//	public String getLoadingListFile() {
//		return loadingListFile;
//	}
//
//	public void setLoadingListFile(String loadingListFile) {
//		this.loadingListFile = loadingListFile;
//	}
	
}
