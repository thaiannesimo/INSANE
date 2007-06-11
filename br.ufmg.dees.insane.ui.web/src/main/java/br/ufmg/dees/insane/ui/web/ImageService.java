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
		String path = cycle.getInfrastructure().getApplicationPropertySource().getPropertyValue("UploadClient_filesFolder");
		String filename = cycle.getParameter("fileId");
		if (getFileSufix(filename).equals("jpg")||getFileSufix(filename).equals("gif")||getFileSufix(filename).equals("jpeg")){
			byte imageData[] = FilesUtils.loadImage(filename,path);		
			try {
				OutputStream out = response.getOutputStream(new ContentType("image/jpeg"));
				out.write(imageData);
			} catch (IOException e) {
				throw new ApplicationRuntimeException(e);
			}
		}
		else if (getFileSufix(filename).equals("txt")||getFileSufix(filename).equals("xml")){
			try {
				OutputStream out;
				BufferedReader in = new BufferedReader(new FileReader(path+ File.separator+filename));
				if (getFileSufix(filename).equals("xml")){
				out = response.getOutputStream(new ContentType("text/xml"));
				// associar estilo xsl
				}
				else {
					out = response.getOutputStream(new ContentType("text/plain"));
				}
				String texto;  
				while( ( texto = in.readLine()) != null )
				{
					out.write(texto.getBytes()); 
					out.write("\n".getBytes());
				}
				out.flush();
				in.close(); 
 
			} catch (IOException e) {
				throw new ApplicationRuntimeException(e);
			}
		}
	}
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
