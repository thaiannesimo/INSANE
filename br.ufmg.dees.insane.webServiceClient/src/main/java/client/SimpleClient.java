/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2006
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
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
package client;

import java.io.File;
import java.util.Iterator;

import org.apache.axiom.om.OMElement;

/**
 *  This class contains methods to run the INSANE WEBSERVICE
 *  @see br.ufmg.dees.insane.webServiceWS
 *   
 *
 *@author     Luciana
 *@created    May 17, 2007
 *@since      25/05/2007
 */
public class SimpleClient {
	static long startTime = System.currentTimeMillis();
	static long endTime = System.currentTimeMillis();

	/** This main method permit to run the client isolated! 
	 * The String fileName must contain the Insane Data XML file (put at the project dir)
	 * 
	 * The result files will be saved at the WSResults dir
	 */
	public static void main(String [] args) throws Exception {
		String result ="";
		 startTime = System.currentTimeMillis();

		try{
			result =solveWS();
			//result =getModelkeysWS();
		}
		catch (Exception e) {
			result ="error! \n"+e.getLocalizedMessage();
		}
		endTime= System.currentTimeMillis();
		long dif = (endTime - startTime);
		System.out.println("Execution finished!\n"+result);
		System.out.println("Total elapsed time: "+dif+" miliseconds");
	}// end of main
	
//	 =================================  getModelSolved Client =====================================//
	@SuppressWarnings("unchecked")
	public static String solveWS() throws Exception
	{	
		//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
		br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );
		
		//	create the stub to the InsaneServer at LocalHost (locally)
		//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
		//	Increase the time out when sending large attachments
		//  needed when moving from java 1.5 to 1.6
		stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
		// create the request (= service method name) VIA STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolved req= new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolved();

		// getting the file to send....	
		//String fileName ="BFS64ESA.xml";
		//String fileName ="FlexPuraEquilQ8EPlast_xsd.xml";
		
//		getting the file to send....	
		String fileName;
		System.out.println("Enter the name of the XML file:\n");
		fileName = Teclado.lerString();
		fileName = fileName.trim();

		// create the document element to send to the webservice (read from the file)!
		OMElement elem2 =  AxiomUtils.readXmlFile(fileName);
		
		System.out.println("\nInput File: "+fileName+" loaded!");

		// setting the document at the stub 
		req.setParam0(elem2);
		// the short name, without path
		req.setParam1(fileName);
		
		System.out.println("\nConnecting to the Web Service...");

		//	 invoking the service and getting the response .... via STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolvedResponse res = stub.getModelSolved(req);

		//	 getting the OMelement from the response  of the webService 
		OMElement elemResult =res.get_return(); 
		
		System.out.println("\nResults received!\n\nStarting to save files locally...");		
		String result="";
		Boolean saveObject; String filename2;
		if (elemResult.getLocalName().equals("ERROR")){
			System.out.println("\nGot a WebService error: "+elemResult.getText());
		}
		else
		{
			// sets the results directories 
			String modelName = elemResult.getFirstElement().getLocalName();
			// extracts the model name
			modelName=getModelName(modelName);
			File[] dirs = createDirs(modelName);
			// gets all the results files elements
			Iterator<OMElement> filesIter = elemResult.getChildElements();
			while (filesIter.hasNext()) {
				// read each result file element
				OMElement xmlElement = filesIter.next();
				if (!(xmlElement==null)){						
					// setting the name of the destination file (is the name of the omelement)
					if (getSufix(xmlElement.getLocalName()).equals("xml")){
						filename2 = dirs[0].getAbsolutePath()+File.separator+xmlElement.getLocalName();
					}
					else {
						filename2 = dirs[1].getAbsolutePath()+File.separator+xmlElement.getLocalName();
					}
					saveObject = AxiomUtils.saveBinFile(xmlElement, filename2);
					if (saveObject) {
						System.out.println("\nResult File: "+getShortFileName(filename2)+" received!!! ");
						
					}
					else {throw new Exception("Could not save the results files!");}
				}
			}
			result= "WebService processing succesfully finished!";
		}
		return result;
	}// end of solveWS
	
//	 =================================  getFigure Client =====================================//
	public static String getFigureWS() throws Exception
	{
		//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
		//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
		//new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );
		
		//	create the stub to the InsaneServer at LocalHost (locally)
		br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
		//	Increase the time out when sending large attachments
		//  needed when moving from java 1.5 to 1.6
		stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
		// create the request (= service method name) VIA STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigure req= new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigure();

		// getting the file to send....	
		String fileName ="kelson1_xsd.xml";

		// create the document element to send to the webservice (read from the file)!
		OMElement elem2 =  AxiomUtils.readBinFile(fileName);
		
		System.out.println("\nInput File: "+fileName+" loaded!");

		// setting the document at the stub 
		req.setParam0(elem2);
		
		System.out.println("\nConnecting to the Web Service...");

		//	 invoking the service and getting the response .... via STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigureResponse res = stub.getFigure(req); 

		//	 getting the OMelement from the response  of the webService 
		OMElement elemResult =res.get_return(); 
		
		System.out.println("\nResult received!\n\nStarting to save file locally...");
		
		String result="";

		Boolean saveObject; 
		if (elemResult.getLocalName().equals("ERROR")){
			System.out.println("\nGot a WebService error: "+elemResult.getText());
		}
		else
		{
			// sets the results directories 
			String modelName = elemResult.getFirstElement().getLocalName();
			// extracts the model name
			modelName=getModelName(modelName);
			File newdir = new File("WSResults");
			if (newdir.mkdir()) {;} 
			// gets all the results files elements
			OMElement xmlElement = (OMElement) elemResult.getFirstOMChild();
			if (!(xmlElement==null)){						
				saveObject = AxiomUtils.saveBinFile(xmlElement, newdir.getAbsolutePath()+File.separator+xmlElement.getLocalName());
					if (saveObject) {
						System.out.println("\nResult File: "+getShortFileName(xmlElement.getLocalName())+" received!!! ");
						
					}
					else {throw new Exception("Could not save the result file!");}
				}
			result= "getFigure WebService processing succesfully finished!";
		}
		return result;
	}// end of getFigureWS

