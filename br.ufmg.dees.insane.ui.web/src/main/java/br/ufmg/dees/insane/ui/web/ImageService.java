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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.hivemind.ApplicationRuntimeException;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.IEngineService;
import org.apache.tapestry.engine.ILink;
import org.apache.tapestry.services.LinkFactory;
import org.apache.tapestry.util.ContentType;
import org.apache.tapestry.web.WebResponse;

public class ImageService implements IEngineService {

	public String getName() { 
		return "image";
	}	

	private LinkFactory linkFactory;

	public void setLinkFactory(LinkFactory linkFactory) {
		this.linkFactory = linkFactory;
	}

	public void service(IRequestCycle cycle) throws IOException {
		WebResponse response = cycle.getInfrastructure().getResponse(); 
		response.reset(); 
		// retrieves the system path where this class will save the files 
		//String path = cycle.getInfrastructure().getApplicationPropertySource().getPropertyValue("UploadClient_filesFolder");
		String filename = cycle.getParameter("fileId");
		// image handler - to be used when retrieving the model view
		if (getFileSufix(filename).equals("jpg")||getFileSufix(filename).equals("gif")||getFileSufix(filename).equals("jpeg") 
				||getFileSufix(filename).equals("png")){
			byte imageData[] = FilesUtils.loadBin((new File(filename)).getAbsolutePath());		
			try {
				OutputStream out = response.getOutputStream(new ContentType("image/jpeg"));
				out.write(imageData); 
			} catch (IOException e) {
				throw new ApplicationRuntimeException(e);
			}
		}
		// shows the xml without transformation
		else if (getFileSufix(filename).equals("xml")||getFileSufix(filename).equals("xsd")){
			try {
				OutputStream out;				
				String resFile = filename;
				String resPath=(new File(resFile)).getAbsolutePath();
				BufferedReader in = new BufferedReader(new FileReader(resPath));
				out = response.getOutputStream(new ContentType("text/xml"));
				String texto;  
				while( ( texto = in.readLine()) != null )
				{
					out.write(texto.getBytes()); 
					out.write("\n".getBytes());
				}
				out.flush();
				in.close(); 

			} catch (IOException e) {
				throw new ApplicationRuntimeException(e.getLocalizedMessage());
			} catch (Exception e) {
				throw new ApplicationRuntimeException(e.getLocalizedMessage());
			}
		}else if (getFileSufix(filename).equals("txt")){
			try {
				OutputStream out;
				BufferedReader in = new BufferedReader(new FileReader((new File(filename)).getAbsolutePath()));
				out = response.getOutputStream(new ContentType("text/plain"));
				String texto;  
				while( ( texto = in.readLine()) != null )
				{
					out.write(texto.getBytes()); 
					out.write("\n".getBytes());
				}
				out.flush();
				in.close(); 

			} catch (IOException e) {
				throw new ApplicationRuntimeException(e.getLocalizedMessage());
			}
		}
	}
	@SuppressWarnings("unchecked")
	public ILink getLink(boolean post, Object parameter) {
		String fileId = (String)((Object[])parameter)[0];
		//Map<String, String> parameters = new HashMap<String, String>();
		Map parameters = new HashMap();
		parameters.put("fileId", fileId);
		return linkFactory.constructLink(this, post, parameters, false);
	}

	// returns the file name sufix
	private String getFileSufix(String fileName){
		return fileName.substring(fileName.lastIndexOf(".")+1, fileName.length()).toLowerCase();
	}
}
