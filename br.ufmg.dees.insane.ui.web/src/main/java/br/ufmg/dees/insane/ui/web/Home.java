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
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import org.apache.tapestry.IPage;
import org.apache.tapestry.html.BasePage;
import org.apache.tapestry.multipart.MultipartDecoderImpl;
import org.apache.tapestry.request.IUploadFile;

public abstract class Home extends BasePage {
	
	/* The tapestry component that gets the user file */
	public abstract IUploadFile getFile();
	
	/* The next IPage */
	public abstract UploadResult getResultPage();
	
	/* The Possible error IPage */
	public abstract Error getErrorPage();
	
	/* The path to a folder where the files will be stored */
	public abstract String getFilesFolder();

	public IPage onOk() {
		//FilesUtils.cleanFilesFolder(getFilesFolder());
		String txtResult="";

		Error errorPage = getErrorPage();
		// checks if the user has not written the file name; 
		if (getFile() == null) {
			errorPage.setErrorMessage("No file defined!");
			return errorPage;
		}
		if (getFile().getSize()==0) {
			String msg ="The file: " + getFile().getFileName()+" was not found!";		
			errorPage.setErrorMessage(msg);
			return errorPage;
		}	
		
		if (!FilesUtils.getFileSufix(getFile().getFileName()).equals("xml")) {
			String msg ="The file: " + getFile().getFileName()+" is not valid!\n";	
			msg+="The file must be a XML type. ";
			errorPage.setErrorMessage(msg);
			return errorPage;
		}
		// Precisa dessa classe para definir o tam. max. do arquivo
		MultipartDecoderImpl  mult = new MultipartDecoderImpl();
		
		int fileSize =(int) getFile().getSize();
		InputStream fileInput = getFile().getStream();
		try {	
			FilesUtils.saveFile(FilesUtils.getDownName(getFile().getFileName()), getFilesFolder(),fileInput, fileSize);
			txtResult="File received!!!";
		} catch (Exception e) {
			txtResult=e.getLocalizedMessage();
		} 		

		UploadResult resultPage = getResultPage();
		//removing possible path names
		resultPage.setUploadFileName(FilesUtils.getDownName(getFile().getFileName()));		
		resultPage.setFileContext(txtResult);
		resultPage.setUploadFileSize(formatSize(fileSize));		
		return resultPage; 
	}
	
	// returns the full path of the insane.xsd file (Insane XML Schema)
	public String getXmlSchemaPath(){
		// it's at apache tomcat dir
		File xmls = new File("insane.xsd");
		String fpath;
		if (!xmls.exists()) fpath ="";
		else fpath = xmls.getAbsolutePath();
		return fpath;
	}
	
	
	private String formatSize(int size){
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.00");
		return fmt.format(size/1024)+" KB";
	}
	
	
}