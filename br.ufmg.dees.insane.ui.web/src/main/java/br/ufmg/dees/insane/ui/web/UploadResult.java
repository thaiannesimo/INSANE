/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2006
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://insane.dees.ufmg.br
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.web;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.axiom.om.OMElement;
import org.apache.tapestry.IExternalPage;
import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.annotations.InjectObject;
import org.apache.tapestry.callback.ExternalCallback;
import org.apache.tapestry.engine.IEngineService;
import org.apache.tapestry.html.BasePage;

public abstract class UploadResult extends BasePage implements IExternalPage{
	/* The path to a folder where the files will be stored */
	public abstract String getFilesFolder();

	/* Get the Http response to pass the download file */
	public abstract HttpServletResponse getResponse();

	// inject the image server to display the file inside the result.html
	@InjectObject("engine-service:image")
	public abstract IEngineService getImageService();

	// the uploaded file Name
	abstract public void setUploadFileName(String txt);
	abstract public String getUploadFileName();
	//	 the uploaded file Size
	abstract public void setUploadFileSize(String txt);
	abstract public String getUploadFileSize();

	/* The page of the getModelSolved webService Result */
	abstract public SolveResult getSolvePage();
	
	/* The page of the getFigure webService Result */
	abstract public SeeDraw getDrawPage();

	/* The Possible error IPage */
	public abstract Error getErrorPage();	

	abstract public void setFileContext(String txt);
	abstract public String getFileContext();
	
	
	// get the file url from the image service
	public String getImageUrl() {
		return getImageService().getLink(false,
				new Object[] {getUploadFileName()}).getURL();
	}

	
	abstract public void setTextContent(String txt);	
	abstract public String getTextContent();
	
	public void activateExternalPage(Object[] parameters, IRequestCycle cycle) {
		setUploadFileSize((String) parameters[0]);
		setFileContext((String) parameters[1]);
		setTextContent((String) parameters[2]);
		setUploadFileName((String) parameters[3]);
	}

	//	 A file description - if figure displays it inside the page
	public String getUploadFileDes(){
		String sufix = FilesUtils.getFileSufix(getUploadFileName());
		if (sufix.equals("jpg")||sufix.equals("gif")||sufix.equals("jpeg")) {
			return "This is your figure file:";
		}
		else return "";
	}
	
	public String getFileNameDown(){
		String name= getFilesFolder()+File.separator+getUploadFileName();
		return name;
	}

