package com.evaluacion01;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


import com.practica01.GenerarArchivos1;
import com.simulacro.pc1.GenerarArchivos;



public class Cliente {
	
	private final String HOST = "localhost";
	private final int PUERTO = 13;
	
	public Cliente() {
	
		try {
			Socket cliente = new Socket(HOST, PUERTO);
			
			
			File file = new File("C:/cliente/proveedor.zip");
			FileInputStream fis = new FileInputStream(file);
			DataOutputStream salida = new DataOutputStream(cliente.getOutputStream());
			
			
			//Enviar el achivo Excel al servidor
			byte[] buffer = new byte[4096];
			int bytesRead;
			while ((bytesRead = fis.read(buffer)) != -1) {
				salida.write(buffer, 0, bytesRead);
			}
		
			salida.flush();
			cliente.shutdownOutput();
					
			fis.close();
			salida.close();
			cliente.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public static void main(String[] args) {
		new GenerarArchivosE().generar();
		new Cliente();
	}
}
