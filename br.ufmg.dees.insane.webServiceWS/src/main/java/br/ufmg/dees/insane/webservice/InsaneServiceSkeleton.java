 
/**
 * InsaneServiceSkeleton.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis2 version: 1.1.1 Jan 09, 2007 (06:20:51 LKT)
 */
package br.ufmg.dees.insane.webservice;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.OMText;

import br.ufmg.dees.insane.persistence.GenerateIsnNotSolved;
import br.ufmg.dees.insane.persistence.Solver_XSD_WS;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.CaptureImage;
/**
 *  InsaneServiceSkeleton java skeleton for the axisService
 */
public class InsaneServiceSkeleton{

 
	/**
	 * Auto generated method signature

	 * @param param0

	 */
	public static br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse getModelSolved
	(br.ufmg.dees.insane.webservice.xsd.GetModelSolved param0)

	{
//		creating the factory
		OMFactory fac = OMAbstractFactory.getOMFactory();

		// creating a namespace
		OMNamespace omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "ns");

		try {
			// retrieves the user file name (sent by the client to the service)
			OMElement documentElement =param0.getDocumentElement();
			// retrieves the user root xml element
			String inputFileName=getDownName(param0.getModelName());

			// taking off the .xml of the file name
			String PreName = inputFileName.substring(0, inputFileName.lastIndexOf('.'));
			// saves the file at the remote server
			boolean savefile = AxiomUtils.saveXmlFile(documentElement,inputFileName);
			if (!savefile)throw new Exception("Could not save the input data file: "+inputFileName);

			// checking if the results file exists and clean it up
			cleanUpFiles(PreName);

			// Solving the insane model
			Solver_XSD_WS.solveInsane(PreName);

			//preparing to get the result files

			OMElement resultsElement = fac.createOMElement("ResultsFilesElement", omNs);

			// getting the path to the result files
			File resdir=new File("RESULTS" + File.separator + PreName+ File.separator+"Insane");
			File absResdir= new File(resdir.getAbsolutePath()); 
			//.list returns an array of file names - the names does not include the path!!!!
			String[] resFilesList =absResdir.list();

			//  creating the results OMElement with a binary file at its OMtext
			for (int i=0;i<resFilesList.length;i++){	
				resultsElement.addChild(AxiomUtils.readBinFile(resFilesList[i],absResdir.getAbsolutePath()));
			}
			resdir=new File("RESULTS" + File.separator + PreName+ File.separator+"XMLs");
			absResdir= new File(resdir.getAbsolutePath()); 
			// .list returns an array of file names - the names does not include the path!!!!
			resFilesList =absResdir.list();

			//  creating the results OMElement with a binary file at its OMtext
			for (int i=0;i<resFilesList.length;i++){
				resultsElement.addChild(AxiomUtils.readBinFile(resFilesList[i],absResdir.getAbsolutePath()));
			}
			// generating the response object
			br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse resp = new br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse();
			resp.set_return(resultsElement);

//			Deleting the generated results files 
			// for some reason, sometimes the .isn was not really deleted (only at this 2nd call
			// when the .xml was deleted, the resp returned with error!
			// I decided to remove this 2nd call
			//cleanUpFiles(PreName);
			//	Deleting the input File
			// removed: didn'work! The file never could be deleted!

			return resp;
		}
		catch (Exception e) {
			// if something goes wrong, returns an ERROR OMElement
			OMElement elmResult = fac.createOMElement(new QName("ERROR"));
			OMText data = fac.createOMText(e.getLocalizedMessage());
			// if sending binary files, use the line below:
			data.setBinary(true);
			elmResult.addChild(data);
			br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse resp = new br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse();
			resp.set_return(elmResult);
			return resp;
		}
	}


	/**
	 * Auto generated method signature

	 * @param param2

	 */
	public static br.ufmg.dees.insane.webservice.xsd.GetFigureResponse getFigure
	(br.ufmg.dees.insane.webservice.xsd.GetFigure param2)

	{
		try{
			//		 retrieves the user file .xml(sent by the client to the service)
			OMElement documentElement =param2.getFileElement();
			String xmlFileName = documentElement.getLocalName();
			//	checking if the user sent a xml file	
			if (!xmlFileName.contains(".xml"))
				throw new Exception("Invalid file extension: "+xmlFileName+" It must be a .xml file");	
			xmlFileName = xmlFileName.replaceAll(".xml", "");

			// save the xml file
			boolean saved = AxiomUtils.saveBinFile(documentElement,xmlFileName+".xml"); 
			if (!saved)throw new Exception("Could not save the input data file: "+xmlFileName+".xml");	
			
			// generating the .isn file 
			File isnDir = new File ("ISNDIR");
			if (isnDir.mkdir()){;};
			String isnFileName = isnDir.getAbsolutePath()+File.separator+xmlFileName+".isn";
			GenerateIsnNotSolved.generateISN(xmlFileName,isnFileName);
			System.out.println("isnFileName: "+isnFileName);				
			
			// loading the Insane object
			ObjectInputStream o = new ObjectInputStream(new FileInputStream(isnFileName));
			
			// Setting the figure file name
			String figName = getDownName(isnFileName).replaceAll(".isn", ".png");
			File figDir = new File("IMAGES");
			if (figDir.mkdir()){;};
			File figFile = new File(figDir.getAbsolutePath()+File.separator+figName);
			System.out.println("figFile: "+figFile.getAbsolutePath());		
			// Generating the model figure
			CaptureImage capImg = new CaptureImage(figFile,figName,o.readObject());
			System.out.println("CaptureImage instance ok!");
			capImg.capture();
			
			//	preparing to get the result file
			//	creating the factory
			OMFactory fac = OMAbstractFactory.getOMFactory();
			OMElement resultElement = fac.createOMElement("ResultFileElement", null);
			

			resultElement.addChild(AxiomUtils.readBinFile(figName,figDir.getAbsolutePath()));
			
			// Setting the response
			br.ufmg.dees.insane.webservice.xsd.GetFigureResponse resp = 
				new br.ufmg.dees.insane.webservice.xsd.GetFigureResponse();
			resp.set_return(resultElement);
			return resp;
		}
		catch (Exception e) {			
			//			 if something goes wrong, returns an ERROR OMElement
			//			creating the factory
			OMFactory fac = OMAbstractFactory.getOMFactory();

			OMElement elmResult = fac.createOMElement(new QName("ERROR"));
			OMText data = fac.createOMText(e.getLocalizedMessage());
			// if sending binary files, use the line below:
			data.setBinary(true);
			elmResult.addChild(data);
			br.ufmg.dees.insane.webservice.xsd.GetFigureResponse resp = new br.ufmg.dees.insane.webservice.xsd.GetFigureResponse();
			resp.set_return(elmResult);
			return resp;
		}
	}

	/** Clean up the files at the modelName directory 
	 * Prevent the service from getting old files
	 * @param modelName  The name of the directory below RESULTS
	 * */	
	private static void cleanUpFiles(String modelName) throws Exception{
		try{
			File[] listFiles;
			File resdir=new File("RESULTS" + File.separator + modelName);
			File absResdir= new File(resdir.getAbsolutePath()); 
			if (!absResdir.exists()) return;
			resdir=new File("RESULTS" + File.separator + modelName+ File.separator+"Insane");
			absResdir= new File(resdir.getAbsolutePath()); 
			if (absResdir.exists()){
				listFiles = absResdir.listFiles();
				for (int i=0;i<listFiles.length;i++){
					listFiles[i].delete();
				}
				absResdir.delete();
			}
			resdir=new File("RESULTS" + File.separator + modelName+ File.separator+"XMLs");
			absResdir= new File(resdir.getAbsolutePath()); 
			if (absResdir.exists()){
				listFiles = absResdir.listFiles();
				for (int i=0;i<listFiles.length;i++){
					listFiles[i].delete();
				}
				absResdir.delete();
			}
			resdir=new File("RESULTS" + File.separator + modelName);
			absResdir= new File(resdir.getAbsolutePath());
			if (absResdir.listFiles().length==0) {
				absResdir.delete();
			}
		}
		catch (Exception e) {
			throw new Exception("Error cleaning up the result files directory!"+e.getLocalizedMessage());
		}
	}

//	returns the file short name to download window
	protected static String getDownName(String fileName){
		String modelName="";
		int index =fileName.lastIndexOf(File.separator);
		if (index>0) {
			modelName = fileName.substring(index+1, fileName.length());
		}
		else modelName=fileName;
		return modelName;
	}


}