//	 =================================  getFigureResult Client =====================================//
	public static String getFigureResultWS() throws Exception
	{
		//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
		//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
		//new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );
		
		//	create the stub to the InsaneServer at LocalHost (locally)
		br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
		//	Increase the time out when sending large attachments
		//  needed when moving from java 1.5 to 1.6
		stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
		// create the request (= service method name) VIA STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigure req= 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigure();

		// getting the file to send....	
		String fileName ="kelson1_xsd-LoadComb1.isn";

		// create the document element to send to the webservice (read from the file)!
		OMElement elem2 =  AxiomUtils.readBinFile(fileName);
		
		System.out.println("\nInput File: "+fileName+" loaded!");

		// setting the document at the stub 
		req.setParam0(elem2);
		req.setParam1("Displacement-Dx");
		
		System.out.println("\nConnecting to the Web Service...");

		//	 invoking the service and getting the response .... via STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigureResponse res = 
			stub.getResultFigure(req); 

		//	 getting the OMelement from the response  of the webService 
		OMElement elemResult =res.get_return(); 
		
		System.out.println("\nResult received!\n\nStarting to save file locally...");
		
		String result="";

		Boolean saveObject; 
		if (elemResult.getLocalName().equals("ERROR")){
			System.out.println("\nGot a WebService error: "+elemResult.getText());
		}
		else
		{
			// sets the results directories 
			String modelName = elemResult.getFirstElement().getLocalName();
			// extracts the model name
			modelName=getModelName(modelName);
			File newdir = new File("WSResults");
			if (newdir.mkdir()) {;} 
			// gets all the results files elements
			OMElement xmlElement = (OMElement) elemResult.getFirstOMChild();
			if (!(xmlElement==null)){						
				saveObject = AxiomUtils.saveBinFile(xmlElement, newdir.getAbsolutePath()+File.separator+xmlElement.getLocalName());
					if (saveObject) {
						System.out.println("\nResult File: "+getShortFileName(xmlElement.getLocalName())+" received!!! ");
						
					}
					else {throw new Exception("Could not save the result file!");}
				}
			result= "getFigure WebService processing succesfully finished!";
		}
		return result;
	}// end of getFigureResultWS

//	 =================================  getModelkeysWS Client =====================================//
	public static String getModelkeysWS() throws Exception
	{
		//	create the stub to the InsaneServer at The Insane Server at DEES-UFMG (remotelly)
		//br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
		//new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://insane.dees.ufmg.br:8080/axis2/services/InsaneService" );
		
		//	create the stub to the InsaneServer at LocalHost (locally)
		br.ufmg.dees.insane.webservice.InsaneServiceStub stub = 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub("http://localhost:8080/axis2/services/InsaneService" );
			
		//	Increase the time out when sending large attachments
		//  needed when moving from java 1.5 to 1.6
		stub._getServiceClient().getOptions().setTimeOutInMilliSeconds(1800000);
		// create the request (= service method name) VIA STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeys req= 
			new br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeys();

		// getting the file to send....	
		String fileName ="kelson1_xsd-LoadComb1.isn";

		// create the document element to send to the webservice (read from the file)!
		OMElement elem2 =  AxiomUtils.readBinFile(fileName);
		
		System.out.println("\nInput File: "+fileName+" loaded!");

		// setting the document at the stub 
		req.setParam0(elem2);
		
		System.out.println("\nConnecting to the Web Service...");

		//	 invoking the service and getting the response .... via STUB
		br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeysResponse res = 
			stub.getModelKeys(req); 

		//	 getting the OMelement from the response  of the webService 
		String[] elemResult =res.get_return(); 
				
		for (int i=0; i<elemResult.length;i++){
			System.out.println("Chave "+i+" ="+elemResult[i]);
		}		
		return "";
	}// end of getModelkeysWS

	
	public static File[] createDirs (String modelName){
		// creates the Directory tree
		File newdir = new File("WSResults");
		File newdirModel = new File(newdir.getAbsolutePath() + File.separator + modelName);
		File newdirXml = new File(newdirModel.getAbsolutePath() + File.separator + "XMLs");
		File newdirIns = new File(newdirModel.getAbsolutePath() + File.separator + "Insane");
		// creates the above dirs if it does not exist.
		if (newdir.mkdir()) {;} 
		if (newdirModel.mkdir()) {;}
		if (newdirXml.mkdir()) {;} 
		if (newdirIns.mkdir()) {;} 
		File[] dirs= new File[2];
		dirs[0]=newdirXml;
		dirs[1]=newdirIns;
		return dirs;
	}
	
	public static String getModelName(String elementName){
		String modelName=elementName.substring(0,elementName.lastIndexOf('.'));
		int index = modelName.indexOf("-STEP");
		if (index>0) modelName = modelName.substring(0, index);
		index = modelName.indexOf("-Load");
		if (index>0) modelName = modelName.substring(0, index);
		return modelName;
	}
	public static String getSufix (String filename){
		int dotPos = filename.lastIndexOf('.');
		String sufix = filename.substring(dotPos+1,filename.length());
		return sufix;
	}

	public static String getShortFileName(String fullFileName){
		String shortName=fullFileName.substring(fullFileName.lastIndexOf(File.separator)+1,fullFileName.length());		
		return shortName;
	}
}
