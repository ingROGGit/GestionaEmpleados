package com.gestion.empleados.utils.reports;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.apache.commons.compress.utils.IOUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.gestion.empleados.entity.CuentasEntity;
import com.gestion.empleados.entity.Empleados;
import com.gestion.empleados.entity.ValesDespensaEntity;

public class ExportValesCierreDiario{
	private String tipo;
	private XSSFWorkbook libro;
	private List<ValesDespensaEntity> lVales;
	private String nameFile,quinCatSelect;
	private String recibeName,recibePue, testigoName,testigoPue,NOficio;
	public ExportValesCierreDiario(String nameFile ,List<ValesDespensaEntity> lVales,String quinCatSelect,String recibeName,String recibePue,String testigoName,String testigoPue,String NOficio) {
		this.libro = new XSSFWorkbook();
		this.lVales = lVales;
		this.nameFile=nameFile;
		this.quinCatSelect=quinCatSelect;
		this.recibeName=recibeName;
		this.recibePue=recibePue;
		this.testigoName=testigoName;
		this.testigoPue=testigoPue;
		this.NOficio=NOficio;
	}
	public void run() throws Exception{
		try {
			LocalDate hoy = LocalDate.now();
			Locale espanol = Locale.forLanguageTag("es-MX");
				Workbook workbook = new XSSFWorkbook();
	            Sheet sheet = workbook.createSheet("Cierre Diario"+hoy.toString());

	            // --- 1. DEFINICIÓN DE ESTILOS ---
	            // Estilo de Texto Negrita Centrado
	            CellStyle boldCenterStyle = workbook.createCellStyle();
	            Font boldFont = workbook.createFont();
	            boldFont.setBold(true);
	            boldCenterStyle.setFont(boldFont);
	            boldCenterStyle.setAlignment(HorizontalAlignment.CENTER);

	            // Estilo para los encabezados de la tabla principal
	            CellStyle headerStyle = workbook.createCellStyle();
	            headerStyle.setFont(boldFont);
	            headerStyle.setAlignment(HorizontalAlignment.CENTER);
	            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
	            headerStyle.setBorderBottom(BorderStyle.THIN);
	            headerStyle.setBorderTop(BorderStyle.THIN);
	            headerStyle.setBorderLeft(BorderStyle.THIN);
	            headerStyle.setBorderRight(BorderStyle.THIN);

	            // Estilo para las instrucciones de captura (cursiva)
	            CellStyle italicStyle = workbook.createCellStyle();
	            Font italicFont = workbook.createFont();
	            italicFont.setItalic(true);
	            italicFont.setFontHeightInPoints((short) 9);
	            italicStyle.setFont(italicFont);
	            // 2. Leer la imagen 1
	            InputStream is = getClass().getClassLoader().getResourceAsStream("ISSSTE.png");
	            byte[] bytes = IOUtils.toByteArray(is);
	            is.close();

	            // 3. Añadir la imagen al libro de trabajo y obtener el índice
	            // Puedes cambiar PICTURE_TYPE_PNG por PICTURE_TYPE_JPEG según tu archivo
	            int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);

	            // 4. Crear el objeto drawing (es el contenedor de las imágenes)
	            CreationHelper helper = workbook.getCreationHelper();
	            Drawing<?> drawing = sheet.createDrawingPatriarch();

	            // 5. Configurar la posición (Ancla) de la imagen
	            ClientAnchor anchor = helper.createClientAnchor();
	            
	            // Definir la celda de origen (Esquina superior izquierda)
	            anchor.setCol1(0); // Columna B (las columnas empiezan en 0)
	            anchor.setRow1(0); // Fila 2 (las filas empiezan en 0)

	            // 6. Crear la imagen en la posición indicada
	            Picture pict = drawing.createPicture(anchor, pictureIdx);

	            // 7. Auto-ajustar la imagen a su tamaño original
	            pict.resize();
	            
	            // 2. Leer la imagen 2
	            is = getClass().getClassLoader().getResourceAsStream("logo-ISSSTE.png");
	            bytes = IOUtils.toByteArray(is);
	            is.close();

	            // 3. Añadir la imagen al libro de trabajo y obtener el índice
	            // Puedes cambiar PICTURE_TYPE_PNG por PICTURE_TYPE_JPEG según tu archivo
	            pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);

	            // 4. Crear el objeto drawing (es el contenedor de las imágenes)
	            helper = workbook.getCreationHelper();
	            drawing = sheet.createDrawingPatriarch();

	            // 5. Configurar la posición (Ancla) de la imagen
	            anchor = helper.createClientAnchor();
	            
	            // Definir la celda de origen (Esquina superior izquierda)
	            anchor.setCol1(18); // Columna B (las columnas empiezan en 0)
	            anchor.setRow1(0); // Fila 2 (las filas empiezan en 0)

	            // 6. Crear la imagen en la posición indicada
	            pict = drawing.createPicture(anchor, pictureIdx);

	            // 7. Auto-ajustar la imagen a su tamaño original
	            pict.resize();
	            // --- 2. CREACIÓN DE LA CABECERA ---
	            // Fila 5: Centro de Trabajo
	            Row row5 = sheet.createRow(5);
	            Cell cellCt = row5.createCell(2); // Columna C
	            cellCt.setCellValue("CENTRO DE TRABAJO: 04959");
	            cellCt.setCellStyle(boldCenterStyle);

	            // Fila 6: Operativo y Mando
	            Row row6 = sheet.createRow(6);
	            Cell cellOp = row6.createCell(2);
	            cellOp.setCellValue("Subdirección de Administración");
	            cellOp.setCellStyle(boldCenterStyle);
	         // Fila 7: Operativo y Mando
	            Row row7 = sheet.createRow(7);
	            cellOp = row7.createCell(2);
	            cellOp.setCellValue("Coordinación de Recursos Humanos");
	            cellOp.setCellStyle(boldCenterStyle);


