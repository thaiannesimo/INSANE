#!/usr/bin/env python
# coding: utf-8

#Multilayer Perceptron - Álefe F. Figueiredo 26/02/2021

#Importing math packeges
import pandas as pd
import numpy as np
import math
import sys
import os
import os.path

#Importing Machine Learning packages (Neural Networks)
from sklearn.neural_network import MLPRegressor
from sklearn.metrics import mean_squared_error
from sklearn.model_selection import KFold

#Importing Pickle - The standard way of serializing objects in Python.
import pickle

#Iniciating the input data from Java
java_features =[]

#Load the model from disk
filename = 'C:/Users/alefe/git/insane/br.ufmg.dees.insane.ui.rich.full/src/pythoncodes/NNCM-MSDM-EDL.sav'
regressor = pickle.load(open(filename, 'rb'))