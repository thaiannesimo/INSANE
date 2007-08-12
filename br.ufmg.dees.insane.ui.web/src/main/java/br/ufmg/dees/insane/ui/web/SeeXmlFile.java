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

import org.apache.axiom.om.OMElement;
import org.apache.tapestry.IExternalPage;
import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.callback.ExternalCallback;
import org.apache.tapestry.form.IPropertySelectionModel;
import org.apache.tapestry.form.StringPropertySelectionModel;
import org.apache.tapestry.html.BasePage;

public abstract class SeeXmlFile extends BasePage implements IExternalPage{

	/* The Possible error IPage */
	public abstract Error getErrorPage();	
	
	/* The page to display the result figure*/
	abstract public SeeDraw getDrawPage();
	
	/* The path to a folder where the files will be stored */
	public abstract String getFilesFolder();

	// XmlFileName to be displayed 
	abstract public void setXmlFileName(String txt);	
	abstract public String getXmlFileName();

	//	 The Result HTML generated to be displayed inside the page
	abstract public void setResultHtml(String txt);	
	abstract public String getResultHtml();

	// The .isn file Name corresponding to the .xml choosen
	abstract public void setResultIsn(String txt);
	abstract public String getResultIsn();

	// The result label choosen at the combo box
	abstract public String getResultLabel();

	// retrieves the html transformed with the xsl file
	public String getXmlTransformed(){
		return FilesUtils.readTxtFile(getResultHtml(), "");
	}
	
	public void activateExternalPage(Object[] parameters, IRequestCycle cycle) {
		setXmlFileName((String) parameters[0]);
		setResultHtml((String) parameters[1]);
		setResultIsn((String) parameters[2]);
	}

	// This method uses The Insane WebService getModelKeys method to retrieve the avaiable results labels 
	public IPropertySelectionModel getAvailLabels() {
		String[] elemResult={"not avaiable"};
		try{
//			create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
			br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );

			//	create the stub to the InsaneServer at LocalHost (locally)
			//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
				//new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );

			//	Increase the time out when sending large attachments
			//  needed when moving from java 1.5 to 1.6
			stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
			// create the request (= service method name) VIA STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeys req= 
				new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeys();

			// getting the file to send....	
			String fileName =getResultIsn();

			// create the document element to send to the webservice (read from the file)!
			OMElement elem2 =  AxiomUtils.readBinFile(fileName);
			
			// setting the document at the stub 
			req.setParam0(elem2);

			//	 invoking the service and getting the response .... via STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeysResponse res = 
				stub.getModelKeys(req); 

			//	 getting the OMelement from the response  of the webService 
			elemResult =res.get_return(); 
			if (elemResult.length==0) throw new Exception("no keys available!");
		}
		catch (Exception e) {
			elemResult[0] ="WS Error";
		}

		return new StringPropertySelectionModel(elemResult);
	}// end of getAvailLabels

	//	 This method uses The Insane WebService getResultFigure method to retrieve the 
	// choosen result figure	
	public IPage onOk() {
		
		String reslabel=getResultLabel();
		String figFileName="";
		try {
		//	check if the label is not valid
		if (reslabel.equals("WS Error")||reslabel.equals("not avaiable")){
			throw new Exception("\nInvalid Result Label: \n"+reslabel);
		}
		//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
			br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );
			
			//	create the stub to the InsaneServer at LocalHost (locally)
			//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
				//new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
				
			//	Increase the time out when sending large attachments
			//  needed when moving from java 1.5 to 1.6
			stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
			// create the request (= service method name) VIA STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigure req= 
				new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigure();

			// getting the file to send....	
			String fileName =getResultIsn();

			// create the document element to send to the webservice (read from the file)!
			OMElement elem2 =  AxiomUtils.readBinFile(fileName);
			
			// setting the document at the stub 
			req.setParam0(elem2);
			req.setParam1(reslabel);
			
			//	 invoking the service and getting the response .... via STUB
			br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigureResponse res = 
				stub.getResultFigure(req); 

			//	 getting the OMelement from the response  of the webService 
			OMElement elemResult =res.get_return();
			
			//	check some webService error
			if (elemResult.getLocalName().equals("ERROR")){
				throw new Exception("\nGot a WebService error: \n"+elemResult.getText());
			}

			//	gets the InsaneWebApplication directory
			File basicDir =new File(getFilesFolder());
			
			// create a file dir to the results files	
			
			String appNameDir=FilesUtils.getShortName(fileName);
			
			File resultsDir =new File(basicDir.getAbsolutePath() + File.separator + appNameDir);
			// checks if this dir exists: can't clean the dir
			if (resultsDir.mkdir()) {;} 

			Boolean saveObject; 
			// save the figure
			OMElement xmlElement = (OMElement) elemResult.getFirstOMChild();
			
			if (!(xmlElement==null)){						
				// setting the name of the destination file (is the name of the omelement)
				figFileName = resultsDir.getAbsolutePath()+File.separator+FilesUtils.getDownName(xmlElement.getLocalName());
				saveObject = AxiomUtils.saveBinFile(xmlElement, figFileName);
				if (!saveObject) {
					throw new Exception("Could not save the received figure file at the server:"+figFileName);
				}

			}
			else {
				throw new Exception("\nNo figure received!");
			}
			// gets the results files
			getDrawPage().setFigFileName(FilesUtils.getDownName(figFileName).replaceAll(".png", ""));
			getDrawPage().setFullPattFigFileName(figFileName);
			getDrawPage().setNextPage(new ExternalCallback(this, new String[] 
			  {getXmlFileName(),getResultHtml(),getResultIsn() }));
			return getDrawPage();

		}catch (Exception e) {
			Error errorPage = getErrorPage();
			errorPage.setErrorMessage("ERROR when generating the Result Figure Page!\n"+e.getLocalizedMessage());
			return errorPage;
		}
	}

}