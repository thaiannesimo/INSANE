package br.ufmg.dees.insane.ui.web;

import org.apache.tapestry.html.BasePage;

public abstract class Error extends BasePage {
	
	// the error message
	abstract public void setErrorMessage(String txt);
	
}