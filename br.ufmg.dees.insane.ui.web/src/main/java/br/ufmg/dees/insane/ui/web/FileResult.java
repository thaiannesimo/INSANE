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
import java.io.Serializable;

public class FileResult implements Serializable{

	/**
	 * The Serializable implementation is necessary for use with a client 
	 * persistence property component!
	 */
	private static final long serialVersionUID = 1L;	
	
	private String name;	
	// the full path to the file with its name
	private String path;
	// only the relative path to the file (the model name)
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