	@SuppressWarnings("unchecked")
	public IPage onSOLVE() {

		try {
			// Preparing to call the webService
			//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
			br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );

			//	create the stub to the InsaneServer at LocalHost (locally)
			//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
			//	Increase the time out when sending large attachments
			//  needed when moving from java 1.5 to 1.6
			stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(2400000);// 40min

			// create the request (= service method name) VIA STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolved req= new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolved();

			//	getting the file to send....	
			String fileName = getFilesFolder()+File.separator+FilesUtils.getDownName(getUploadFileName());

			//	create the document element to send to the webservice (read from the file)!
			OMElement elem2 =  AxiomUtils.readXmlFile(fileName);

			// setting the document at the stub 
			req.setParam0(elem2);
			//	the short name, without path
			req.setParam1(FilesUtils.getDownName(getUploadFileName()));

			//	 invoking the service and getting the response .... via STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolvedResponse res = stub.getModelSolved(req);
			
			//	 getting the OMelement from the response  of the webService 
			OMElement elemResult =res.get_return(); 
			
			// check some webService error
			if (elemResult.getLocalName().equals("ERROR")){
				throw new Exception("\nGot a WebService error: \n"+elemResult.getText());
			}

			//	gets the InsaneWebApplication directory
			File basicDir =new File(getFilesFolder());
			
			// create a file dir to the results files	
			String appNameDir=FilesUtils.getShortName(getUploadFileName());
			File resultsDir =new File(basicDir.getAbsolutePath() + File.separator + appNameDir);
			// checks if this dir exists:clean it up if not: create it.
			if (resultsDir.exists()){
				File[] existFiles = resultsDir.listFiles();
				for (int i=0;i<existFiles.length;i++){
					existFiles[i].delete();
				}
			}
			else if (resultsDir.mkdir()) {;} 

			Boolean saveObject; String filename2;
			// gets all the results files elements
			Iterator filesIter = elemResult.getChildElements();
			while (filesIter.hasNext()) {
				// read each result file element
				OMElement xmlElement = (OMElement) filesIter.next();
				if (!(xmlElement==null)){						
					// setting the name of the destination file (is the name of the omelement)
					filename2 = resultsDir.getAbsolutePath()+File.separator+xmlElement.getLocalName();
					saveObject = AxiomUtils.saveBinFile(xmlElement, filename2);
					if (!saveObject) {
						throw new Exception("Could not save the result file!"+filename2);
					}

				}
			}
			// gets the results files
			File[] existFiles = resultsDir.listFiles();
			// create the FileResult List
			List <FileResult> isnlista = new ArrayList();
			List <FileResult> xmllista = new ArrayList();
			for (int i=0;i<existFiles.length;i++){
				FileResult fr = new FileResult(existFiles[i].getName());
				fr.setPath(existFiles[i].getAbsolutePath());
				fr.setRelativePath(appNameDir);
				if (FilesUtils.getFileSufix(existFiles[i].getName()).equals("isn")){					
					isnlista.add(fr);	
				}
				else if (FilesUtils.getFileSufix(existFiles[i].getName()).equals("xml")){					
					xmllista.add(fr);	
				}

			} 
			Collections.sort(isnlista, new Comparator() {
				public int compare(Object o1, Object o2) {

					String s1 = ((FileResult) o1).getName();
					String s2 = ((FileResult) o2).getName();
					return s1.compareTo(s2);
				}
			});
			Collections.sort(xmllista, new Comparator() {
				public int compare(Object o1, Object o2) {

					String s1 = ((FileResult) o1).getName();
					String s2 = ((FileResult) o2).getName();
					return s1.compareTo(s2);
				}
			});
	        getSolvePage().setIsnFiles(isnlista);
			getSolvePage().setXmlFiles(xmllista);
			getSolvePage().setInputFileName(getUploadFileName());
			getSolvePage().setWSstatus("OK!!! Runned by the Insane Service!");

			return getSolvePage();
		}catch (Exception e) {
			Error errorPage = getErrorPage();
			errorPage.setErrorMessage("ERROR running the InsaneService Solve!\n"+e.getLocalizedMessage());
			return errorPage;
		}
	}// end of onSOLVE
	
	public IPage onDRAW() {
		String figFileName="";

		try {
			// Preparing to call the webService
			//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
			br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );

			//	create the stub to the InsaneServer at LocalHost (locally)
			//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
			//	Increase the time out when sending large attachments
			//  needed when moving from java 1.5 to 1.6
			stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(2400000);// 40min

			// create the request (= service method name) VIA STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigure req= new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigure();

			//	getting the file to send....	
			String fileName = getFilesFolder()+File.separator+FilesUtils.getDownName(getUploadFileName());

			//	create the document element to send to the webservice (read from the file)!
			OMElement elem2 =  AxiomUtils.readBinFile(fileName);

			// setting the document at the stub 
			req.setParam0(elem2);
			
			//	 invoking the service and getting the response .... via STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigureResponse res = stub.getFigure(req);

			//	 getting the OMelement from the response  of the webService 
			OMElement elemResult =res.get_return(); 

			// check some webService error
			if (elemResult.getLocalName().equals("ERROR")){
				throw new Exception("\nGot a WebService error: \n"+elemResult.getText());
			}

			//	gets the InsaneWebApplication directory
			File basicDir =new File(getFilesFolder());
			// create a file dir to the results files	
			String appNameDir=FilesUtils.getShortName(getUploadFileName());
			File resultsDir =new File(basicDir.getAbsolutePath() + File.separator + appNameDir);
			// checks if this dir exists:clean it up if not: create it.
			if (resultsDir.exists()){
				File[] existFiles = resultsDir.listFiles();
				for (int i=0;i<existFiles.length;i++){
					existFiles[i].delete();
				}
			}
			else if (resultsDir.mkdir()) {;} 

			Boolean saveObject; 
			// gets all the results files elements
			OMElement xmlElement = (OMElement) elemResult.getFirstOMChild();
			if (!(xmlElement==null)){						
				// setting the name of the destination file (is the name of the omelement)
				figFileName = resultsDir.getAbsolutePath()+File.separator+xmlElement.getLocalName();
				saveObject = AxiomUtils.saveBinFile(xmlElement, figFileName);
				if (!saveObject) {
					throw new Exception("Could not save the figure file!"+figFileName);
				}

			}
			// gets the results files
			getDrawPage().setFigFileName(FilesUtils.getDownName(figFileName).replaceAll(".png", ""));
			getDrawPage().setFullPattFigFileName(figFileName);
			getDrawPage().setNextPage(new ExternalCallback(this, new String[] 
			  { getUploadFileSize(), getFileContext(),getTextContent(),getUploadFileName() }));
			return getDrawPage();
		}catch (Exception e) {
			Error errorPage = getErrorPage();
			errorPage.setErrorMessage("ERROR running the InsaneService Draw!\n"+e.getLocalizedMessage());
			return errorPage;
		}
	}// end of onDRAW
}