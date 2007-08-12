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
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.hivemind.ApplicationRuntimeException;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.IEngineService;
import org.apache.tapestry.engine.ILink;
import org.apache.tapestry.services.Infrastructure;
import org.apache.tapestry.services.LinkFactory;

public class BinFileService implements IEngineService {

	public String getName() { 
		return "fileService";
	}

	private LinkFactory linkFactory;

	public void setLinkFactory(LinkFactory linkFactory) {
		this.linkFactory = linkFactory;
	}

	private HttpServletResponse response;

	@SuppressWarnings("unused")
	private Infrastructure infrastructure;
	public void setInfrastructure(Infrastructure infrastructure) {
		this.infrastructure = infrastructure;
	}

	public void setResponse(HttpServletResponse response) {
		this.response = response;
	}

	public void service(IRequestCycle cycle) throws IOException {
		//String path = infrastructure.getApplicationPropertySource().getPropertyValue("UploadClient_filesFolder");
		String filename = cycle.getParameter("fileId");
		byte fileData[] = FilesUtils.loadBin((new File(filename)).getAbsolutePath());
		String contentDisposition ="attachment; filename="+FilesUtils.getDownName(filename);
		response.setHeader("Content-disposition", contentDisposition);
		response.setContentType("application/octet-stream");
		response.setContentLength(fileData.length);
		try {
			OutputStream out = response.getOutputStream();
			out.write(fileData);
		} catch (IOException e) {
			throw new ApplicationRuntimeException(e);
		}
	}
	@SuppressWarnings("unchecked")
	public ILink getLink(boolean post, Object parameter) {
		String fileId = (String)((Object[])parameter)[0];
		//Map<String, String> parameters = new HashMap<String, String>(); //nao funcionou!!!!
		Map parameters = new HashMap();
		parameters.put("fileId", fileId);
		return linkFactory.constructLink(this, post, parameters, false);
	}
}
