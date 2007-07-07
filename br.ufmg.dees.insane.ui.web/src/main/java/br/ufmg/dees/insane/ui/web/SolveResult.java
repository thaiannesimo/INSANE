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
import java.io.InputStream;
import java.util.List;

import org.apache.tapestry.IAsset;
import org.apache.tapestry.IPage;
import org.apache.tapestry.annotations.Asset;
import org.apache.tapestry.html.BasePage;

public abstract class SolveResult extends BasePage {
	
	// short file name
	abstract public void setInputFileName(String txt);
	abstract public String getInputFileName();
	abstract public void setWSstatus(String txt);
	
	/* The path to a folder where the files will be stored */
	public abstract String getFilesFolder();
	
	//	 lista dos FileResults! Persist=client (no .page)
	//<property name="isnFiles" persist="client"/>
	abstract public void setIsnFiles(List <FileResult> listTemp);
	
	//	<property name="xmlFiles" persist="client"/>
	abstract public void setXmlFiles(List <FileResult> listTemp);
	
	/* The page of the XML View */
	abstract public SeeXmlFile getXmlPage();

	/* The Possible error IPage */
	public abstract Error getErrorPage();	
	
	@Asset("context:xsl/insaneT.xsl")
	  public abstract IAsset getXslFile();	
	
	/** 
	 * 
	 * @param fileChoosen  the full path to the filename (with the filename)
	 * @return
	 */
	public IPage onClickSee(String fileChoosen) {
		try {
			String sourceFile = fileChoosen;
			InputStream xsfIS = getXslFile().getResourceAsStream();
			String transf = XmlUtils.transformXml(sourceFile, xsfIS);
			getXmlPage().setXmlFileName(FilesUtils.getDownName(fileChoosen));
			getXmlPage().setResultHtml(transf);
			getXmlPage().setResultIsn(fileChoosen.replaceAll(".xml", ".isn"));
			return getXmlPage();
		}catch (Exception e) {
			Error errorPage = getErrorPage();
			errorPage.setErrorMessage("ERROR!\n"+e.getLocalizedMessage());
			return errorPage;
		}
	}// end of onClickSee
}