package br.ufmg.dees.insane.ui.web;

import java.io.*;

public class FileResult implements Serializable{

	/**
	 * The Serializable implementation is necessary for use with a client 
	 * persistence property component!
	 */
	private static final long serialVersionUID = 1L;	
	
	private String name;	
	private String path;
	private String relativePath;
	
	public FileResult(String txt) {
		this.name = txt;	
	}
	public String getName() {
		return name;
	}
	
	public String getRelativePath() {
		return relativePath+File.separator+name;
	}
	
	public void setRelativePath(String txt) {
		this.relativePath=txt;
	}
	
	public String getPath() {
		return path;
	}
	
	public void setPath(String txt) {
		this.path=txt;
	}
}
