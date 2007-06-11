package br.ufmg.dees.insane.ui.web;

import java.util.List;

import org.apache.tapestry.html.BasePage;

public abstract class SolveResult extends BasePage {
	
	abstract public void setInputFileName(String txt);
	abstract public void setWSstatus(String txt);
	
	//	 lista dos FileResults! Persist=client (no .page)
	//<property name="isnFiles" persist="client"/>
	abstract public void setIsnFiles(List <FileResult> listTemp);
	
	//	<property name="xmlFiles" persist="client"/>
	abstract public void setXmlFiles(List <FileResult> listTemp);
}