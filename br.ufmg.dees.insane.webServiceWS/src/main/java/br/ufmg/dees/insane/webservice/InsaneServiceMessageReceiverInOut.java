

        /**
        * InsaneServiceMessageReceiverInOut.java
        *
        * This file was auto-generated from WSDL
        * by the Apache Axis2 version: 1.1.1 Jan 09, 2007 (06:20:51 LKT)
        */
        package br.ufmg.dees.insane.webservice;

        /**
        *  InsaneServiceMessageReceiverInOut message receiver
        */

        public class InsaneServiceMessageReceiverInOut extends org.apache.axis2.receivers.AbstractInOutSyncMessageReceiver{


        public void invokeBusinessLogic(org.apache.axis2.context.MessageContext msgContext, org.apache.axis2.context.MessageContext newMsgContext)
        throws org.apache.axis2.AxisFault{

        try {

        // get the implementation class for the Web Service
        Object obj = getTheImplementationObject(msgContext);

        InsaneServiceSkeleton skel = (InsaneServiceSkeleton)obj;
        //Out Envelop
        org.apache.axiom.soap.SOAPEnvelope envelope = null;
        //Find the axisOperation that has been set by the Dispatch phase.
        org.apache.axis2.description.AxisOperation op = msgContext.getOperationContext().getAxisOperation();
        if (op == null) {
        throw new org.apache.axis2.AxisFault("Operation is not located, if this is doclit style the SOAP-ACTION should specified via the SOAP Action to use the RawXMLProvider");
        }

        java.lang.String methodName;
        if(op.getName() != null & (methodName = org.apache.axis2.util.JavaUtils.xmlNameToJava(op.getName().getLocalPart())) != null){

        

            if("getModelSolved".equals(methodName)){

            
            br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse param9 = null;
                    
                            //doc style
                            br.ufmg.dees.insane.webservice.xsd.GetModelSolved wrappedParam =
                                                 (br.ufmg.dees.insane.webservice.xsd.GetModelSolved)fromOM(
                        msgContext.getEnvelope().getBody().getFirstElement(),
                        br.ufmg.dees.insane.webservice.xsd.GetModelSolved.class,
                        getEnvelopeNamespaces(msgContext.getEnvelope()));
                                    
                                   param9 =
                                             skel.getModelSolved(wrappedParam) ;
                                        
                                    envelope = toEnvelope(getSOAPFactory(msgContext), param9, false);
                                

            }
        

            if("getFigure".equals(methodName)){

            
            br.ufmg.dees.insane.webservice.xsd.GetFigureResponse param11 = null;
                    
                            //doc style
                            br.ufmg.dees.insane.webservice.xsd.GetFigure wrappedParam =
                                                 (br.ufmg.dees.insane.webservice.xsd.GetFigure)fromOM(
                        msgContext.getEnvelope().getBody().getFirstElement(),
                        br.ufmg.dees.insane.webservice.xsd.GetFigure.class,
                        getEnvelopeNamespaces(msgContext.getEnvelope()));
                                    
                                   param11 =
                                             skel.getFigure(wrappedParam) ;
                                        
                                    envelope = toEnvelope(getSOAPFactory(msgContext), param11, false);
                                

            }
        

        newMsgContext.setEnvelope(envelope);
        }
        }
        catch (Exception e) {
        throw org.apache.axis2.AxisFault.makeFault(e);
        }
        }
        
        //
            private  org.apache.axiom.om.OMElement  toOM(br.ufmg.dees.insane.webservice.xsd.GetModelSolved param, boolean optimizeContent){
            
                     return param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetModelSolved.MY_QNAME,
                                  org.apache.axiom.om.OMAbstractFactory.getOMFactory());
                    

            }
        
            private  org.apache.axiom.om.OMElement  toOM(br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse param, boolean optimizeContent){
            
                     return param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse.MY_QNAME,
                                  org.apache.axiom.om.OMAbstractFactory.getOMFactory());
                    

            }
        
            private  org.apache.axiom.om.OMElement  toOM(br.ufmg.dees.insane.webservice.xsd.GetFigure param, boolean optimizeContent){
            
                     return param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetFigure.MY_QNAME,
                                  org.apache.axiom.om.OMAbstractFactory.getOMFactory());
                    

            }
        
            private  org.apache.axiom.om.OMElement  toOM(br.ufmg.dees.insane.webservice.xsd.GetFigureResponse param, boolean optimizeContent){
            
                     return param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetFigureResponse.MY_QNAME,
                                  org.apache.axiom.om.OMAbstractFactory.getOMFactory());
                    

            }
        
                    private  org.apache.axiom.soap.SOAPEnvelope toEnvelope(org.apache.axiom.soap.SOAPFactory factory, br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse param, boolean optimizeContent){
                      org.apache.axiom.soap.SOAPEnvelope emptyEnvelope = factory.getDefaultEnvelope();
                       
                                emptyEnvelope.getBody().addChild(param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse.MY_QNAME,factory));
                            

                     return emptyEnvelope;
                    }
                    
                    private  org.apache.axiom.soap.SOAPEnvelope toEnvelope(org.apache.axiom.soap.SOAPFactory factory, br.ufmg.dees.insane.webservice.xsd.GetFigureResponse param, boolean optimizeContent){
                      org.apache.axiom.soap.SOAPEnvelope emptyEnvelope = factory.getDefaultEnvelope();
                       
                                emptyEnvelope.getBody().addChild(param.getOMElement(br.ufmg.dees.insane.webservice.xsd.GetFigureResponse.MY_QNAME,factory));
                            

                     return emptyEnvelope;
                    }
                    


        /**
        *  get the default envelope
        */
        private org.apache.axiom.soap.SOAPEnvelope toEnvelope(org.apache.axiom.soap.SOAPFactory factory){
        return factory.getDefaultEnvelope();
        }


        private  java.lang.Object fromOM(
        org.apache.axiom.om.OMElement param,
        java.lang.Class type,
        java.util.Map extraNamespaces){

        try {
        
                if (br.ufmg.dees.insane.webservice.xsd.GetModelSolved.class.equals(type)){
                
                           return br.ufmg.dees.insane.webservice.xsd.GetModelSolved.Factory.parse(param.getXMLStreamReaderWithoutCaching());
                    

                }
           
                if (br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse.class.equals(type)){
                
                           return br.ufmg.dees.insane.webservice.xsd.GetModelSolvedResponse.Factory.parse(param.getXMLStreamReaderWithoutCaching());
                    

                }
           
                if (br.ufmg.dees.insane.webservice.xsd.GetFigure.class.equals(type)){
                
                           return br.ufmg.dees.insane.webservice.xsd.GetFigure.Factory.parse(param.getXMLStreamReaderWithoutCaching());
                    

                }
           
                if (br.ufmg.dees.insane.webservice.xsd.GetFigureResponse.class.equals(type)){
                
                           return br.ufmg.dees.insane.webservice.xsd.GetFigureResponse.Factory.parse(param.getXMLStreamReaderWithoutCaching());
                    

                }
           
        } catch (Exception e) {
        throw new RuntimeException(e);
        }
           return null;
        }



    

        /**
        *  A utility method that copies the namepaces from the SOAPEnvelope
        */
        private java.util.Map getEnvelopeNamespaces(org.apache.axiom.soap.SOAPEnvelope env){
        java.util.Map returnMap = new java.util.HashMap();
        java.util.Iterator namespaceIterator = env.getAllDeclaredNamespaces();
        while (namespaceIterator.hasNext()) {
        org.apache.axiom.om.OMNamespace ns = (org.apache.axiom.om.OMNamespace) namespaceIterator.next();
        returnMap.put(ns.getPrefix(),ns.getNamespaceURI());
        }
        return returnMap;
        }

        private org.apache.axis2.AxisFault createAxisFault(java.lang.Exception e) {
        org.apache.axis2.AxisFault f;
        Throwable cause = e.getCause();
        if (cause != null) {
            f = new org.apache.axis2.AxisFault(e.getMessage(), cause);
        } else {
            f = new org.apache.axis2.AxisFault(e.getMessage());
        }

        return f;
    }

        }//end of class
    