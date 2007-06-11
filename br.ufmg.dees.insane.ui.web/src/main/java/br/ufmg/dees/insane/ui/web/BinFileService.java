package br.ufmg.dees.insane.ui.web;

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

	private Infrastructure infrastructure;
	public void setInfrastructure(Infrastructure infrastructure) {
		this.infrastructure = infrastructure;
	}

	public void setResponse(HttpServletResponse response) {
		this.response = response;
	}

	public void service(IRequestCycle cycle) throws IOException {
		String path = infrastructure.getApplicationPropertySource().getPropertyValue("UploadClient_filesFolder");
		String filename = cycle.getParameter("fileId");
		byte fileData[] = FilesUtils.loadImage(filename,path);		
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
	public ILink getLink(boolean post, Object parameter) {
		String fileId = (String)((Object[])parameter)[0];
		//Map<String, String> parameters = new HashMap<String, String>();
		Map parameters = new HashMap();
		parameters.put("fileId", fileId);
		return linkFactory.constructLink(this, post, parameters, false);
	}
}
