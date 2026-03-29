package com.evaluacion01;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.FileUtils;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfWriter;
import com.simulacro.pc1.Alumno;

import util.MySqlDBConexion;

public class GenerarArchivosE {

	public static void main(String[] args) {
		GenerarArchivosE ga = new GenerarArchivosE();
		ga.generar();
	}

	
	public void generar() {
		
		// PASO 1 ==> Crear una lista con la tabla proveedor en mysql
				List<Proveedor> lista = new ArrayList<Proveedor>();

				Connection con = MySqlDBConexion.getConexion();
				try {
					PreparedStatement st = con.prepareStatement("select * from proveedor");
					ResultSet rs = st.executeQuery();

					while (rs.next()) {
						Proveedor p = new Proveedor();
						p.setIdProveedor(rs.getInt(1));
						p.setNombre(rs.getString(2));
						p.setDni(rs.getString(3));
						p.setFechaRegistro(rs.getDate(4));
						p.setFechaActualizacion(rs.getDate(5));
						p.setIdTipo(rs.getInt(6));
					    p.setIdPais(rs.getInt(7));
					    p.setEstado(rs.getInt(8));
					    lista.add(p);
				      
					}

					rs.close();
					st.close();

				} catch (Exception e) {
					e.printStackTrace();
				}

				System.out.println("Lista de proveedores: ==> " + lista.size());
		
		// PASO 2 ==> Generamos el archivo XML
				try{
					
					File file = new File("C:/cliente/proveedor.xml");
					FileWriter fileWriter = new FileWriter(file);
					
					//Generar el archivo XML con XmlMapper
					XmlMapper xmlMapper = new XmlMapper();
					String xml = xmlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(lista);
					fileWriter.write(xml);
					fileWriter.close();
					System.out.println("Archivo XML creado exitosamente.");
					
				}catch(Exception ex) {
					ex.printStackTrace();
				}
				
			
		// PASO 3 ==> Generamos el archivo JSON
				
				//Generar el json de gson
				Gson gson = new GsonBuilder().setPrettyPrinting().create();
				String json = gson.toJson(lista);
				
				//Imprime en consola el json generado
				System.out.println(json);
				
				//Generar el archivo con la data del json
				try {
					FileWriter writer = new FileWriter("C:/cliente/proveedor.json");
					writer.write(json);
					writer.close();
				} catch (java.io.IOException e) {
					e.printStackTrace();
				} 
				
				
		// PASO 4 ==> Generamos el archivo PDF
				try {
					FileOutputStream fileOut = new FileOutputStream("C:/cliente/proveedor.pdf");
					Document document = new Document();
					PdfWriter.getInstance(document, fileOut);
					document.open();
					
					//generar cabecera del pdf
					document.add(new com.itextpdf.text.Paragraph("LISTA DE PROVEEDORES"));
					
					//generar columnas del pdf
					document.add(new com.itextpdf.text.Paragraph("ID - NOMBRE - DNI - FECHA REGISTRO - FECHA ACTUALIZACION - TIPO - PAIS - ESTADO"));
					
					
					
					for(Proveedor aux : lista) {
						String linea = aux.getIdProveedor() + 
									" - " + aux.getNombre() + 
									" - " + aux.getDni() + 
									" - " + aux.getFechaRegistro()+
									" - " + aux.getFechaActualizacion()+
									" - " + aux.getIdTipo()+
									" - " + aux.getIdPais()+
									" - " + aux.getEstado();		
						document.add(new com.itextpdf.text.Paragraph(linea));
					}
					
					document.close();
					fileOut.close();
				} catch (Exception e) {
					e.printStackTrace();
				}
				
				//PASO 5 => Crear una carpeta de Nombre Data
				File carpetaData = new File("C:/cliente/proveedor");
				carpetaData.mkdir();
				
				//PASO 6 => Mover los archivos generados en los pasos anteriores a la carpeta creada en el paso 5
				File archivoJson = new File("C:/cliente/proveedor.json");
				File archivoExcel = new File("C:/cliente/proveedor.xml");
				File archivoPDF = new File("C:/cliente/proveedor.pdf");
				try {
					FileUtils.moveFileToDirectory(archivoJson, carpetaData, true);
					FileUtils.moveFileToDirectory(archivoExcel, carpetaData, true);
					FileUtils.moveFileToDirectory(archivoPDF, carpetaData, true);
				} catch (IOException e) {
					e.printStackTrace();
				}
				
				//PASO 7 => Comprimir la carpeta creada en el paso 5 a un archivo ZIP
				 FileOutputStream fos = null;
			     ZipOutputStream zipOut = null;
			     FileInputStream fis = null;
			     try {
			         fos = new FileOutputStream("C:/cliente/proveedor.zip");
			         zipOut = new ZipOutputStream(fos);
			         File fileToZip = carpetaData;
			         zipFile(fileToZip, fileToZip.getName(), zipOut);
			         zipOut.close();
			         fos.close();
			  	         
			     } catch (IOException e) {
			         e.printStackTrace();
			     }
				
			}
				
			
	public void zipFile(File fileToZip, String fileName, ZipOutputStream zipOut) throws IOException {
	    if (fileToZip.isHidden()) {
	        return;
	    }
	    if (fileToZip.isDirectory()) {
	        if (fileName.endsWith("/")) {
	            zipOut.putNextEntry(new ZipEntry(fileName));
	            zipOut.closeEntry();
	        } else {
	            zipOut.putNextEntry(new ZipEntry(fileName + "/"));
	            zipOut.closeEntry();
	        }
	        File[] children = fileToZip.listFiles();
	        for (File childFile : children) {
	            zipFile(childFile, fileName + "/" + childFile.getName(), zipOut);
	        }
	        return;
	    }
	    FileInputStream fis = new FileInputStream(fileToZip);
	    ZipEntry zipEntry = new ZipEntry(fileName);
	    zipOut.putNextEntry(zipEntry);
	    byte[] bytes = new byte[1024];
	    int length;
	    while ((length = fis.read(bytes)) >= 0) {
	        zipOut.write(bytes, 0, length);
	    }
	    fis.close();
	}

}
	

