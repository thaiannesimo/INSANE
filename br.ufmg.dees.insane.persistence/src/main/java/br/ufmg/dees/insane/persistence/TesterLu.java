package br.ufmg.dees.insane.persistence;

public class TesterLu {
	public static void main(String[] args) {
        String fileName="kelson1_xsd";
		//String fileName="FlexPuraEquilQ8EPlast_xsd";
        try{
        	Solver_XSD_WS.solveInsane(fileName);
        	 System.out.println("File: "+fileName+" solved! ");
        }
        catch (Exception e) {
        	System.out.println("Could not solve the File: "+fileName+" \n ");
        	System.out.println(e.getMessage());
		}
        
		/* This code validates a xml file
		 String fileName="FlexPuraEquilQ8EPlast_xsd.xml";
        String valRes = ValidateSAXStream.validateXml(fileName);
        System.out.println(valRes);
        */
	}
}
