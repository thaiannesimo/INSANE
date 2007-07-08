
    /**
     * InsaneServiceCallbackHandler.java
     *
     * This file was auto-generated from WSDL
     * by the Apache Axis2 version: 1.1.1 Jan 09, 2007 (06:20:51 LKT)
     */
    package br.ufmg.dees.insane.webservice;

    /**
     *  InsaneServiceCallbackHandler Callback class, Users can extend this class and implement
     *  their own receiveResult and receiveError methods.
     */
    public abstract class InsaneServiceCallbackHandler{



    protected Object clientData;

    /**
    * User can pass in any object that needs to be accessed once the NonBlocking
    * Web service call is finished and appropriate method of this CallBack is called.
    * @param clientData Object mechanism by which the user can pass in user data
    * that will be avilable at the time this callback is called.
    */
    public InsaneServiceCallbackHandler(Object clientData){
        this.clientData = clientData;
    }

    /**
    * Please use this constructor if you don't want to set any clientData
    */
    public InsaneServiceCallbackHandler(){
        this.clientData = null;
    }

    /**
     * Get the client data
     */

     public Object getClientData() {
        return clientData;
     }

        
           /**
            * auto generated Axis2 call back method for getModelSolved method
            *
            */
           public void receiveResultgetModelSolved(
                    br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelSolvedResponse param1) {
           }

          /**
           * auto generated Axis2 Error handler
           *
           */
            public void receiveErrorgetModelSolved(java.lang.Exception e) {
            }
                
           /**
            * auto generated Axis2 call back method for getFigure method
            *
            */
           public void receiveResultgetFigure(
                    br.ufmg.dees.insane.webservice.InsaneServiceStub.GetFigureResponse param3) {
           }

          /**
           * auto generated Axis2 Error handler
           *
           */
            public void receiveErrorgetFigure(java.lang.Exception e) {
            }
                
           /**
            * auto generated Axis2 call back method for getResultFigure method
            *
            */
           public void receiveResultgetResultFigure(
                    br.ufmg.dees.insane.webservice.InsaneServiceStub.GetResultFigureResponse param5) {
           }

          /**
           * auto generated Axis2 Error handler
           *
           */
            public void receiveErrorgetResultFigure(java.lang.Exception e) {
            }
                
           /**
            * auto generated Axis2 call back method for getModelKeys method
            *
            */
           public void receiveResultgetModelKeys(
                    br.ufmg.dees.insane.webservice.InsaneServiceStub.GetModelKeysResponse param7) {
           }

          /**
           * auto generated Axis2 Error handler
           *
           */
            public void receiveErrorgetModelKeys(java.lang.Exception e) {
            }
                


    }
    