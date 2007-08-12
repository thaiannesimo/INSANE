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

import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.annotations.InjectObject;
import org.apache.tapestry.annotations.Persist;
import org.apache.tapestry.callback.ICallback;
import org.apache.tapestry.engine.IEngineService;
import org.apache.tapestry.html.BasePage;

public abstract class SeeDraw extends BasePage {
	
	@Persist("client")
	public abstract void setNextPage(ICallback callback);
	public abstract ICallback getNextPage();

	// figFileName to be displayed 
	abstract public void setFigFileName(String txt);
	abstract public String getFigFileName();
	
	private String fullPattFigFileName="";
	
	public void setFullPattFigFileName(String txt){
		this.fullPattFigFileName=txt;
	}
	
	public String getFullPattFigFileName(){
		return this.fullPattFigFileName;
	}

	@InjectObject("engine-service:image")
	public abstract IEngineService getImageService();

//	get the file url from the image service
	public String getImageUrl() {
		return getImageService().getLink(false,
				new Object[] {getFullPattFigFileName()}).getURL();
	}
	
	public void onBack(IRequestCycle cycle) {
		ICallback callback = getNextPage();
		if (callback != null) {
			callback.performCallback(cycle);
		} else {
			cycle.activate("Home");
		}	
	}
	
}