	            // Fila 9: Título centralizado de identificación
	            Row row9 = sheet.createRow(9);
	            Cell cellTitulo = row9.createCell(3);
	            cellTitulo.setCellValue("Tlajomulco de Zúñiga,Jalisco "+hoy.getDayOfMonth()+" "+hoy.format(DateTimeFormatter.ofPattern("MMMM", espanol)));
	            cellTitulo.setCellStyle(boldCenterStyle);

	            // Fila 10: Puesto
	            Row row10 = sheet.createRow(10);
	            cellTitulo =row10.createCell(0);
	            cellTitulo.setCellValue("Oficio Circular No."+this.NOficio);
	            cellTitulo.setCellStyle(boldCenterStyle);
	            // Fila 12: Modalidad
	            Row row12 = sheet.createRow(12);
	            cellTitulo =row12.createCell(0);
	            cellTitulo.setCellValue("ANEXO II");
	            cellTitulo.setCellStyle(boldCenterStyle);
	         // Fila 13: Modalidad
	            Row row13 = sheet.createRow(13);
	            cellTitulo =row13.createCell(0);
	            cellTitulo.setCellValue("Monedero electrónico en resguardo");
	            cellTitulo.setCellStyle(boldCenterStyle);
	            
	            Row row15 = sheet.createRow(15);
	            cellTitulo =row15.createCell(0);
	            cellTitulo.setCellValue("UNIDAD ADMINISTRATIVA: HOSPITAL REGIONAL DE ALTA ESPECIALIDAD DE TLAJOMULCO DE ZUÑIGA");
	            cellTitulo.setCellStyle(boldCenterStyle);
	            
	            // --- 3. ENCABEZADOS DE LA TABLA ---
	            // Fila 13: Nombres de columnas
	            Row row16 = sheet.createRow(17);
	            String[] headers = {"NO.","Indicar trabajador o beneficiario", "NO. DE EMPLEADO", "NOMBRE COMPLETO", "R.F.C.","Número de Proxy","Importe"};
	            for (int i = 0; i < headers.length; i++) {
	                Cell cell = row16.createCell(i);
	                cell.setCellValue(headers[i]);
	                cell.setCellStyle(headerStyle);
	            }
	            int renglon=1,startRow=18;
	            BigDecimal totalImportes = BigDecimal.ZERO;
	            for (ValesDespensaEntity val:this.lVales) {
	                Row row = sheet.createRow(startRow);
	                // Columnas base
	                row.createCell(0).setCellValue((int) renglon);
	                renglon++;
	                row.createCell(1).setCellValue("Trabajador");
	                row.createCell(2).setCellValue(val.getEmpleado().getId());
	                row.createCell(3).setCellValue(val.getEmpleado().getNombreCompleto());
	                row.createCell(4).setCellValue(val.getEmpleado().getRfc());
	                row.createCell(5).setCellValue(val.getFolio());
	                row.createCell(6).setCellValue(val.getImporte().toString());
	                startRow++;
	                totalImportes = totalImportes.add(val.getImporte());
	            }
	            Row rowAuth = sheet.createRow(startRow+1);
	            rowAuth.createCell(5).setCellValue("Total");
	            rowAuth.getCell(5).setCellStyle(boldCenterStyle);
	            rowAuth.createCell(6).setCellValue(totalImportes.toString());
	            rowAuth.getCell(6).setCellStyle(boldCenterStyle);
	            
	            // --- 5. SECCIÓN DE FIRMAS (PIE DE PÁGINA) ---
	            int signatureRowStart = startRow + 3; // Dejar unas filas de espacio
	            
	            rowAuth = sheet.createRow(signatureRowStart);
	            rowAuth.createCell(0).setCellValue("ENTREGA");
	            rowAuth.getCell(0).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(3).setCellValue("RECIBE");
	            rowAuth.getCell(3).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(5).setCellValue("TESTIGO");
	            rowAuth.getCell(5).setCellStyle(boldCenterStyle);
	            
	            rowAuth = sheet.createRow(signatureRowStart + 2); // Espacio para la firma física
	            rowAuth.createCell(0).setCellValue("LIC. JUDITH SUAZO OROZCO");
	            rowAuth.getCell(0).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(3).setCellValue(this.recibeName);
	            rowAuth.getCell(3).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(5).setCellValue(this.testigoName);
	            rowAuth.getCell(5).setCellStyle(boldCenterStyle);

	            rowAuth = sheet.createRow(signatureRowStart + 3);
	            rowAuth.createCell(0).setCellValue("SUPERVISOR DE NÓMINA");
	            rowAuth.getCell(0).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(3).setCellValue(this.recibePue);
	            rowAuth.getCell(3).setCellStyle(boldCenterStyle);
	            
	            rowAuth.createCell(5).setCellValue(this.testigoPue);
	            rowAuth.getCell(5).setCellStyle(boldCenterStyle);
	            // --- 6. AUTOAJUSTE DE COLUMNAS PRINCIPALES ---
	            sheet.autoSizeColumn(3);
	            sheet.autoSizeColumn(4);
	            sheet.autoSizeColumn(5);
	            sheet.autoSizeColumn(6);
	            // Escribir el archivo final
	            try (FileOutputStream fileOut = new FileOutputStream(this.nameFile)) {
	                workbook.write(fileOut);
	                System.out.println("¡Plantilla Excel generada con éxito!");
	            }
	    }catch(Exception err) {
			err.printStackTrace();
			throw new Exception(err);
		}
	}
}
