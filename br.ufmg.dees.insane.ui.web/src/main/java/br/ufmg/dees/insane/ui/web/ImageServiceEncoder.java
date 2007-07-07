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

import org.apache.tapestry.engine.ServiceEncoder;
import org.apache.tapestry.engine.ServiceEncoding;

public class ImageServiceEncoder implements ServiceEncoder {
		public void encode(ServiceEncoding encoding) {
			String service = encoding.getParameterValue("service");
			if (!service.equals("image")) {
				return;
			}
			String imageId = encoding.getParameterValue("fileId");
			encoding.setServletPath("/images/"+imageId);
			encoding.setParameterValue("service", null);
			encoding.setParameterValue("fileId", null);
		}
		public void decode(ServiceEncoding encoding) {
			String path = encoding.getServletPath();
			if (!path.equals("/images")) {
				return;
			}
			String filename = encoding.getPathInfo().substring(1);
			String imageId = filename;
			encoding.setServletPath("/app");
			encoding.setParameterValue("service", "image");
			encoding.setParameterValue("fileId", imageId);
		}
		
//		 removes the c:\ of the name ==== DID NOT WORK OUT! 
		protected static String cleanName(String fileName){
			String modelName="";
			int index =fileName.indexOf(File.separator);
			int index2 =fileName.indexOf("\\");
			if (index>0) {
				modelName = fileName.substring(index+1, fileName.length());
				modelName = modelName.replaceAll("\\", File.separator);
			}
			else if (index2>0) {
				// the IE sends the file separator of the user, not of the server one!!!!
				modelName = fileName.substring(index2+1, fileName.length());
				modelName = modelName.replaceAll("\\", File.separator);
				}		
			else modelName=fileName;
			return modelName;
		}

	}
